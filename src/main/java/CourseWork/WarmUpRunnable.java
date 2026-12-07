package CourseWork;

import CourseWork.Petri.PetriPAlt;
import CourseWork.Petri.PetriSimAlt;
import CourseWork.Petri.PetriTAlt;

import java.io.IOException;

public class WarmUpRunnable implements Runnable {
    private final int runs, N;
    private final String name;
    private final double epsilon;
    private final LaundryWarmUpPeriod model;

    public WarmUpRunnable(LaundryWarmUpPeriod model, int runs, int N, String name, double epsilon) {
        this.runs = runs;
        this.N = N;
        this.name = name;
        this.epsilon = epsilon;
        this.model = model;
    }

    public void run() {
        double[][] data = new double[runs][];

        for (int j = 0; j < runs; j++) {
            PetriSimAlt sim = new PetriSimAlt(model.netFactory.create());
            PetriPAlt place = sim.findPlaceByName(name);
            PetriTAlt transition = sim.findTransitionByName(name);

            double[] series;
            if (transition != null && place != null) {
                throw new IllegalArgumentException("Спільна назва позиції з переходом !!");
            } else if (transition == null && place == null) {
                series = model.go(
                        sim, N,
                        () -> Statistics.statisticSupplier(sim, name)
                );
            } else if(place == null) {
                series = model.go(
                        sim, N,
                        () -> Statistics.statisticSupplierTransition(transition)
                );
            } else {
                series = model.go(
                        sim, N,
                        () -> Statistics.statisticSupplierPlace(place)
                );
            }

            if (series.length != N)
                throw new IllegalStateException("Прогін " + (j + 1) + ": очікувалось " + N + " точок");

            data[j] = series;
        }

        try {
            model.analyze("warmUp-" + name + ".csv", name, data, epsilon);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
