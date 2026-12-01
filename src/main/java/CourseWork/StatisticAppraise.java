package CourseWork;

import org.apache.commons.math3.distribution.FDistribution;
import org.apache.commons.math3.distribution.TDistribution;

import java.util.ArrayList;
import java.util.Arrays;

public class StatisticAppraise {
    private static final double[] coefs = new double[]{
            42.1812,   // x0
            6.6652,    // x_tau_1
            3.3450,    // x_tau_2
            1.5674,    // x_tau_3
            4.1730,    // x_tau_4c
            0.0060,    // x_tau_1:x_tau_2
            0.0012,    // x_tau_1:x_tau_3
            -0.3579,   // x_tau_2:x_tau_3
            -0.0391,   // x_tau_1:x_tau_4c
            -0.0757,   // x_tau_2:x_tau_4c
            -0.0156,   // x_tau_3:x_tau_4c
            0.0700,    // x_tau_1:x_tau_2:x_tau_3
            -0.0314,   // x_tau_1:x_tau_2:x_tau_4c
            -0.0171,   // x_tau_1:x_tau_3:x_tau_4c
            -0.0883,   // x_tau_2:x_tau_3:x_tau_4c
            -0.0471    // x_tau_1:x_tau_2:x_tau_3:x_tau_4c
    };

    private static final double[] averages = new double[]{
            25.96929988689921, 34.39650411824941, 29.872029426016802, 38.47020737714076, 33.50943492589808, 41.9242698781674, 35.86526266568678, 44.12165995511454, 39.50056056820574, 47.777314540174885, 43.00811543048896, 51.695573855679115, 46.72184924309425, 55.11181166360279, 49.61920336218394, 57.336727956512995
    };
    private static final ArrayList<Integer> meaningfullCoefsIdx = new ArrayList<>();

    static double[] D_array = {
            0.057980631, 0.144771833, 0.138196098, 0.344785618, 0.172461197, 0.395443163, 0.174990031, 0.472140536, 0.322080254, 1.103693598, 1.014584642, 0.908930249, 0.664462165, 0.792294363, 1.095625662, 0.970981468
    };

    private static final double alpha = 0.05;
    private static final int N = 16;
    private static final int p = 20;

    public static void main(String[] args) {
        appraise(N, p, D_array, averages, coefs);
    }

    public static void appraise(int N, int p, double[] D_array, double[] averages, double[] coefs) {
        double D_max = Arrays.stream(D_array).max().getAsDouble();
        double D_sum = Arrays.stream(D_array).sum();

        System.out.println("D_max\t=\t" + D_max);
        System.out.println("D_sum\t=\t" + D_sum);

        double G = D_max/D_sum;
        double G_crit = gCritical(RegressionAnalysis.getAlpha(), N, p - 1);

        System.out.println("G\t=\t" + G);
        System.out.println("G_crit\t=\t" + G_crit);

        if(G >= G_crit) return;

        System.out.println(G + " < " + G_crit);
        double D = D_sum/N;

        System.out.println("D\t=\t" + D);
        double t_crit = tCritical(alpha, N * (p - 1));
        System.out.printf("t_crit\t=\t%f\t\n", t_crit);
        for (int i = 0; i < coefs.length; i++) {
            double t = coefs[i] * Math.sqrt((N * p)/D);
            System.out.printf("t_%d\t=\t%f\t", i, t);
            if(Math.abs(t) > t_crit) {
                meaningfullCoefsIdx.add(i);
                System.out.println("коефіцієнт є значущим");
            }
            if(Math.abs(t) < t_crit) System.out.println("коефіцієнт не є значущим");
        }

        String[] ff = {"tau_1", "tau_2", "tau_3", "tau_4c"};
        double[][] plan = RegressionAnalysis.fullFactorial(ff.length);

        for (int i = 0; i < coefs.length; i++) {
            if (!meaningfullCoefsIdx.contains(i)) coefs[i] = 0;
        }

        double[] y = calcY(plan, coefs);
        System.out.println(Arrays.toString(y));
        double D_ad = 0;
        for(int i = 0; i < y.length; i++) {
            double d = averages[i] - y[i];
            D_ad += d * d;
        }
        System.out.println("D_ad * (N-b)\t=\t" + D_ad);
        D_ad /= (N - meaningfullCoefsIdx.size());
        System.out.println("D_ad\t=\t" + D_ad);

        double F = D_ad / D;

        int f4 = N - meaningfullCoefsIdx.size();
        int f3 = N * (p - 1);
        double F_crit = fCritical(alpha, f4, f3);
        System.out.printf("Коефіцієнт Фішера : %f\n", F);
        System.out.printf("Крит. Коефіцієнт Фішера: %f\n", F_crit);
        System.out.printf(F<F_crit ? "Дисперсія адекватна" : "Дисперсія не адекватна\n");
    }
    
    public static double[] calcY(double[][] plan, double[] coefs) {
        int n = plan.length;
        int k = plan[0].length;

        int terms = 1 << k;                       // 2^k, враховуючи b0
        if (coefs.length != terms) {
            throw new IllegalArgumentException(
                    "Очікується " + terms + " коефіцієнтів, передано " + coefs.length);
        }

        int[] masks = new int[terms];
        int pos = 0;
        masks[pos++] = 0;                         // b0
        for (int size = 1; size <= k; size++) {
            for (int mask = 1; mask < terms; mask++) {
                if (Integer.bitCount(mask) == size) {
                    masks[pos++] = mask;
                }
            }
        }

        double[] y = new double[n];
        for (int r = 0; r < n; r++) {
            double[] x = plan[r];
            double sum = 0;
            for (int t = 0; t < terms; t++) {
                double prod = coefs[t];
                int mask = masks[t];
                for (int i = 0; i < k; i++) {
                    if ((mask & (1 << i)) != 0) {
                        prod *= x[i];
                    }
                }
                sum += prod;
            }
            y[r] = sum;
        }
        return y;
    }

    /**
     * Критичне значення критерію Фішера.
     *
     * @param alpha рівень значущості (наприклад 0.05)
     * @param f4    ступені свободи чисельника (N - d)
     * @param f3    ступені свободи знаменника (N * (m - 1))
     */
    public static double fCritical(double alpha, int f4, int f3) {
        FDistribution dist = new FDistribution(f4, f3);
        return dist.inverseCumulativeProbability(1 - alpha);
    }

    /**
     * Критичне значення критерію Кохрена.
     *
     * @param alpha рівень значущості (0.05)
     * @param n     кількість дисперсій (рядків плану), N
     * @param f1    ступені свободи кожної дисперсії, m - 1
     */
    public static double gCritical(double alpha, int n, int f1) {
        FDistribution dist = new FDistribution(f1, (n - 1) * f1);
        double fq = dist.inverseCumulativeProbability(1 - alpha / n);
        return 1.0 / (1.0 + (n - 1) / fq);
    }

    public static double tCritical(double alpha, int df) {
        TDistribution dist = new TDistribution(df);
        return dist.inverseCumulativeProbability(1 - alpha / 2); // двосторонній
    }
}
