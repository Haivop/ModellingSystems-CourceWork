package CourseWork;

import CourseWork.Petri.PetriSimAlt;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class LaundryWarmUpPeriod extends LaundrySimulation {
    private static final int MIN_RUNS = 5;
    private final double monitoringInterval;
    private static final String[] names = new String[]{
            "(Сер. час в системі пошкоджених)",
            "(Сер. час в системі цілих)",
            "обробка оператором 1",
            "обробка оператором 2",
            "обробка оператором 3",
            "оператор 4 вільний",
            "обробка оператором 5",
    };
    private static final double[] epsilon = new double[]{
            2.0,
            2.0,
            0.01,
            0.01,
            0.01,
            0.01,
            0.01,
    };

    public LaundryWarmUpPeriod(
            LaundryConfig config,
            double modelingTime, double monitoringInterval,
            double warmup, int iterations
    ) {
        super(config, modelingTime, warmup, iterations);
        this.monitoringInterval = monitoringInterval;
    }

    public static void main(String[] args) {
        int runs = args.length > 0 ? Integer.parseInt(args[0]) : MIN_RUNS; // args[0] = 10
        double modelingTime = args.length > 1 ? Double.parseDouble(args[1]) : 1_000_000; // args[1] = 10
        double monitoringInterval = args.length > 2 ? Double.parseDouble(args[2]) : 10_000;
        if (runs < MIN_RUNS) throw new IllegalArgumentException("Потрібно щонайменше " + MIN_RUNS + " прогони");

        int N = (int) Math.round(modelingTime / monitoringInterval) + 1;

        LaundryWarmUpPeriod m = new LaundryWarmUpPeriod(
                LaundryConfig.DEFAULT,
                modelingTime, monitoringInterval,
                0, 1
        );

        ExecutorService executor = Executors.newFixedThreadPool(8);

        for (int i = 0; i < names.length; i++) {
            executor.execute(new WarmUpRunnable(m, runs, N, names[i], epsilon[i]));
        }

        executor.shutdown();
        try {
            if(!executor.awaitTermination(2, TimeUnit.MINUTES)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }

    public double[] go(
            PetriSimAlt sim, int N,
            Supplier<Double> statisticFunc
    ) {
        sim.setSimulationTime(super.simulationTime);
        sim.setTimeCurr(0.0);
        sim.input();

        double[] series = new double[N];
        int k = 0;

        while (sim.getCurrentTime() < sim.getSimulationTime()) {
            double min = sim.getTimeMin();

            while (k < N && k  * monitoringInterval <= Math.min(min, sim.getSimulationTime())) {
                series[k] = statisticFunc.get();
                k++;
            }

            if (min > 0) {
                if (min < sim.getSimulationTime())
                    sim.doStatistics((min - sim.getCurrentTime()) / min);
                else
                    sim.doStatistics((sim.getSimulationTime() - sim.getCurrentTime())
                            / sim.getSimulationTime());
            }

            sim.setTimeCurr(min);

            if (sim.getCurrentTime() <= sim.getSimulationTime()) {
                sim.output();
                sim.input();
            }
        }

        while (k < N) {
            series[k++] = statisticFunc.get();
        }
        return series;
    }

    public void analyze(String fileName, String name, double[][] means, double epsilon) throws IOException {
        if (name == null || name.isEmpty()) return;

        StatisticsExporter.exportTransientPeriodStatistics(
                Paths.get("exports"), fileName,
                means, monitoringInterval
        );

        double T = findWarmUpPeriod(means, epsilon, monitoringInterval);
        if (T < 0)
            System.out.println("[" + name + "] Прогони не зійшлися з точністю ε=" + epsilon);
        else
            System.out.println("[" + name + "] Перехідний період T = " + T + " (ε=" + epsilon + ")");
    }

    static double findWarmUpPeriod(double[][] means, double epsilon, double dt) {
        int N = means[0].length;
        int start = -1;
        for (int i = 0; i < N; i++) {
            double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
            for (double[] mean : means) {
                double v = mean[i];
                if (v < min) min = v;
                if (v > max) max = v;
            }
            if (max - min < epsilon) {
                if (start == -1) start = i;
            } else {
                start = -1;
            }
        }
        return start == -1 ? -1 : start * dt;
    }
}
