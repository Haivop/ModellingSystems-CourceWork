package CourseWork.Petri;

import ua.stetsenkoinna.petriobj.ArcOut;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.stetsenkoinna.petriobj.PetriElementId;

import java.io.Serializable;

public class ArcOutTypeMarks implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(ArcOut.class);

    private final ua.stetsenkoinna.petriobj.PetriElementId id;
    private int number;
    protected int numP;
    protected int numT;
    private int k;
    private String nameT;
    private String nameP;
    private static int next = 0;
    private SuitMode suitMode = SuitMode.INHERIT;

    public ArcOutTypeMarks() {
        id = ua.stetsenkoinna.petriobj.PetriElementId.forArc();
        number = next;
        next++;
        k = 1;
    }

    /**
     * @param T number of transition
     * @param P number of place
     * @param K arc multiplicity
     */
    public ArcOutTypeMarks(int T, int P, int K) {
        id = ua.stetsenkoinna.petriobj.PetriElementId.forArc();
        number = next;
        next++;
        numP = P;
        numT = T;
        k = K;
    }

    /**
     *
     * @param T number of transition
     * @param P number of place
     * @param K arc multiplicity
     */
    public ArcOutTypeMarks(PetriTTypeMarks T, PetriPTypeMarks P, int K) {
        id = ua.stetsenkoinna.petriobj.PetriElementId.forArc();
        number = next;
        next++;
        numP = P.getNumber();
        numT = T.getNumber();
        k = K;
        nameP = P.getName();
        nameT = T.getName();
    }

    public ArcOutTypeMarks(PetriTTypeMarks T, PetriPTypeMarks P, int K, SuitMode mode) {
        this(T, P, K);
        setSuitMode(mode);
    }

    public ArcOutTypeMarks(ArcOutTypeMarks arcOut) {
        this(arcOut.getNumT(), arcOut.getNumP(), arcOut.getQuantity());
        suitMode = arcOut.getSuitMode();
    }

    /**
     * Constructor for loading from PNML with existing ID
     *
     * @param id Existing ID from PNML
     * @param T number of transition
     * @param P number of place
     * @param K arc multiplicity
     */
    public ArcOutTypeMarks(String id, int T, int P, int K) {
        this.id = ua.stetsenkoinna.petriobj.PetriElementId.fromString(id);
        number = next;
        next++;
        numP = P;
        numT = T;
        k = K;
    }


    public SuitMode getSuitMode() {
        return suitMode;
    }

    public void setSuitMode(SuitMode mode) {
        suitMode = mode == null ? SuitMode.INHERIT : mode;
    }

    /**
     * Set the counter of output arcs to zero.
     */
    public static void initNext() //ініціалізація лічильника нульовим значенням
    {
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
     * @param K arc multiplicity
     */
    public void setQuantity(int K) {
        k = K;
    }

    /**
     *
     * @return the number of place that is end of the arc
     */
    public int getNumP() {
        return numP;
    }

    /**
     *
     * @param n the number of place that is end of the arc
     */
    public void setNumP(int n) {
        numP = n;
    }

    /**
     *
     * @return number of transition that is beginning of the arc
     */
    public int getNumT() {
        return numT;
    }

    /**
     *
     * @param n number of transition that is beginning of the arc
     */
    public void setNumT(int n) {
        numT = n;
    }

    /**
     *
     * @return name of transition that is the beginning of the arc
     */
    public String getNameT() {
        return nameT;
    }

    /**
     *
     * @param s name of transition that is the beginning of the arc
     */
    public void setNameT(String s) {
        nameT = s;
    }

    /**
     *
     * @return name of place that is the end of the arc
     */
    public String getNameP() {
        return nameP;
    }

    /**
     *
     * @param s name of place that is the end of the arc
     */
    public void setNameP(String s) {
        nameP = s;
    }

    /**
     *
     */
    public void print() {
        if (nameP != null && nameT != null) {
            log.info(" T=  " + nameT + ", P=  " + nameP + ", k= " + getQuantity());
        } else {
            log.info(" T= T" + numT + ", P= P" + numP + ", k= " + getQuantity());
        }
    }

    /**
     *
     * @return ArcOut object with parameters which copy current parameters of this arc
     * @throws CloneNotSupportedException if Petri net has invalid structure
     */
    @Override
    public ArcOutTypeMarks clone() throws CloneNotSupportedException {
        super.clone();
        ArcOutTypeMarks copy = new ArcOutTypeMarks(numT, numP, k);
        copy.suitMode = suitMode;
        return copy;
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
