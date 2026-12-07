package CourseWork.Petri;

import ua.stetsenkoinna.petriobj.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.swing.*;
import java.io.Serializable;

public class PetriTAlt extends PetriMainElement implements Cloneable, Serializable {

    private static final Logger log = LoggerFactory.getLogger(PetriTAlt.class);

    private final PetriElementId id;
    private String name;
    private int number;

    private final ArrayList<Integer> inP = new ArrayList<>();
    private final ArrayList<Integer> inPwithInf = new ArrayList<>();
    private final ArrayList<Integer> quantIn = new ArrayList<>();
    private final ArrayList<Integer> quantInwithInf = new ArrayList<>();
    private final ArrayList<Integer> outP = new ArrayList<>();
    private final ArrayList<Integer> quantOut = new ArrayList<>();

    private int buffer;
    private int priority;
    private double timeOut;
    private double probability;

    private double minTime;
    private double timeServ;
    private double parametr; //середнє значення часу обслуговування
    private double paramDeviation; //середнє квадратичне відхилення часу обслуговування
    private String distribution;

    private boolean isWarmedUp = false;
    private int num;  // номер каналу багатоканального переходу, що відповідає найближчий події
    private double mean;  // спостережуване середнє значення кількості активних каналів переходу
    private int observedMax;
    private int observedMin;
    private static int next = 0; //додано 1.10.2012

    private ArrayList<Double> inMoments = new ArrayList<>();
    private ArrayList<Double> outMoments = new ArrayList<>();
    private boolean moments = false;

    /**
     *
     * @param n name of transition
     * @param tS timed delay
     */
    public PetriTAlt(String n, double tS) {
        id = PetriElementId.forTransition(n);
        name = n;
        number = next;
        next++;
        parametr = tS;
        paramDeviation = 0;
        timeServ = parametr;
        buffer = 0;

        minTime = Double.MAX_VALUE; // не очікується вихід маркерів переходу
        num = 0;
        mean = 0;
        observedMax = buffer;
        observedMin = buffer;
        priority = 0;
        probability = 1.0;
        distribution = null;
        timeOut = Double.MAX_VALUE; // не очікується вихід маркерів з каналів переходу
        this.minEvent();
    }

    /**
     *
     * @param n name of transition
     * @param tS timed delay
     * @param prior value of priority
     */
    public PetriTAlt(String n, double tS, int prior) {
        this(n, tS);
        priority = prior;
    }

    /**
     *
     * @param n name of transition
     * @param tS timed delay
     * @param prob value of probability
     */
    public PetriTAlt(String n, double tS, double prob) {
        this(n,tS);
        probability = prob;
    }
    /**
     *
     * @param n name of transition
     */
    public PetriTAlt(String n) {
        this(n,0.0);
    }

    /**
     *
     * @param id unique number for saving on server
     * @param n name of transition
     * @param tS timed delay
     */
    public PetriTAlt(String id, String n, double tS) {
        this.id = PetriElementId.fromString(id);
        name = n;
        number = next;
        next++;
        parametr = tS;
        paramDeviation = 0;
        timeServ = parametr;
        buffer = 0;

        minTime = Double.MAX_VALUE;
        num = 0;
        mean = 0;
        observedMax = buffer;
        observedMin = buffer;
        priority = 0;
        probability = 1.0;
        distribution = null;
        timeOut = Double.MAX_VALUE;
        this.minEvent();
    }

    /**
     * @param id unique number for saving on server*
     * @param n name of transition
     * @param tS timed delay
     * @param prior value of priority
     */
    public PetriTAlt(String id, String n, double tS, int prior) {
        this(id, n, tS);
        priority = prior;
    }

    public PetriTAlt(PetriTAlt transition) {
        this(transition.getName(), transition.getParameter());
        setDistribution(transition.getDistribution(), transition.getParameter());
        priority = transition.getPriority();
        probability = transition.getProbability();
        number = next;
        next++;
        buffer = transition.getBuffer();
        paramDeviation = transition.getParamDeviation();
    }

    /**
     * @param id unique number for saving on server*
     * @param n name of transition
     * @param tS timed delay
     * @param prob value of probability
     */
    public PetriTAlt(String id, String n, double tS, double prob) {
        this(id, n,tS);
        probability = prob;
    }
    /**
     * @param id unique number for saving on server*
     * @param n name of transition
     */
    public PetriTAlt(String id, String n) {
        this(id, n,0.0);
    }


    /**
     * Set the counter of transitions to zero.
     */
    public static void initNext() { //ініціалізація лічильника нульовим значенням
        next = 0;
    }

    /**
     * Recalculates the mean value
     *
     * @param a value for recalculate of mean value (value equals product of
     * buffer and time divided by time modeling)
     */
    public void changeMean(double a) {
        mean = mean + (buffer - mean) * a;
    }

    /**
     * @return the timeOut
     */
    public double getTimeOut() {
        return timeOut;
    }

    /**
     *
     * @return mean value of quantity of markers
     */
    public double getMean() {
        return mean;
    }

    public double getObservedMax() {
        return observedMax;
    }

    public double getObservedMin() {
        return observedMin;
    }

    /**
     *
     * @return the value of priority
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Set the new value of priority
     *
     * @param r - the new value of priority
     */
    public void setPriority(int r) {
        priority = r;
    }

    /**
     *
     * @return the value of priority
     */
    public double getProbability() {
        return probability;
    }

    /**
     * Set the new value of probability
     *
     * @param v the value of probability
     */
    public void setProbability(double v) {
        probability = v;
    }

    /**
     *
     * @return the numbers of planed moments of markers outputs
     */
    public int getBuffer() {
        return buffer;
    }

    /**
     * This method sets the distribution of service time
     *
     * @param s the name of distribution as "exp", "norm", "unif". If <i>s</i>
     * equals null then the service time is determine value
     * @param param - the mean value of service time. If s equals null then the
     * service time equals <i>param</i>.
     */
    public void setDistribution(String s, double param) {
        distribution = s;
        parametr = param;
        timeServ = parametr; // якщо s==null, то передається час обслуговування
    }

    /**
     *
     * @return current value of service time
     */
    public double getTimeServ() {
        double a = timeServ;
        if (distribution != null)
        {
            a = generateTimeServ();
        }
        if (a < 0) {
            JOptionPane.showMessageDialog(null, "Negative time delay was generated : time == " + a + ".\n Transition '" + this.name + "'.");
            a = getTimeServ();
        }
        return a;
    }

    /**
     *
     * @return mean value of service time
     */
    public double getParameter() {
        return parametr;
    }

    /**
     * Set distribution parameter of service time
     *
     * @param p the mean value of service time
     */
    public void setParameter(double p) {
        parametr = p;
        timeServ = parametr;
    }

    /**
     * Generating the value of service time
     *
     * @return value of service time which has been generated
     */
    public double generateTimeServ() {
        try {
            if (distribution != null) {
                if (distribution.equalsIgnoreCase("exp")) {
                    timeServ = FunRand.exp(parametr);
                } else if (distribution.equalsIgnoreCase("unif")) {
                    timeServ = FunRand.unif(parametr - paramDeviation, parametr + paramDeviation);
                } else if (distribution.equalsIgnoreCase("norm")) {
                    timeServ = FunRand.norm(parametr, paramDeviation);
                }
            } else {
                timeServ = parametr; // детерміноване значення
            }
        } catch (ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay ex) {
            log.error("Failed to compute service time", ex);
        }
        return timeServ;
    }

    /**
     *
     * @return the name of transition
     */
    public String getName() {
        return name;
    }

    /**
     *
     * @param s name of transition
     */
    public void setName(String s) {
        name = s;
    }

    /**
     *
     * @return the time of nearest event
     */
    public double getMinTime() {
        this.minEvent();
        return minTime;
    }

    /**
     *
     * @return num the channel number of transition accordance to nearest event
     */
    public int getNum() {
        return num;
    }

    /**
     *
     * @return the number of transition
     */
    public int getNumber() {
        return number;
    }

    /**
     *
     * @param n - the number of place that is added to input places of
     * transition
     */
    public void addInP(int n) {
        inP.add(n);
    }

    /**
     *
     * @param n - the number of place that is added to output places of
     * transition
     */
    public void addOutP(int n) {
        getOutP().add(n);
    }

    /**
     * This method determines the places which is input for the transition. <br>
     * The class PetriNet use this method for creating net with given arrays of
     * places, transitions, input arcs and output arcs.
     *
     * @param arcs array of input arcs
     * @throws ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay if Petri net has invalid structure
     */
    public void createInP(ArcInAlt[] arcs) throws ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay {
        inPwithInf.clear();
        quantInwithInf.clear();
        inP.clear();
        quantIn.clear();
        for (ArcInAlt arc: arcs) {
            if (arc.getNumT() == this.getNumber()) {
                if (arc.getIsInf()) {
                    inPwithInf.add(arc.getNumP());
                    quantInwithInf.add(arc.getQuantity());
                } else {
                    inP.add(arc.getNumP());
                    quantIn.add(arc.getQuantity());
                }
            }
        }
        // Not validated here: a net may still be under construction, so a transition whose
        // input arcs have not been drawn yet legitimately has nothing at this point. See
        // PetriNet#validateStructure(), which runs once the net is complete.
    }

    /**
     * This method determines the places which is output for the transition.
     * <br>
     * The class PetriNet use this method for creating net with given arrays of
     * places, transitions, input arcs and output arcs.
     *
     * @param arcs array of output arcs
     * @throws ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay if Petri net has invalid structure
     */
    public void createOutP(ArcOutAlt[] arcs) throws ExceptionInvalidTimeDelay {
        getOutP().clear();
        quantOut.clear();
        for (ArcOutAlt arc: arcs) {
            if ( arc.getNumT() == this.getNumber()) {
                getOutP().add(arc.getNumP());
                quantOut.add(arc.getQuantity());
            }
        }
        if (getOutP().isEmpty()) {
            log.warn("Transition {} has no output places (acts as a sink transition)", this.getName());
        }
    }

    /**
     *
     * @param n the channel number of transition accordance to nearest event
     */
    public void setNum(int n) {
        num = n;

    }

    /**
     *
     * @param n number of transition
     */
    public void setNumber(int n) {
        number = n;

    }

    public boolean condition(PetriPAlt[] pp) {
        if(buffer > 0) return false;
        for (int i = 0; i < inP.size(); i++)
            if (pp[inP.get(i)].getMark() < quantIn.get(i)) return false;
        for (int i = 0; i < inPwithInf.size(); i++)
            if (pp[inPwithInf.get(i)].getMark() < quantInwithInf.get(i)) return false;
        return true;
    }

    public void actIn(PetriPAlt[] pp, double currentTime) {
        if (!this.condition(pp)) return;

        for (int i = 0; i < inP.size(); i++) {
            pp[inP.get(i)].decreaseMark(quantIn.get(i));
        }
        timeOut = currentTime + this.getTimeServ();

        if(moments){
            inMoments.add(currentTime);
        }
        buffer++;
        if (observedMax < buffer && isWarmedUp) {
            observedMax = buffer;
        }
        this.minEvent();
    }

    public void actOut(PetriPAlt[] pp, double currentTime) {  // parameter current time ia added by Inna 11.07.2018 for protocol events
        if (buffer > 0) {
            for (int i = 0; i < outP.size(); i++) {
                pp[outP.get(i)].increaseMark(quantOut.get(i));
            }
            timeOut = Double.MAX_VALUE;

            if(moments){
                outMoments.add(currentTime);
            }
            buffer--;
            if (observedMin > buffer && isWarmedUp) {
                observedMin = buffer;
            }
        }
    }

    /**
     * Determines the transition nearest event among the events of its tokens
     * outputs. and the number of transition channel
     */
    public final void minEvent() {
        minTime = timeOut;
    }

    public void print() {
        log.info("{}   {}", timeOut, this.getName());
    }

    /**
     *
     * @return list of transition input places
     */
    public ArrayList<Integer> getInP() {
        return inP;
    }

    /**
     *
     * @return list of transition output places
     */
    public ArrayList<Integer> getOutP() {
        return outP;
    }

    /**
     * @return true if this transition has at least one input place it actually consumes from.
     *         A transition with none is structurally invalid: it would fire without ever being
     *         constrained.
     */
    public boolean hasConsumingInput() {
        return !inP.isEmpty();
    }

    /**
     *
     * @return true if list of output places is empty
     */
    public boolean isEmptyOutputPlacesList() {
        return getOutP().isEmpty();

    }

    /**
     *
     * @return PetriT object with parameters which copy current parameters of
     * this transition
     * @throws CloneNotSupportedException if Petri net has invalid structure
     */
    @Override
    public PetriTAlt clone() throws CloneNotSupportedException {
        PetriTAlt T = new PetriTAlt(name, parametr);
        T.setDistribution(distribution, parametr);
        T.setPriority(priority);
        T.setProbability(probability);
        T.setNumber(number); //номер зберігається для відтворення зв"язків між копіями позицій та переходів
        T.setBuffer(buffer);
        T.setParamDeviation(paramDeviation);
        return T;
    }

    public void setBuffer(int buff) {
        buffer = buff;
    }

    public String getDistribution() {
        return distribution;
    }

    public double getParamDeviation() {
        return paramDeviation;
    }

    public void setParamDeviation(double parameter) {
        paramDeviation = parameter;
    }

    /**
     * @return the inMoments
     */
    public ArrayList<Double> getInMoments() {
        return inMoments;
    }

    /**
     * @param inMoments the inMoments to set
     */
    public void setInMoments(ArrayList<Double> inMoments) {
        this.inMoments = inMoments;
    }

    /**
     * @return the outMoments
     */
    public ArrayList<Double> getOutMoments() {
        return outMoments;
    }

    /**
     * @param outMoments the outMoments to set
     */
    public void setOutMoments(ArrayList<Double> outMoments) {
        this.outMoments = outMoments;
    }

    /**
     * @return the moments
     */
    public boolean isMoments() {
        return moments;
    }

    /**
     * @param moments the moments to set
     */
    public void setMoments(boolean moments) {
        this.moments = moments;
    }

    public boolean isWarmedUp() {
        return isWarmedUp;
    }

    public void setWarmedUp(boolean warmedUp) {
        isWarmedUp = warmedUp;
    }
}
