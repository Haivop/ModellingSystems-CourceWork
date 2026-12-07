package CourseWork.Petri;

import ua.stetsenkoinna.petriobj.PetriElementId;
import ua.stetsenkoinna.petriobj.PetriMainElement;
import ua.stetsenkoinna.petriobj.PetriP;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;

public class PetriPAlt extends PetriMainElement implements Serializable, Cloneable {

    private static final Logger log = LoggerFactory.getLogger(PetriP.class);

    private final ua.stetsenkoinna.petriobj.PetriElementId id;
    private String name;
    private int number;
    private boolean isWarmedUp = false;
    private double mean;
    private int mark;
    private static int next = 0;// лічильник об"єктів
    private int observedMax;
    private int observedMin;

    /**
     *
     * @param n name of place
     * @param m quantity of markers
     */
    public PetriPAlt(String n, int m) {
        id = PetriElementId.forPlace(n);
        name = n;
        number = next;
        next++;
        mark = m;
        mean = 0;
        observedMax = m;
        observedMin = m;
    }

    /**
     *
     * @param n - the name of place
     */
    public PetriPAlt(String n) { //changed by Inna 21.03.2018
        this(n, 0);

    }

    /**
     *
     * @param id unique number for saving in server
     * @param n name of place
     * @param m quantity of markers
     */
    public PetriPAlt(String id, String n, int m) {
        this.id = PetriElementId.fromString(id);
        name = n;
        number = next;
        next++;
        mark = m;
        mean = 0;
        observedMax = m;
        observedMin = m;
    }

    /**
     *
     * @param id unique number for saving in server
     * @param n - the name of place
     */
    public PetriPAlt(String id, String n) {
        this(id, n, 0);

    }

    public PetriPAlt(PetriP position) {
        this(position.getName(), position.getMark());
        number = next;
        next++;
    }

    /**
     * Set the counter of places to zero.
     */
    public static void initNext(){ //ініціалізація лічильника нульовим значенням
        next = 0;
    }

    /**
     * Raises the counter to {@code floor} if it currently sits lower — never lowers it.
     * Used to keep newly-built places from reusing numbers already on a canvas they're
     * about to join, without disturbing numbers already handed out.
     */
    public static void ensureNextAtLeast(int floor) {
        if (next < floor) {
            next = floor;
        }
    }

    /**
     * /**
     * Recalculates the mean value
     *
     * @param a value for recalculate of mean value (value equals product of
     * marking and time divided by time modeling)
     */
    public void changeMean(double a) {
        mean = mean + (mark - mean) * a;
    }

    /**
     *
     * @return mean value of quantity of markers
     */
    public double getMean() {
        return mean;
    }

    public int getMark() {
        return mark;
    }


    /**
     *
     * @param a value on which increase the quantity of markers
     */
    public void increaseMark(int a) {
        mark += a;
        if(!isWarmedUp()) return;
        if (observedMax < mark) {
            observedMax = mark;
        }
        if (observedMin > mark) {
            observedMin = mark;
        }
    }

    /**
     *
     * @param a value on which decrease the quantity of markers
     */
    public void decreaseMark(int a) {
        mark -= a;
        if(!isWarmedUp()) return;
        if (observedMax < mark) {
            observedMax = mark;
        }
        if (observedMin > mark) {
            observedMin = mark;
        }
    }

    public int getObservedMax() {
        return observedMax;
    }

    public int getObservedMin() {
        return observedMin;
    }

    /**
     *
     * @return name of the place
     */
    public String getName() {
        return name;
    }

    /**
     *
     * @param s - the new name of place
     */
    public void setName(String s) {
        name = s;
    }

    /**
     *
     * @return number of the place
     */
    public int getNumber() {
        return number;
    }

    /**
     *
     * @param n - the new number of place
     */
    public void setNumber(int n) {
        number = n;
    }

    /**
     *
     * @return PetriP object with parameters which copy current parameters of
     * this place
     * @throws CloneNotSupportedException if Petri net has invalid structure
     */
    @Override
    public PetriPAlt clone() throws CloneNotSupportedException {
        super.clone();
        PetriPAlt P = new PetriPAlt(name, 0); // 14.11.2012
        P.setNumber(number); //номер зберігається для відтворення зв"язків між копіями позицій та переходів
        return P;
    }

    /**
     * @return the id
     */
    public String getId() {
        return id != null ? id.getValue() : null;
    }

    /**
     * @return the id wrapper
     */
    public PetriElementId getIdWrapper() {
        return id;
    }

    public boolean isWarmedUp() {
        return isWarmedUp;
    }

    public void setWarmedUp(boolean warmedUp) {
        isWarmedUp = warmedUp;
    }
}
