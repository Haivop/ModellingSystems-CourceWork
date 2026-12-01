package CourseWork;

import CourseWork.Petri.*;
import java.util.ArrayList;

public class LaundryNetFactory {
    private final LaundryConfig config;

    public LaundryNetFactory(LaundryConfig config) {
        this.config = config;
    }

    public synchronized PetriNetTyped create() {
        ArrayList<PetriPTypeMarks> pp = new ArrayList<>();
        ArrayList<PetriTTypeMarks> ts = new ArrayList<>();
        ArrayList<ArcInTypeMarks> in = new ArrayList<>();
        ArrayList<ArcOutTypeMarks> out = new ArrayList<>();

        pp.add(new PetriPTypeMarks("лічильник надходження", 1));
        pp.add(new PetriPTypeMarks("черга до оператора 1"));
        pp.getLast().setAsQueue(true);
        pp.add(new PetriPTypeMarks("черга до оператора 2"));
        pp.getLast().setAsQueue(true);
        pp.add(new PetriPTypeMarks("піджак оброблено"));
        pp.getLast().setAsQueue(true);
        pp.add(new PetriPTypeMarks("черга до оператора 3"));
        pp.getLast().setAsQueue(true);
        pp.add(new PetriPTypeMarks("брюки оброблено"));
        pp.getLast().setAsQueue(true);
        pp.add(new PetriPTypeMarks("оператор 4 вільний", 1));
        pp.add(new PetriPTypeMarks("цілий костюм у клієнта"));
        pp.add(new PetriPTypeMarks("черга до оператора 5"));
        pp.add(new PetriPTypeMarks("пошкоджений костюм у клієнта"));

        ts.add(new PetriTTypeMarks("надходження"));
        ts.getLast().setDistribution("exp", config.getArrivalInterval());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 1"));
        ts.getLast().setDistribution("exp", config.getOp1Time());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 2"));
        ts.getLast().setDistribution("exp", config.getOp2Time());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 3"));
        ts.getLast().setDistribution("exp", config.getOp3Time());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 4 (цілих)",
                config.getOp4Time(), 1 - config.getDamageProbability()));
        ts.getLast().setDistribution("exp", config.getOp4Time());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 4 (пошкоджених)",
                config.getOp4TimeDamaged(), config.getDamageProbability()));
        ts.getLast().setDistribution("exp", config.getOp4TimeDamaged());
        ts.getLast().setMoments(true);

        ts.add(new PetriTTypeMarks("обробка оператором 5"));
        ts.getLast().setDistribution("exp", config.getOp5Time());
        ts.getLast().setMoments(true);

        in.add(new ArcInTypeMarks(pp.get(0), ts.get(0)));
        in.add(new ArcInTypeMarks(pp.get(1), ts.get(1)));
        in.add(new ArcInTypeMarks(pp.get(2), ts.get(2)));
        in.add(new ArcInTypeMarks(pp.get(4), ts.get(3)));
        in.add(new ArcInTypeMarks(pp.get(3), ts.get(4)));
        in.add(new ArcInTypeMarks(pp.get(5), ts.get(4)));
        in.add(new ArcInTypeMarks(pp.get(6), ts.get(4)));
        in.add(new ArcInTypeMarks(pp.get(3), ts.get(5)));
        in.add(new ArcInTypeMarks(pp.get(5), ts.get(5)));
        in.add(new ArcInTypeMarks(pp.get(6), ts.get(5)));
        in.add(new ArcInTypeMarks(pp.get(8), ts.get(6)));

        out.add(new ArcOutTypeMarks(ts.get(0), pp.get(0), 1));
        out.add(new ArcOutTypeMarks(ts.get(0), pp.get(1), 1, SuitMode.NEW));
        out.add(new ArcOutTypeMarks(ts.get(1), pp.get(2), 1));
        out.add(new ArcOutTypeMarks(ts.get(1), pp.get(4), 1));
        out.add(new ArcOutTypeMarks(ts.get(2), pp.get(3), 1));
        out.add(new ArcOutTypeMarks(ts.get(3), pp.get(5), 1));
        out.add(new ArcOutTypeMarks(ts.get(4), pp.get(6), 1, SuitMode.NONE));
        out.add(new ArcOutTypeMarks(ts.get(4), pp.get(7), 1, SuitMode.END));
        out.add(new ArcOutTypeMarks(ts.get(5), pp.get(6), 1, SuitMode.NONE));
        out.add(new ArcOutTypeMarks(ts.get(5), pp.get(8), 1));
        out.add(new ArcOutTypeMarks(ts.get(6), pp.get(9), 1, SuitMode.END));

        PetriPTypeMarks.initNext();
        PetriTTypeMarks.initNext();
        ArcInTypeMarks.initNext();
        ArcOutTypeMarks.initNext();
        Token.initNextSuitId();

        return new PetriNetTyped(
                "Хімчистка",
                pp.toArray(new PetriPTypeMarks[0]),
                ts.toArray(new PetriTTypeMarks[0]),
                in.toArray(new ArcInTypeMarks[0]),
                out.toArray(new ArcOutTypeMarks[0])
        );
    }
}
