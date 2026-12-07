package CourseWork.Petri;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.stetsenkoinna.petriobj.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

public class PetriSimAlt implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(PetriSimAlt.class);

    private static int next = 1; //лічильник створених об"єктів

    private final PetriNetAlt net;
    private final ArrayList<PetriPAlt> listPositionsForStatistica = new ArrayList<>();
    private final PetriPAlt[] listP;
    private final PetriTAlt[] listT;

    private StateTime timeState;
    private String name;
    private String id; //unique number of object for server
    private boolean warmedUp = false;

    protected PetriTAlt eventMin; // modifier is edited on protected for the subclass access
    protected double timeMin; // modifier is edited on protected for the subclass access


    /**
     * Constructs the Petri simulator with given Petri net and time modeling
     *
     * @param net Petri net that describes the dynamics of object
     */
    public PetriSimAlt(PetriNetAlt net) {
        this(net, new StateTime());
    }

    public PetriSimAlt(String id, PetriNetAlt net, StateTime timeState) {
        this(net, timeState);
        this.id = id;
    }

    public PetriSimAlt(PetriNetAlt net, StateTime timeState) {
        this.net = net;
        this.timeState = timeState;
        name = net.getName();
        next++;
        timeMin = Double.MAX_VALUE;

        listP = net.getListP();
        listT = net.getListT();
        eventMin = this.getEventMin();
        listPositionsForStatistica.addAll(Arrays.asList(listP));

        id = null; // server set id
    }

    @Override
    public PetriSimAlt clone() throws CloneNotSupportedException{
        super.clone();
        return new PetriSimAlt(this.getNet().clone());
    }

    /**
     *
     * @return PetriNet
     */
    public PetriNetAlt getNet() {
        return net;
    }

    /**
     *
     * @return name of Petri-object
     */
    public String getName() {
        return name;
    }

    /**
     *
     * @return list of places for statistics which use for statistics
     */
    public ArrayList<PetriPAlt> getListPositionsForStatistica() {
        return listPositionsForStatistica;
    }


    /**
     * Determines the next event and its moment.
     */
    public void eventMin() {
        PetriTAlt event = null; //пошук часу найближчої події
        // якщо усі переходи порожні, то це означає зупинку імітації,
        // отже за null значенням eventMin можна відслідковувати зупинку імітації
        double min = Double.MAX_VALUE;
        for (PetriTAlt transition : listT) {
            if (transition.getMinTime() < min) {
                event = transition;
                min = transition.getMinTime();
            }
        }
        timeMin = min;
        eventMin = event;
    }

    /**
     *
     * @return moment of next event
     */
    public double getTimeMin() {
        return timeMin;
    }

    /**
     * Finds the set of transitions for which the firing condition is true and
     * sorts it on priority value
     *
     * @return the sorted list of transitions with the true firing condition
     */
    public ArrayList<PetriTAlt> findActiveT() {
        ArrayList<PetriTAlt> aT = new ArrayList<>();

        for (PetriTAlt transition : listT) {
            if ((transition.condition(listP)) && (transition.getProbability() != 0)) {
                aT.add(transition);
            }
        }

        if (aT.size() > 1) {
            // сортування переходів за спаданням пріоритету
            aT.sort((o1, o2) -> Integer.compare(o2.getPriority(), o1.getPriority()));
        }
        return aT;
    }
    /**
     * @return the timeCurr
     */
    public double getCurrentTime() {
        return getTimeState().getCurrentTime();
    }

    /**
     * @param aTimeCurr the timeCurr to set
     */
    public void setTimeCurr(double aTimeCurr) {
        getTimeState().setCurrentTime(aTimeCurr);
    }
    /**
     * @return the timeMod
     */
    public double getSimulationTime() {
        return getTimeState().getSimulationTime();
    }

    /**
     * @param aTimeMod the timeMod to set
     */
    public void setSimulationTime(double aTimeMod) {
        getTimeState().setSimulationTime(aTimeMod);
    }

    /**
     * It does the transitions input markers
     */
    public void input() {
        ArrayList<PetriTAlt> activeT = this.findActiveT();
        if (activeT.isEmpty() && isBufferEmpty()) {
            timeMin = Double.MAX_VALUE;
        } else {
            while (!activeT.isEmpty()) {
                PetriTAlt tr = this.doConflikt(activeT);
                tr.actIn(listP, this.getCurrentTime());
                activeT = this.findActiveT();
            }
            this.eventMin();
        }
    }

    /**
     * It does the transitions output markers
     */
    public void output() {
        if (eventMin == null) return;
        if (this.getCurrentTime() <= this.getSimulationTime()) {
            eventMin.actOut(listP, this.getCurrentTime());
            for (PetriTAlt transition : listT) {
                if (transition.getBuffer() > 0 && transition.getMinTime() == this.getCurrentTime()) {
                    transition.actOut(listP, this.getCurrentTime());
                }
            }
        }
    }

    /**
     *
     * @param dt - the time interval
     */
    public void doStatistics(double dt) {
        if (dt > 0) {
            for (PetriPAlt position : listPositionsForStatistica) {
                position.changeMean(dt);
            }
        }
        if (dt > 0) {
            for (PetriTAlt transition : listT) {
                transition.changeMean(dt);
            }
        }
    }

    /**
     * Determines is all of transitions has empty buffer
     *
     * @return true if buffer is empty for all transitions of Petri net
     */
    public boolean isBufferEmpty() {
        boolean c = true;
        for (PetriTAlt e : listT) {
            if (e.getBuffer() > 0) {
                c = false;
                break;
            }
        }
        return c;
    }

    /**
     * Do printing the current marking of Petri net
     */
    public void printMark() {
        StringBuilder sb = new StringBuilder("Mark in Net  " + this.getName() + "   ");
        for (PetriPAlt position : listP) {
            sb.append(position.getMark()).append("  ");
        }
        log.info(sb.toString());
    }

    public void printBuffer(){
        StringBuilder sb = new StringBuilder("Buffer in Net  " + this.getName() + "   ");
        for (PetriTAlt transition : listT) {
            sb.append(transition.getBuffer()).append("  ");
        }
        log.info(sb.toString());
    }

    /**
     *
     * @return the nearest event
     */
    public final PetriTAlt getEventMin() {
        this.eventMin();
        return eventMin;
    }

    /**
     * This method solves conflict between transitions given in parametr transitions
     *
     * @param transitions the list of transitions
     * @return the transition - winner of conflict
     */
    public PetriTAlt doConflikt(ArrayList<PetriTAlt> transitions) {//
        PetriTAlt aT = transitions.getFirst();
        if (transitions.size() > 1) {
            aT = transitions.getFirst();
            int i = 0;
            while (i < transitions.size() && transitions.get(i).getPriority() == aT.getPriority()) {
                i++;
            }
            if (i != 1){
                double r = Math.random();
                int j = 0;
                double sum = 0;
                double prob;
                while (j < transitions.size() && transitions.get(j).getPriority() == aT.getPriority()) {
                    if (transitions.get(j).getProbability() == 1.0) {
                        prob = 1.0 / i;
                    } else {
                        prob = transitions.get(j).getProbability();
                    }
                    sum = sum + prob;
                    if (r < sum) {
                        aT = transitions.get(j);
                        break;
                    } //вибір переходу за значенням ймовірності
                    else {
                        j++;
                    }
                }
            }
        }
        return aT;
    }

    /**
     * @return the stop
     */
    public boolean isStop() {
        this.eventMin();
        return eventMin == null;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return the timeState
     */
    public StateTime getTimeState() {
        return timeState;
    }

    /**
     * @param timeState the timeState to set
     */
    public void setTimeState(StateTime timeState) {
        this.timeState = timeState;
    }

    public boolean getIsWarmedUp(){
        return this.warmedUp;
    }

    public void setIsWarmedUp(boolean is){
        if(warmedUp == is) return;
        this.warmedUp = is;
        for(PetriTAlt t : listT){
            t.setWarmedUp(is);
        }
        for (PetriPAlt p : listP) {
            p.setWarmedUp(is);
        }
    }

    public PetriPAlt findPlaceByName(String name) {
        return Arrays.stream(listP).filter(p -> p.getName().equals(name)).findFirst().orElse(null);
    }

    public PetriTAlt findTransitionByName(String name) {
        return Arrays.stream(listT).filter(t -> t.getName().equals(name)).findFirst().orElse(null);
    }
}

