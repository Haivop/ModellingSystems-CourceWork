package CourseWork.Petri;

import CourseWork.Statistics;
import ua.stetsenkoinna.petriobj.PetriElementId;
import ua.stetsenkoinna.petriobj.PetriMainElement;
import ua.stetsenkoinna.petriobj.PetriP;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

public class PetriPTypeMarks extends PetriMainElement implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(PetriP.class);

    private final ua.stetsenkoinna.petriobj.PetriElementId id;
    private String name;
    private int number;
    private final ArrayDeque<Token> tokens = new ArrayDeque<>();
    private boolean queue = false;
    private boolean isWarmedUp = false;
    private double mean;
    private static int next = 0;// лічильник об"єктів
    private int observedMax;
    private int observedMin;

    /**
     *
     * @param n name of place
     * @param m quantity of markers
     */
    public PetriPTypeMarks(String n, int m) {
        id = ua.stetsenkoinna.petriobj.PetriElementId.forPlace(n);
        name = n;
        number = next;
        next++;
        mean = 0;
        initTokens(m);
    }

    /**
     *
     * @param n - the name of place
     */
    public PetriPTypeMarks(String n) { //changed by Inna 21.03.2018
        this(n, 0);

    }

    /**
     *
     * @param id unique number for saving in server
     * @param n name of place
     * @param m quantity of markers
     */
    public PetriPTypeMarks(String id, String n, int m) {
        this.id = ua.stetsenkoinna.petriobj.PetriElementId.fromString(id);
        name = n;
        number = next;
        next++;
        mean = 0;
        initTokens(m);
    }

    /**
     *
     * @param id unique number for saving in server
     * @param n - the name of place
     */
    public PetriPTypeMarks(String id, String n) {
        this(id, n, 0);

    }

    public PetriPTypeMarks(PetriPTypeMarks position) {
        this(position.getName(), 0);
        copyTokensFrom(position);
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
        mean = mean + (tokens.size() - mean) * a;
    }

    /**
     *
     * @return mean value of quantity of markers
     */
    public double getMean() {
        return mean;
    }

    public void addToken(Token token) {
        tokens.add(token);
        updateObserved();
    }

    public Token take(Token k) {
        if(!tokens.contains(k)) throw new IllegalArgumentException("В позиції немає стільки маркерів");
        Token taken;

        taken = tokens.stream().filter(t -> t.equals(k)).findFirst().get();

        updateObserved();
        return taken;
    }

    public ArrayList<Token> take(Set<Token> k) {
        ArrayList<Token> taken = new ArrayList<>();
        tokens.removeIf(t -> {
            if (k.contains(t)) {
                taken.add(t);
                return true;
            }
            return false;
        });

        updateObserved();
        return taken;
    }


    public List<Token> getTokens() {
        return Collections.unmodifiableList(new ArrayList<>(tokens));
    }


    public void addNewTokens(int n, double time) {
        for (int i = 0; i < n; i++) {
            addToken(Token.newSuit(time));
        }
    }

    public boolean isQueue() {
        return queue;
    }

    public void setAsQueue(boolean is) {
        if (this.queue == is) {
            return;
        }
        this.queue = is;
    }

    public int getMark() {
        return tokens.size();
    }

    public void setMark(int a) {
        tokens.clear();
        for (int i = 0; i < a; i++) {
            tokens.add(Token.NONE);
        }
        updateObserved();
    }

    private void initTokens(int m) {
        setMark(m);
        updateObserved();
    }

    private void copyTokensFrom(PetriPTypeMarks other) {
        queue = other.queue;
        tokens.clear();
        tokens.addAll(other.tokens);
        updateObserved();
    }

    public void updateObserved() {
        if(!isWarmedUp) return;
        int size = tokens.size();
        if (observedMax < size) {
            observedMax = size;
        }
        if (observedMin > size) {
            observedMin = size;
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
    public PetriPTypeMarks clone() throws CloneNotSupportedException {
        super.clone();
        PetriPTypeMarks P = new PetriPTypeMarks(name, 0); // 14.11.2012
        P.copyTokensFrom(this);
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
