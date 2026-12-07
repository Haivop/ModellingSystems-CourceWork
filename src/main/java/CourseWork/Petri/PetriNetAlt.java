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
public class PetriNetAlt implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(PetriNetAlt.class);

    /**
     * @return the ListIn
     */
    public ArcInAlt[] getListIn() {
        return ListIn;
    }

    /**
     * @return the ListOut
     */
    public ArcOutAlt[] getListOut() {
        return ListOut;
    }

    private String name;
    private int numP;
    private int numT;
    private int numIn;
    private int numOut;
    private PetriPAlt[] ListP = new PetriPAlt[numP];
    private PetriTAlt[] ListT = new PetriTAlt[numT];
    private ArcInAlt[] ListIn = new ArcInAlt[numIn];
    private ArcOutAlt[] ListOut = new ArcOutAlt[numOut];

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
    public PetriNetAlt(String s, PetriPAlt[] pp, PetriTAlt[] TT, ArcInAlt[] In, ArcOutAlt[] Out) {
        name = s;
        numP = pp.length;
        numT = TT.length;
        numIn = In.length;
        numOut = Out.length;
        ListP = pp;
        ListT = TT;
        ListIn = In;
        ListOut = Out;

        for (PetriTAlt transition : ListT) {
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
    public PetriNetAlt(String s,
                       ArrayList<PetriPAlt> pp, ArrayList<PetriTAlt> TT,
                       ArrayList<ArcInAlt> In, ArrayList<ArcOutAlt> Out)
            throws ExceptionInvalidTimeDelay
    {
        name = s;
        numP = pp.size();
        numT = TT.size();
        numIn = In.size();
        numOut = Out.size();
        ListP = new PetriPAlt[numP];
        ListT = new PetriTAlt[numT];
        ListIn = new ArcInAlt[numIn];
        ListOut = new ArcOutAlt[numOut];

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

        for (PetriTAlt transition : ListT) {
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
        for (PetriTAlt transition : ListT) {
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
    public PetriPAlt[] getListP() {
        return ListP;
    }

    /**
     *
     * @return array of Petri net transitions
     */
    public PetriTAlt[] getListT() {
        return ListT;
    }

    /**
     *
     * @return array of Petri net input arcs
     */
    public ArcInAlt[] getArcIn() {
        return getListIn();
    }

    /**
     *
     * @return array of Petri net output arcs
     */
    public ArcOutAlt[] getArcOut() {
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
        for (PetriPAlt e : ListP) {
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
     * Finds the transition of Petri net with given name
     *
     * @param s name of transition
     * @return the number of transition of Petri net with given name
     */
    public int strToNumT(String s) {
        
        int a = -1;
        for (PetriTAlt e : ListT) {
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
        for (PetriPAlt position: ListP) {
            sb.append(position.getMark()).append("  ");
        }
        log.info(sb.toString());
    }

    public void printBuffer() {
        StringBuilder sb = new StringBuilder("Buffer in Net  " + this.getName() + "   ");
        for (PetriTAlt transition: ListT) {
            sb.append(transition.getBuffer()).append("  ");
        }
        log.info(sb.toString());
    }
    
    @Override
    public PetriNetAlt clone() throws CloneNotSupportedException //14.11.2012
    {
        super.clone();
        PetriPAlt[] copyListP = new PetriPAlt[numP];
        PetriTAlt[] copyListT = new PetriTAlt[numT];
        ArcInAlt[] copyListIn = new ArcInAlt[numIn];
        ArcOutAlt[] copyListOut = new ArcOutAlt[numOut];
        for (int j = 0; j < numP; j++) {
            copyListP[j] = (PetriPAlt) ListP[j].clone();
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
        return new PetriNetAlt(name, copyListP, copyListT, copyListIn, copyListOut);
    }
}
