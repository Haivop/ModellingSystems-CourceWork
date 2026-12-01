package CourseWork;

public class SeriesSimulationRunner extends SimulationRunner {

    private static final LaundryConfig[] configs = new LaundryConfig[]{
            new LaundryConfig(10, 6, 5, 4, 5, 8, 12, 0.05, 0.1),
            new LaundryConfig(5, 6, 5, 4, 5, 8, 12, 0.05, 0.1),
            new LaundryConfig(10, 8, 5, 4, 5, 8, 12, 0.05, 0.1),
            new LaundryConfig(10, 6, 4, 4, 5, 8, 12, 0.05, 0.1),
            new LaundryConfig(10, 6, 5, 7, 5, 8, 12, 0.05, 0.1),
            new LaundryConfig(10, 6, 5, 4, 8, 8, 12, 0.05, 0.1),
            new LaundryConfig(10, 6, 5, 4, 5, 5, 12, 0.05, 0.1),
            new LaundryConfig(10, 6, 5, 4, 5, 8, 15, 0.05, 0.1),
            new LaundryConfig(10, 6, 5, 4, 5, 8, 12, 0.1, 0.1),
            new LaundryConfig(10, 6, 5, 4, 5, 8, 12, 0.05, 0.2),
    };

    public static void main(String[] args) {
        int iterations = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        double simTime = args.length > 1 ? Double.parseDouble(args[1]) : 10_000;
        double warmup = args.length > 2 ? Double.parseDouble(args[2]) : 0;

        for(LaundryConfig config : configs) {
            run(config, simTime, warmup, iterations);
        }
    }
}
