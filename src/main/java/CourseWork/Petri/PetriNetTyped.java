package CourseWork.Petri;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.stetsenkoinna.petriobj.*;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * This class provides constructing Petri net
 *
 * @author Inna V. Stetsenko
 */
public class PetriNetTyped implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(PetriNetTyped.class);

    /**
     * @return the ListIn
     */
    public ArcInTypeMarks[] getListIn() {
        return ListIn;
    }

    /**
     * @return the ListOut
     */
    public ArcOutTypeMarks[] getListOut() {
        return ListOut;
    }

    private String name;
    private int numP;
    private int numT;
    private int numIn;
    private int numOut;
    private PetriPTypeMarks[] ListP = new PetriPTypeMarks[numP];
    private PetriTTypeMarks[] ListT = new PetriTTypeMarks[numT];
    private ArcInTypeMarks[] ListIn = new ArcInTypeMarks[numIn];
    private ArcOutTypeMarks[] ListOut = new ArcOutTypeMarks[numOut];

    /**
     * Construct Petri net for given set of places, set of transitions, set of
     * arcs and the name of Petri net
     *
     * @param s name of Petri net
     * @param pp set of places
     * @param TT set of transitions
     * @param In set of arcs directed from place to transition
     * @param Out set of arcs directed from transition to place
     */
    public PetriNetTyped(String s, PetriPTypeMarks[] pp, PetriTTypeMarks[] TT, ArcInTypeMarks[] In, ArcOutTypeMarks[] Out) {
        name = s;
        numP = pp.length;
        numT = TT.length;
        numIn = In.length;
        numOut = Out.length;
        ListP = pp;
        ListT = TT;
        ListIn = In;
        ListOut = Out;

        for (PetriTTypeMarks transition : ListT) {
            try {
                transition.createInP(ListIn);
                transition.createOutP(ListOut);
                if (transition.getInP().isEmpty()) {
                    throw new ExceptionInvalidTimeDelay("Error: Transition " + transition.getName() + " has empty list of input places "); //генерувати виключення???
                }
                if (transition.getOutP().isEmpty()) {
                    throw new ExceptionInvalidTimeDelay("Error: Transition " + transition.getName() + " has empty list of input places"); //генерувати виключення???
                }
            } catch (ExceptionInvalidTimeDelay ex) {
                log.error("Failed to wire transition input/output places", ex);
            }
        }
        try {
            validateStructure();
        } catch (ExceptionInvalidTimeDelay ex) {
            log.error("Failed to wire transition input/output places", ex);
        }

    }

    /**
     *
     * @param s name of Petri net
     * @param pp set of places
     * @param TT set of transitions
     * @param In set of arcs directed from place to transition
     * @param Out set of arcs directed from transition to place
     * @throws ExceptionInvalidTimeDelay if Petri net has invalid structure
     */
    public PetriNetTyped(String s,
                         ArrayList<PetriPTypeMarks> pp, ArrayList<PetriTTypeMarks> TT,
                         ArrayList<ArcInTypeMarks> In, ArrayList<ArcOutTypeMarks> Out)
            throws ExceptionInvalidTimeDelay
    {
        name = s;
        numP = pp.size();
        numT = TT.size();
        numIn = In.size();
        numOut = Out.size();
        ListP = new PetriPTypeMarks[numP];
        ListT = new PetriTTypeMarks[numT];
        ListIn = new ArcInTypeMarks[numIn];
        ListOut = new ArcOutTypeMarks[numOut];

        for (int j = 0; j < numP; j++) {
            ListP[j] = pp.get(j);
        }

        for (int j = 0; j < numT; j++) {
            ListT[j] = TT.get(j);
        }

        for (int j = 0; j < numIn; j++) {
            ListIn[j] = In.get(j);
        }
        for (int j = 0; j < numOut; j++) {
            ListOut[j] = Out.get(j);
        }

        for (PetriTTypeMarks transition : ListT) {
            transition.createInP( ListIn);
            transition.createOutP( ListOut);
        }

    }

    /**
     *
     * @return name of Petri net
     */
    public String getName() {
        return name;
    }

    /**
     * Sets name of Petri net
     *
     * @param s the name of Petri net
     */
    public void setName(String s) {
        name = s;
    }

    /**
     * Checks that every transition has at least one input place it actually consumes from.
     *
     * <p>The check deliberately does not live in {@link PetriT#createInP}, which runs while a
     * net is still being assembled: an editor adds places, transitions and arcs one at a time,
     * so an incomplete net has to be allowed to exist and is validated only once it is whole.
     *
     * @throws ExceptionInvalidTimeDelay naming the first transition with no consuming input at all
     */
    public void validateStructure() throws ExceptionInvalidTimeDelay {
        for (PetriTTypeMarks transition : ListT) {
            if (!transition.hasConsumingInput()) {
                throw new ExceptionInvalidTimeDelay(
                        "Transition " + transition.getName() + " hasn't input positions!");
            }
        }
    }

    /**
     *
     * @return array of Petri net places
     */
    public PetriPTypeMarks[] getListP() {
        return ListP;
    }

    /**
     *
     * @return array of Petri net transitions
     */
    public PetriTTypeMarks[] getListT() {
        return ListT;
    }

    /**
     *
     * @return array of Petri net input arcs
     */
    public ArcInTypeMarks[] getArcIn() {
        return getListIn();
    }

    /**
     *
     * @return array of Petri net output arcs
     */
    public ArcOutTypeMarks[] getArcOut() {
        return getListOut();
    }

    /**
     * Finds the place of Petri net with given name
     *
     * @param s name of place
     * @return number of place with given name
     */
    public int strToNumP(String s) {
        
        int a = -1;
        for (PetriPTypeMarks e : ListP) {
            if (s.equalsIgnoreCase(e.getName())) {
                a = e.getNumber();
                
            }
        }
        return a;
    }

    /**
     * Determines the quantity of markers in place with given name
     *
     * @param s name of place
     * @return quantity of markers in place with given name
     */
    public int getCurrentMark(String s) {
        return ListP[this.strToNumP(s)].getMark();
    }

    /**
     * Determines the mean value of markers in place with given name
     *
     * @param s name of place
     * @return the mean value of quantity of markers in place with given name
     */
    public double getMeanMark(String s) {
        return ListP[this.strToNumP(s)].getMean();
    }

    /**
     * Determines quantity of active channels of transition with given name
     *
     * @param s name of transition
     * @return quantity of active channels of transition
     */
    public int getCurrentBuffer(String s) {
        return ListT[strToNumT(s)].getBuffer();
    }

    /**
     * Determines mean value of active channels of transition with given name
     *
     * @param s name of transition
     * @return the mean value of quantity of active channels of transition
     */
    public double getMeanBuffer(String s) {
        return ListT[strToNumT(s)].getMean();
    }

    /**
     * Finds the place of Petri net with given name and given set of places
     *
     * @param s name of place
     * @param pp array of places
     * @return the number of place
     */
    public int strToNumP(String s, PetriP[] pp) {
   
        int a = -1;
        for (PetriP e : pp) {
            if (s.equalsIgnoreCase(e.getName())) {
                a = e.getNumber();
                
            }
        }
        return a;
    }

    /**
     * Finds the transition of Petri net with given name
     *
     * @param s name of transition
     * @return the number of transition of Petri net with given name
     */
    public int strToNumT(String s) {
        
        int a = -1;
        for (PetriTTypeMarks e : ListT) {
            if (s.equalsIgnoreCase(e.getName())) {
                a = e.getNumber();
                
            }
        }
        return a;
    }

    /**
     *
     */
    public void printMark() {
        StringBuilder sb = new StringBuilder("Mark in Net  " + this.getName() + "   ");
        for (PetriPTypeMarks position: ListP) {
            sb.append(position.getMark()).append("  ");
        }
        log.info(sb.toString());
    }

    public void printBuffer() {
        StringBuilder sb = new StringBuilder("Buffer in Net  " + this.getName() + "   ");
        for (PetriTTypeMarks transition: ListT) {
            sb.append(transition.getBuffer()).append("  ");
        }
        log.info(sb.toString());
    }
    
    @Override
    public PetriNetTyped clone() throws CloneNotSupportedException //14.11.2012
    {
        super.clone();
        PetriPTypeMarks[] copyListP = new PetriPTypeMarks[numP];
        PetriTTypeMarks[] copyListT = new PetriTTypeMarks[numT];
        ArcInTypeMarks[] copyListIn = new ArcInTypeMarks[numIn];
        ArcOutTypeMarks[] copyListOut = new ArcOutTypeMarks[numOut];
        for (int j = 0; j < numP; j++) {
            copyListP[j] = ListP[j].clone();
        }
        for (int j = 0; j < numT; j++) {
            copyListT[j] = ListT[j].clone();
        }
        for (int j = 0; j < numIn; j++) {
            copyListIn[j] = getListIn()[j].clone();
            copyListIn[j].setNameP(getListIn()[j].getNameP());
            copyListIn[j].setNameT(getListIn()[j].getNameT());
        }

        for (int j = 0; j < numOut; j++) {
            copyListOut[j] = getListOut()[j].clone();
            copyListOut[j].setNameP(getListOut()[j].getNameP());
            copyListOut[j].setNameT(getListOut()[j].getNameT());
        }
        return new PetriNetTyped(name, copyListP, copyListT, copyListIn, copyListOut);
    }
}
