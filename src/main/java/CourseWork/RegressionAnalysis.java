package CourseWork;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class RegressionAnalysis {
    static final String[] NAMES = {"tau_a", "tau_1", "tau_2", "tau_3", "tau_4c", "tau_4d", "tau_5", "p"};

    static final double[] XMIN    = {9.0, 6.0, 5.0, 4.0, 5.0, 7.0, 14.0, 0.03};
    static final double[] XMAX    = {12.0, 7.0, 6.0, 5.0, 6.0, 9.0, 16.0, 0.28};
    static final double[] NOMINAL = {10.0, 6.0, 5.0, 4.0, 5.0, 8.0, 12.0, 0.145};

    private static final double alpha = 0.05;

    static int idx(String name, String[] factors) {
        for (int i = 0; i < factors.length; i++) if (factors[i].equals(name)) return i;
        throw new IllegalArgumentException("Невідомий фактор: " + name);
    }

    record Response(String name, String statisticsName, String description) {}

    static final List<Response> RESPONSES = new ArrayList<>();
    static {
        for (int i = 1; i <= 5; i++)
            RESPONSES.add(new Response("rho_" + i, "(Сер.) обробка оператором " + i, "середнє навантаження оператора " + i));
        for (int i = 1; i <= 5; i++)
            RESPONSES.add(new Response("Lq_" + i, "(Сер.) черга до оператора " + i,
                    "середня довжина черги до оператора " + i));
        for (int i = 1; i <= 5; i++)
            RESPONSES.add(new Response("LqMax_" + i, "(Макс.) черга до оператора " + i,
                    "максимальна довжина черги до оператора " + i));
        RESPONSES.add(new Response("T_ok_mean", "(Сер. час в системі цілих)", "середній час цілого костюма в системі"));
        RESPONSES.add(new Response("T_ok_max", "(Макс. час в системі цілих)","максимальний час цілого костюма"));
        RESPONSES.add(new Response("T_dmg_mean", "(Сер. час в системі пошкоджених)","середній час пошкодженого костюма"));
        RESPONSES.add(new Response("T_dmg_max", "(Макс. час в системі пошкоджених)","максимальний час пошкодженого костюма"));
    }

    static Response findResponse(String name) {
        for (Response r : RESPONSES) if (r.name().equals(name)) return r;
        throw new IllegalArgumentException("Відгук не зареєстровано: " + name);
    }

    static double[] designRow(double[] x) {
        int[] masks = termMasks(x.length);
        double[] row = new double[masks.length];
        for (int t = 0; t < row.length; t++) {
            double v = 1.0;
            for (int j = 0; j < x.length; j++)
                if (((masks[t] >> j) & 1) == 1) v *= x[j];
            row[t] = v;
        }
        return row;
    }

    static List<Run> addReplicates(double[][] plan) {
        List<Run> runs = new ArrayList<>();
        for (int i = 0; i < plan.length; i++)
            runs.add(new Run(i, plan[i]));
        return runs;
    }

    public static double getAlpha() {
        return alpha;
    }

    static double toCoded(double X, double xmin, double xmax, boolean unit01) {
        double x0 = (xmax + xmin) / 2, d = (xmax - xmin) / 2;
        double x = (X - x0) / d;
        return unit01 ? (x + 1) / 2 : x;
    }

    static double toNatural(double x, double xmin, double xmax, boolean unit01) {
        if (unit01) x = 2 * x - 1;
        return (xmax + xmin) / 2 + x * (xmax - xmin) / 2;
    }

    static double[][] fullFactorial(int k) {
        int n = 1 << k;
        double[][] m = new double[n][k];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < k; j++)
                m[i][j] = ((i >> (k - 1 - j)) & 1) == 1 ? 1 : -1;
        return m;
    }

    record Run(int point, double[] coded) {}

    static double[] utilization(double[] t) {
        double ta = t[0], p = t[7];
        return new double[]{
                t[1] / ta, t[2] / ta, t[3] / ta,
                ((1 - p) * t[4] + p * t[5]) / ta,
                p * t[6] / ta};
    }

    static double[] naturalVector(double[] codedRow, String[] factors) {
        double[] t = NOMINAL.clone();
        for (int j = 0; j < factors.length; j++) {
            int f = idx(factors[j], NAMES);
            t[f] = toNatural(codedRow[j], XMIN[f], XMAX[f], false);
        }
        return t;
    }

    static int checkStability(double[][] plan, String[] factors, double limit) {
        int bad = 0;
        for (double[] row : plan)
            for (double r : utilization(naturalVector(row, factors)))
                if (r >= limit) { bad++; break; }
        System.out.printf("Точок з rho >= %.2f: %d з %d%n", limit, bad, plan.length);
        return bad;
    }

    static double[] executePlan(double[][] plan, String[] factors,
                                             int nRep, double modelingTime, double warmup, String resName) {
        List<Run> runs = addReplicates(plan);
        double[] results = new double[plan.length];
        for (Run r : runs) {
            SimulationRunner.run(
                LaundryConfig.valuesToConfig(naturalVector(r.coded(), factors)),
                modelingTime, warmup, nRep
            );

            double[] res = Statistics.getStatistics().get(resName);
            results[r.point()] = res[1];
        }
        return results;
    }

    static String[] termNames(String[] f) {
        int[] masks = termMasks(f.length);
        String[] names = new String[masks.length];
        for (int t = 0; t < names.length; t++) {
            List<String> parts = new ArrayList<>();
            for (int j = 0; j < f.length; j++)
                if (((masks[t] >> j) & 1) == 1) parts.add("x_" + f[j]);
            names[t] = parts.isEmpty() ? "x0" : String.join(":", parts);
        }
        return names;
    }

    static double[] findCoefs(double[][] X, double[] y) {
        int n = y.length, m = X[0].length;
        double[] b = new double[m];

        for(int i=0; i<m; i++) {
            for(int j=0; j<n; j++) b[i] += y[j] * X[j][i];
            b[i] /= n;
        }

        return b;
    }

    record CoefResult(Response response, double[] coef) {}

    static CoefResult fit(double[][] plan, double[] res, Response response) {
        double[][] X = new double[plan.length][];
        for (int i = 0; i < X.length; i++) X[i] = designRow(plan[i]);

        if (res == null) {
            System.out.println("Попередження: симулятор не повернув відгук " + response.name());
        }

        double[] b = findCoefs(X, res);

        return new CoefResult(response, b);
    }

    /** Усі підмножини факторів: порядок = x0, одинарні, пари, трійки, четвірки, п'ятірка. */
    public static int[] termMasks(int k) {
        int terms = 1 << k;
        int[] masks = new int[terms];
        int pos = 0;
        masks[pos++] = 0;
        for (int size = 1; size <= k; size++)
            for (int mask = 1; mask < terms; mask++)
                if (Integer.bitCount(mask) == size) masks[pos++] = mask;
        return masks;
    }

    static void printFits(List<CoefResult> fits, String[] terms) {
        System.out.printf("%n%-16s", "Член моделі");
        for (CoefResult f : fits) System.out.printf("%12s", f.response().name());
        System.out.printf("%n%-16s", "(перетворення)");
        for (CoefResult f : fits) System.out.printf("%12s", f.response());
        System.out.println();
        for (int i = 0; i < terms.length; i++) {
            System.out.printf("%-16s", terms[i]);
            for (CoefResult f : fits) System.out.printf("%12.4f", f.coef()[i]);
            System.out.println();
        }
        System.out.println();
    }

    public static double[] rowMeans(double[][] y) {
        double[] mean = new double[y.length];
        for (int u = 0; u < y.length; u++) {
            double s = 0;
            for (double v : y[u]) s += v;
            mean[u] = s / y[u].length;
        }
        return mean;
    }

    public static double[] rowVariances(double[][] y, double[] mean) {
        double[] d = new double[y.length];
        for (int u = 0; u < y.length; u++) {
            double s = 0;
            for (double v : y[u]) s += (v - mean[u]) * (v - mean[u]);
            d[u] = s / (y[u].length - 1);
        }
        return d;
    }

    public static void main(String[] args) throws IOException {
        int nPoints = 0;
        int nFactors = 0;

        int experiments = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        int nRep = args.length > 1 ? Integer.parseInt(args[1]) : 27;
        double modelingTime = args.length > 2 ? Double.parseDouble(args[2]) : 10_000;
        double warmup = args.length > 3 ? Double.parseDouble(args[3]) : 300_000;
        String responseName = args.length > 4 ? args[4] : "";
        if(responseName.isEmpty()) throw new IllegalArgumentException("Потрібно хоча б один відгук");

        Response chosen = findResponse(responseName);
        System.out.println("Відгук для аналізу: " + chosen.name());

        String[] ff = {"tau_1", "tau_2", "tau_3", "tau_4c"};
        nFactors = ff.length;

        double[][] plan = fullFactorial(ff.length);
        nPoints = plan.length;

        System.out.println("Повний 2^" + nFactors + ": " + nPoints + " точок");

        // Перевірка стійкості (rho < 1) у всіх точках
        checkStability(plan, ff, 1.0);

        double[][] rows = new double[experiments][];
        List<CoefResult> fits = new ArrayList<>();

        System.out.print("\n");
        for (int i = 0; i < experiments; i++) {
            System.out.printf("%d...", i);
            rows[i] = executePlan(plan, ff, nRep, modelingTime, warmup, chosen.statisticsName());
            fits.add(fit(plan, rows[i], chosen));
        }

        printFits(fits, termNames(ff));

        double[][] byPoint = new double[nPoints][experiments];
        for (int i = 0; i < experiments; i++)
            for (int u = 0; u < nPoints; u++)
                byPoint[u][i] = rows[i][u];

        double[] averages = rowMeans(byPoint);
        double[] variances = rowVariances(byPoint, averages);

        System.out.println(Arrays.toString(averages));
        CoefResult fit = fit(plan, averages, chosen);

        StatisticsExporter.exportRegressionAnalysisResult(
                Path.of("exports/regression_analysis.csv"),
                plan, ff, rows, averages, variances
        );

        printFits(List.of(fit), termNames(ff));
        if(experiments > 1) StatisticAppraise.appraise(nPoints, experiments, variances, averages, fit.coef());
    }
}
