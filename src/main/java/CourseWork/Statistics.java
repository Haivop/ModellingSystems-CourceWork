package CourseWork;

import CourseWork.Petri.PetriPTypeMarks;
import CourseWork.Petri.PetriSimTyped;
import CourseWork.Petri.PetriTTypeMarks;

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

    public static void gatherStatistics(PetriSimTyped sim, double warmup) {
        PetriPTypeMarks[] statsP = sim.getNet().getListP();
        PetriTTypeMarks[] statsT = sim.getNet().getListT();

        TreeMap<String, Double> updDouble = new TreeMap<>();

        for (PetriPTypeMarks p : statsP) {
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

            if(p.getName().equals("цілий костюм у клієнта")){
                double[] timeInSystem = p.getTokens().stream().filter(n -> n.arrivalTime() >= warmup)
                        .mapToDouble(n -> n.end_time() - n.arrivalTime()).toArray();

                updDouble.put("(Сер. час в системі цілих)",
                        Arrays.stream(timeInSystem)
                                .average()
                                .orElse(0.0));
                updDouble.put("(Макс. час в системі цілих)",
                        Arrays.stream(timeInSystem)
                                .max()
                                .orElse(0.0));
            } else if (p.getName().equals("пошкоджений костюм у клієнта")) {
                double[] timeInSystem = p.getTokens().stream().filter(n -> n.arrivalTime() >= warmup)
                        .mapToDouble(n -> n.end_time() - n.arrivalTime()).toArray();

                updDouble.put("(Сер. час в системі пошкоджених)",
                        Arrays.stream(timeInSystem)
                                .average()
                                .orElse(0.0));
                updDouble.put("(Макс. час в системі пошкоджених)",
                        Arrays.stream(timeInSystem)
                                .max()
                                .orElse(0.0));
            }
        }

        for (PetriTTypeMarks t : statsT) {
            String name = t.getName();

            updDouble.put("(Залиш.) " + name, (double) t.getBuffer());
            updDouble.put("(Сер.) " + name,t.getMean());
            if (t.isMoments())
                updDouble.put("(Обр.) " + name, (double) t.getOutMoments().size());
        }

        synchronized (statisticsLock) {
            updDouble.forEach(Statistics::addSample);
        }
    }

    public static double statisticSupplierTransition(PetriTTypeMarks transition){
        if(Arrays.stream(analysisVariableNames).noneMatch(s -> s.equals(transition.getName()))) return Double.NaN;
        return transition.getMean();
    }

    public static double statisticSupplierPlace(PetriPTypeMarks place){
        if(Arrays.stream(analysisVariableNames).noneMatch(s -> s.equals(place.getName()))) return Double.NaN;

        if(place.getName().equals("оператор 4 вільний")) return 1 - place.getMean();

        return place.getTokens().stream().mapToDouble(n -> n.end_time() - n.arrivalTime())
                .average()
                .orElse(0.0);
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
