package CourseWork;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SimulationRunner {
    public static void main(String[] args) {
        int iterations = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        double simTime = args.length > 1 ? Double.parseDouble(args[1]) : 10_000;
        double warmup = args.length > 2 ? Double.parseDouble(args[2]) : 0;

        LaundryConfig config = LaundryConfig.DEFAULT;
        run(config, simTime, warmup, iterations);
    }

    public static void run(LaundryConfig config, double simTime, double warmup, int iterations){
        Statistics.clear();
        LaundrySimulation simulation = new LaundrySimulation(config, simTime, warmup, iterations);

        ExecutorService executor = Executors.newFixedThreadPool(8);

        for(int i = 0; i < iterations; i++) {
            executor.execute(simulation::run);
        }

        executor.shutdown();
        try {
            if(!executor.awaitTermination(2, TimeUnit.MINUTES)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        Statistics.showOutputVariables(simTime, warmup, iterations);
        try{
            Statistics.exportRun(
                    Paths.get("exports"),
                    simTime, warmup, iterations,
                    LaundryConfig.getConfigNames(), config
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
