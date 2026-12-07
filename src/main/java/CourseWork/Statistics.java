package CourseWork;

import CourseWork.Petri.PetriPAlt;
import CourseWork.Petri.PetriSimAlt;
import CourseWork.Petri.PetriTAlt;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class Statistics {
    private static final Map<String, double[]> statistics = new TreeMap<>();
    private static final Object statisticsLock = new Object();
    private static final String[] outputVariablesNames = new String[]{
            "(Макс. час в системі пошкоджених)",
            "(Макс. час в системі цілих)",
            "(Макс.) брюки оброблено",
            "(Макс.) піджак оброблено",
            "(Макс.) черга до оператора 1",
            "(Макс.) черга до оператора 2",
            "(Макс.) черга до оператора 3",
            "(Макс.) черга до оператора 5",
            "(Сер. час в системі пошкоджених)",
            "(Сер. час в системі цілих)",
            "(Сер.) черга до оператора 1",
            "(Сер.) черга до оператора 2",
            "(Сер.) черга до оператора 3",
            "(Сер.) піджак оброблено",
            "(Сер.) брюки оброблено",
            "(Сер.) черга до оператора 5",
            "(Сер.) обробка оператором 1",
            "(Сер.) обробка оператором 2",
            "(Сер.) обробка оператором 3",
            "(Сер.) обробка оператором 4",
            "(Сер.) обробка оператором 5",
    };

    public static final String[] analysisVariableNames = new String[]{
            "пошкоджений костюм у клієнта",
            "цілий костюм у клієнта",
            "обробка оператором 1",
            "обробка оператором 2",
            "обробка оператором 3",
            "оператор 4 вільний",
            "обробка оператором 5",
    };

    public static void gatherStatistics(PetriSimAlt sim, double warmup) {
        PetriPAlt[] statsP = sim.getNet().getListP();
        PetriTAlt[] statsT = sim.getNet().getListT();

        TreeMap<String, Double> updDouble = new TreeMap<>();

        for (PetriPAlt p : statsP) {
            if(!p.getName().equals("оператор 4 вільний")){
                String name = p.getName();
                updDouble.put("(Залиш.) " + name, (double) p.getMark());
                updDouble.put("(Сер.) " + name,p.getMean());
                updDouble.put("(Макс.) " + name, (double) p.getObservedMax());
            }else{
                updDouble.put("(Залиш.) " + "обробка оператором 4", (double) 1 - p.getMark());
                updDouble.put("(Сер.) " + "обробка оператором 4", 1 - p.getMean());
                updDouble.put("(Макс.) " + "обробка оператором 4", (double) p.getObservedMax());
            }
        }

        for (PetriTAlt t : statsT) {
            String name = t.getName();

            updDouble.put("(Залиш.) " + name, (double) t.getBuffer());
            updDouble.put("(Сер.) " + name,t.getMean());
            if (t.isMoments())
                updDouble.put("(Обр.) " + name, (double) t.getOutMoments().size());
        }

        List<Double> arrivalMoments = statsT[0].getOutMoments();
        List<Double> endIntactCostumesMoments = statsT[4].getOutMoments();
        List<Double> assemblyDamagedCostumesMoments = statsT[5].getOutMoments();
        List<Double> endDamagedCostumesMoments = statsT[6].getOutMoments();

        int op4OutMomentsCount = endIntactCostumesMoments.size() + assemblyDamagedCostumesMoments.size();
        arrivalMoments = arrivalMoments.subList(0, op4OutMomentsCount);

        List<Double> op4OutMoments = new ArrayList<>(op4OutMomentsCount);
        op4OutMoments.addAll(endIntactCostumesMoments);
        op4OutMoments.addAll(assemblyDamagedCostumesMoments);
        op4OutMoments.sort(Double::compareTo);

        Map<Double, Integer> assemblyFirstIdx = new HashMap<>(assemblyDamagedCostumesMoments.size() * 2);
        for (int k = 0; k < assemblyDamagedCostumesMoments.size(); k++) {
            assemblyFirstIdx.putIfAbsent(assemblyDamagedCostumesMoments.get(k), k);
        }

        int endDamagedSize = endDamagedCostumesMoments.size();

        double intactTimeSum = 0, damagedTimeSum = 0;
        double intactMax = Double.NEGATIVE_INFINITY, damagedMax = Double.NEGATIVE_INFINITY;
        int intactCount = 0, damagedCount = 0;

        for (int i = 0; i < arrivalMoments.size(); i++) {
            double endTime = op4OutMoments.get(i);
            double arrTime = arrivalMoments.get(i);

            if(arrTime < warmup || endTime < warmup) continue;

            if (endTime <= arrTime) System.out.println("Кінцевий час має бути більше за час надходження!");

            int assemblyIdx = assemblyFirstIdx.getOrDefault(endTime, -1);

            if (assemblyIdx == -1) {
                double t = endTime - arrTime;
                intactTimeSum += t;
                intactCount++;
                if (t > intactMax) intactMax = t;
            } else if (assemblyIdx < endDamagedSize) {
                double t = endDamagedCostumesMoments.get(assemblyIdx) - arrTime;
                damagedTimeSum += t;
                damagedCount++;
                if (t > damagedMax) damagedMax = t;
            }
        }

        updDouble.put("(Макс. час в системі пошкоджених)", damagedMax);
        updDouble.put("(Макс. час в системі цілих)", intactMax);
        updDouble.put("(Сер. час в системі пошкоджених)", damagedTimeSum/damagedCount);
        updDouble.put("(Сер. час в системі цілих)", intactTimeSum/intactCount);

        synchronized (statisticsLock) {
            updDouble.forEach(Statistics::addSample);
        }
    }

    public static double statisticSupplierTransition(PetriTAlt transition){
        if(Arrays.stream(analysisVariableNames).noneMatch(s -> s.equals(transition.getName()))) return Double.NaN;
        return transition.getMean();
    }

    public static double statisticSupplierPlace(PetriPAlt place){
        if(Arrays.stream(analysisVariableNames).noneMatch(s -> s.equals(place.getName()))) return Double.NaN;
        if(place.getName().equals("оператор 4 вільний")) return 1 - place.getMean();
        return place.getMean();
    }

    public static double statisticSupplier(PetriSimAlt sim, String statistic){
        if(statistic.equals("(Сер. час в системі цілих)")) return getIntactCostumesAvgSystemTimeStat(sim);
        else if (statistic.equals("(Сер. час в системі пошкоджених)")) return getDamagedCostumesAvgSystemTimeStat(sim);
        else return Double.NaN;
    }

    public static double getIntactCostumesAvgSystemTimeStat(PetriSimAlt sim){
        PetriTAlt[] statsT = sim.getNet().getListT();
        List<Double> arrivalMoments = statsT[0].getOutMoments();
        List<Double> endIntactCostumesMoments = statsT[4].getOutMoments();
        List<Double> assemblyDamagedCostumesMoments = statsT[5].getOutMoments();

        int op4OutMomentsCount = endIntactCostumesMoments.size() + assemblyDamagedCostumesMoments.size();
        arrivalMoments = arrivalMoments.subList(0, op4OutMomentsCount);

        List<Double> op4OutMoments = new ArrayList<>(op4OutMomentsCount);
        op4OutMoments.addAll(endIntactCostumesMoments);
        op4OutMoments.addAll(assemblyDamagedCostumesMoments);
        op4OutMoments.sort(Double::compareTo);

        Map<Double, Integer> assemblyFirstIdx = new HashMap<>(assemblyDamagedCostumesMoments.size() * 2);
        for (int k = 0; k < assemblyDamagedCostumesMoments.size(); k++) {
            assemblyFirstIdx.putIfAbsent(assemblyDamagedCostumesMoments.get(k), k);
        }

        double intactTimeSum = 0;
        int intactCount = 0;

        for (int i = 0; i < arrivalMoments.size(); i++) {
            double endTime = op4OutMoments.get(i);
            double arrTime = arrivalMoments.get(i);

            if (endTime <= arrTime) System.out.println("Кінцевий час має бути більше за час надходження!");

            int assemblyIdx = assemblyFirstIdx.getOrDefault(endTime, -1);

            if (assemblyIdx == -1) {
                double t = endTime - arrTime;
                intactTimeSum += t;
                intactCount++;
            }
        }

        return intactTimeSum / intactCount;
    }

    public static double getDamagedCostumesAvgSystemTimeStat(PetriSimAlt sim){
        PetriTAlt[] statsT = sim.getNet().getListT();
        List<Double> arrivalMoments = statsT[0].getOutMoments();
        List<Double> endIntactCostumesMoments = statsT[4].getOutMoments();
        List<Double> assemblyDamagedCostumesMoments = statsT[5].getOutMoments();
        List<Double> endDamagedCostumesMoments = statsT[6].getOutMoments();

        int op4OutMomentsCount = endIntactCostumesMoments.size() + assemblyDamagedCostumesMoments.size();
        arrivalMoments = arrivalMoments.subList(0, op4OutMomentsCount);

        List<Double> op4OutMoments = new ArrayList<>(op4OutMomentsCount);
        op4OutMoments.addAll(endIntactCostumesMoments);
        op4OutMoments.addAll(assemblyDamagedCostumesMoments);
        op4OutMoments.sort(Double::compareTo);

        Map<Double, Integer> assemblyFirstIdx = new HashMap<>(assemblyDamagedCostumesMoments.size() * 2);
        for (int k = 0; k < assemblyDamagedCostumesMoments.size(); k++) {
            assemblyFirstIdx.putIfAbsent(assemblyDamagedCostumesMoments.get(k), k);
        }

        int endDamagedSize = endDamagedCostumesMoments.size();

        double damagedTimeSum = 0;
        int damagedCount = 0;

        for (int i = 0; i < arrivalMoments.size(); i++) {
            double endTime = op4OutMoments.get(i);
            double arrTime = arrivalMoments.get(i);

            if (endTime <= arrTime) System.out.println("Кінцевий час має бути більше за час надходження!");

            int assemblyIdx = assemblyFirstIdx.getOrDefault(endTime, -1);

            if (assemblyIdx != -1 && assemblyIdx < endDamagedSize) {
                double t = endDamagedCostumesMoments.get(assemblyIdx) - arrTime;
                damagedTimeSum += t;
                damagedCount++;
            }
        }

        return damagedTimeSum / damagedCount;
    }

    private static void addSample(String key, double x) {
        double[] a = statistics.computeIfAbsent(key, k -> new double[3]);
        a[0]++; // кількість замірів
        double d = x - a[1]; // d - відхилення нового значення від старого
        a[1] += d / a[0]; // a[1] - поточне середнє
        a[2] += d * (x - a[1]); // a[2] - сума квадратів відхилень від середнього
    }


    public static void clear() {
        statistics.clear();
    }

    public static void showStatistics(double simulationTime, double warmup, int iterations){
        prefaceOutput(simulationTime, warmup, iterations);

        for (Map.Entry<String, double[]> e : statistics.entrySet()) {
            showOne(e.getKey(), e.getValue());
        }
    }

    public static void showOutputVariables(double simulationTime, double warmup, int iterations){
        prefaceOutput(simulationTime, warmup, iterations);

        for (Map.Entry<String, double[]> e : statistics.entrySet()) {
            if(Arrays.stream(outputVariablesNames).noneMatch(v -> v.equals(e.getKey()))) continue;
            showOne(e.getKey(), e.getValue());
        }
    }

    private static void prefaceOutput(double simulationTime, double warmup, int iterations){
        System.out.printf("=== Мережа Петрі імітації Хімчистки (It = %d) ===%n", iterations);
        System.out.printf("Час імітації: %.2f sec (з них прогрів - %.1f) %n", simulationTime, warmup);
    }

    private static void showOne(String key, double[] values){
        double n = values[0];
        double mean = values[1];
        double sd = n > 1 ? Math.sqrt(values[2] / (n - 1)) : 0.0;
        double ci95 = 1.96 * sd / Math.sqrt(n);   // півширина 95% інтервалу
        System.out.printf("%s: %.3f ± %.3f (σ=%.3f, n=%.0f)%n",
                key, mean, ci95, sd, n);
    }

    public static void exportRun(
            Path directory,
            double simTime,
            double warmup,
            int iterations,
            String[] configNames,
            LaundryConfig config
    ) throws IOException {
        StatisticsExporter.exportRun(
                directory,
                simTime,
                warmup,
                iterations,
                configNames,
                config,
                outputVariablesNames,
                statistics
        );
    }

    public static Map<String, double[]> getStatistics() {
        return statistics;
    }
}
