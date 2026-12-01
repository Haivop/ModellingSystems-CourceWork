package CourseWork;

import CourseWork.Petri.PetriSimTyped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LaundrySimulation {
    protected LaundryConfig config;
    protected final LaundryNetFactory netFactory;
    protected final double simulationTime;
    protected final double warmup;
    protected int iterations;
    protected boolean loggable;

    private static final Logger log = LoggerFactory.getLogger(LaundrySimulation.class);

    public LaundrySimulation() {
        this.config = new LaundryConfig();
        this.simulationTime = 100_000;
        this.warmup = 0;
        this.iterations = 1;
        this.loggable = iterations == 1;
        this.netFactory = new LaundryNetFactory(this.config);
    }

    public LaundrySimulation(LaundryConfig config, double simTime, double warmup, int iterations) {
        this.config = config;
        this.warmup = warmup;
        this.simulationTime = warmup + simTime;
        this.iterations = iterations;
        this.loggable = iterations == 1;
        this.netFactory = new LaundryNetFactory(config);
    }

    public void setIterations(int iterations){
        this.iterations = iterations;
    }

    public int getIterations(){
        return iterations;
    }

    public void run(){
        PetriSimTyped sim = new PetriSimTyped(netFactory.create());
        go(sim);
        Statistics.gatherStatistics(sim, warmup);
    }

    protected void go(PetriSimTyped sim) {
        sim.setSimulationTime(simulationTime);
        sim.setTimeCurr(0.0);

        if(loggable){
            sim.printMark();
        }

        sim.input();

        if(loggable){
            sim.printMark();
        }

        while (sim.getCurrentTime() < sim.getSimulationTime()) {
            double min = sim.getTimeMin();

            sim.setIsWarmedUp(sim.getCurrentTime() >= warmup);

            if (min > 0 && sim.getIsWarmedUp()) {
                if (min < sim.getSimulationTime())
                    sim.doStatistics((min - sim.getCurrentTime()) / (min - warmup));
                else
                    sim.doStatistics(((sim.getSimulationTime() - warmup) - sim.getCurrentTime())
                            / (sim.getSimulationTime() - warmup));
            }

            sim.setTimeCurr(min);

            if (loggable) {
                log.info(" Time progress: time = " + sim.getCurrentTime() + "\n");
            }

            if (sim.getCurrentTime() <= sim.getSimulationTime()) {
                if(loggable){
                    log.info(
                            " time =   " + sim.getCurrentTime() + "   Event '" + sim.getEventMin().getName() + "'\n"
                    );
                }

                sim.output();

                if(loggable){
                    log.info("Markers output:");
                    sim.printMark();
                }

                sim.input();

                if(loggable){
                    log.info("Markers input:");
                    sim.printMark();
                }
            }
        }

        sim.printMark();
    }
}
