package CourseWork;

import CourseWork.Petri.*;
import java.util.ArrayList;

public class LaundryNetFactory {
    private final LaundryConfig config;

    public LaundryNetFactory(LaundryConfig config) {
        this.config = config;
    }

    public synchronized PetriNetAlt create() {
        ArrayList<PetriPAlt> pp = new ArrayList<>();
        ArrayList<PetriTAlt> ts = new ArrayList<>();
        ArrayList<ArcInAlt> in = new ArrayList<>();
        ArrayList<ArcOutAlt> out = new ArrayList<>();

        pp.add(new PetriPAlt("лічильник надходження", 1));
        pp.add(new PetriPAlt("черга до оператора 1"));
        pp.add(new PetriPAlt("черга до оператора 2"));
        pp.add(new PetriPAlt("піджак оброблено"));
        pp.add(new PetriPAlt("черга до оператора 3"));
        pp.add(new PetriPAlt("брюки оброблено"));
        pp.add(new PetriPAlt("оператор 4 вільний", 1));
        pp.add(new PetriPAlt("цілий костюм у клієнта"));
        pp.add(new PetriPAlt("черга до оператора 5"));
        pp.add(new PetriPAlt("пошкоджений костюм у клієнта"));

        ts.add(new PetriTAlt("надходження"));
        ts.getLast().setDistribution("exp", config.getArrivalInterval());
        ts.getLast().setMoments(true);

        ts.add(new PetriTAlt("обробка оператором 1"));
        ts.getLast().setDistribution("exp", config.getOp1Time());

        ts.add(new PetriTAlt("обробка оператором 2"));
        ts.getLast().setDistribution("exp", config.getOp2Time());

        ts.add(new PetriTAlt("обробка оператором 3"));
        ts.getLast().setDistribution("exp", config.getOp3Time());

        ts.add(new PetriTAlt("обробка оператором 4 (цілих)",
                config.getOp4Time(), 1 - config.getDamageProbability()));
        ts.getLast().setDistribution("exp", config.getOp4Time());
        ts.getLast().setMoments(true);

        ts.add(new PetriTAlt("обробка оператором 4 (пошкоджених)",
                config.getOp4TimeDamaged(), config.getDamageProbability()));
        ts.getLast().setDistribution("exp", config.getOp4TimeDamaged());
        ts.getLast().setMoments(true);

        ts.add(new PetriTAlt("обробка оператором 5"));
        ts.getLast().setDistribution("exp", config.getOp5Time());
        ts.getLast().setMoments(true);

        in.add(new ArcInAlt(pp.get(0), ts.get(0)));
        in.add(new ArcInAlt(pp.get(1), ts.get(1)));
        in.add(new ArcInAlt(pp.get(2), ts.get(2)));
        in.add(new ArcInAlt(pp.get(4), ts.get(3)));
        in.add(new ArcInAlt(pp.get(3), ts.get(4)));
        in.add(new ArcInAlt(pp.get(5), ts.get(4)));
        in.add(new ArcInAlt(pp.get(6), ts.get(4)));
        in.add(new ArcInAlt(pp.get(3), ts.get(5)));
        in.add(new ArcInAlt(pp.get(5), ts.get(5)));
        in.add(new ArcInAlt(pp.get(6), ts.get(5)));
        in.add(new ArcInAlt(pp.get(8), ts.get(6)));

        out.add(new ArcOutAlt(ts.get(0), pp.get(0), 1));
        out.add(new ArcOutAlt(ts.get(0), pp.get(1), 1));
        out.add(new ArcOutAlt(ts.get(1), pp.get(2), 1));
        out.add(new ArcOutAlt(ts.get(1), pp.get(4), 1));
        out.add(new ArcOutAlt(ts.get(2), pp.get(3), 1));
        out.add(new ArcOutAlt(ts.get(3), pp.get(5), 1));
        out.add(new ArcOutAlt(ts.get(4), pp.get(6), 1));
        out.add(new ArcOutAlt(ts.get(4), pp.get(7), 1));
        out.add(new ArcOutAlt(ts.get(5), pp.get(6), 1));
        out.add(new ArcOutAlt(ts.get(5), pp.get(8), 1));
        out.add(new ArcOutAlt(ts.get(6), pp.get(9), 1));

        PetriPAlt.initNext();
        PetriTAlt.initNext();
        ArcInAlt.initNext();
        ArcOutAlt.initNext();

        return new PetriNetAlt(
                "Хімчистка",
                pp.toArray(new PetriPAlt[0]),
                ts.toArray(new PetriTAlt[0]),
                in.toArray(new ArcInAlt[0]),
                out.toArray(new ArcOutAlt[0])
        );
    }
}
