package CourseWork;

import CourseWork.Petri.PetriPTypeMarks;
import CourseWork.Petri.PetriSimTyped;
import CourseWork.Petri.PetriTTypeMarks;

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
            PetriSimTyped sim = new PetriSimTyped(model.netFactory.create());
            PetriPTypeMarks place = sim.findPlaceByName(name);
            PetriTTypeMarks transition = sim.findTransitionByName(name);

            double[] series;
            if(place == null && transition != null) {
                series = model.go(
                        sim, N,
                        () -> Statistics.statisticSupplierTransition(transition)
                );
            } else if (transition == null && place != null) {
                series = model.go(
                        sim, N,
                        () -> Statistics.statisticSupplierPlace(place)
                );
            } else {
                throw new IllegalArgumentException("Спільна назва позиції з переходом !!");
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
