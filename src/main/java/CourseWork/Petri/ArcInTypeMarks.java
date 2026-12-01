package CourseWork.Petri;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.stetsenkoinna.petriobj.PetriElementId;

import java.io.Serializable;

public class ArcInTypeMarks implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(ua.stetsenkoinna.petriobj.ArcIn.class);

    private final PetriElementId id;
    private int number;
    private int numP;
    private int numT;
    private int k;
    boolean inf;
    private String nameP;
    private String nameT;
    private static int next = 0;

    public ArcInTypeMarks() {
        id = PetriElementId.forArc();
        number = next;
        next++;
        k = 1;
    }

    /**
     * @param P number of place
     * @param T number of transition
     * @param K arc multiplicity
     *
     */
    public ArcInTypeMarks(int P, int T, int K) {
        id = PetriElementId.forArc();
        number = next;
        next++;
        numP = P;
        numT = T;
        k = K;
        inf = false;
    }

    /**
     *
     * @param P number of place
     * @param T number of transition
     */
    public ArcInTypeMarks(PetriPTypeMarks P, PetriTTypeMarks T) {
        id = PetriElementId.forArc();
        number = next;
        next++;
        numP = P.getNumber();
        numT = T.getNumber();
        k = 1;
        inf = false;
        nameP = P.getName();
        nameT = T.getName();
    }

    /**
     *
     * @param P number of place
     * @param T number of transition
     * @param K arc multiplicity
     */
    public ArcInTypeMarks(PetriPTypeMarks P, PetriTTypeMarks T, int K) {
        id = PetriElementId.forArc();
        number = next;
        next++;
        numP = P.getNumber();
        numT = T.getNumber();
        k = K;
        inf = false;
        nameP = P.getName();
        nameT = T.getName();
    }

    /**
     *
     * @param P number of place
     * @param T number of transition
     * @param K arc multiplicity
     * @param isInf arc is informational
     */
    public ArcInTypeMarks(PetriPTypeMarks P, PetriTTypeMarks T, int K, boolean isInf) {
        id = PetriElementId.forArc();
        number = next;
        next++;
        numP = P.getNumber();
        numT = T.getNumber();
        k = K;
        inf = isInf;
        nameP = P.getName();
        nameT = T.getName();
    }

    public ArcInTypeMarks(ArcInTypeMarks arcIn) {
        this(arcIn.getNumP(), arcIn.getNumT(), arcIn.getQuantity());
        inf = arcIn.getIsInf();
    }

    /**
     * Constructor for loading from PNML with existing ID
     *
     * @param id Existing ID from PNML
     * @param P number of place
     * @param T number of transition
     * @param K arc multiplicity
     */
    public ArcInTypeMarks(String id, int P, int T, int K) {
        this.id = PetriElementId.fromString(id);
        number = next;
        next++;
        numP = P;
        numT = T;
        k = K;
        inf = false;
    }

    /**
     * Set the counter of input arcs to zero.
     */
    public static void initNext(){ //ініціалізація лічильника нульовим значенням
        next = 0;
    }

    /**
     *
     * @return arc multiplicity
     */
    public int getQuantity() {
        return k;
    }

    /**
     *
     * @param K value of arc multiplicity
     */
    public void setQuantity(int K) {
        k = K;
    }

    /**
     *
     * @return the number of place that is the beginning of the arc
     */
    public int getNumP() {
        return numP;
    }

    /**
     *
     * @param n number of place that is the beginning of the arc
     */
    public void setNumP(int n) {
        numP = n;
    }

    /**
     *
     * @return number of transition that is the end of the arc
     */
    public int getNumT() {
        return numT;
    }

    /**
     *
     * @param n number of transition that is the end of the arc
     */
    public void setNumT(int n) {
        numT = n;
    }

    /**
     *
     * @return transition name
     */
    public String getNameT() {
        return nameT;
    }

    /**
     *
     * @param s transition name
     */
    public void setNameT(String s) {
        nameT = s;
    }

    /**
     *
     * @return name of place that is the beginning of the arc
     */
    public String getNameP() {
        return nameP;
    }

    /**
     *
     * @param s name of place that is the beginning of the arc
     */
    public void setNameP(String s) {
        nameP = s;
    }

    /**
     *
     * @return true if arc is informational
     */
    public boolean getIsInf() {
        return inf;
    }

    /**
     *
     * @param i equals true if arc must be informational
     */
    public void setInf(boolean i) {
        inf = i;
    }

    /**
     *
     */
    public void print() {
        if (nameP != null && nameT != null) {
            log.info(" P=  " + nameP + ", T=  " + nameT + ", inf= " + getIsInf() + ", k= " + getQuantity());
        } else {
            log.info(" P= P" + numP + ", T= T" + numT + ", inf= " + getIsInf() + ", k= " + getQuantity());
        }
    }

    /**
     *
     * @return ArcIn object with parameters which copy current parameters of
    this arc
     * @throws CloneNotSupportedException if Petri net has invalid structure
     */
    @Override
    public ArcInTypeMarks clone() throws CloneNotSupportedException {
        super.clone();
        return new ArcInTypeMarks(numP, numT, k);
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

}
