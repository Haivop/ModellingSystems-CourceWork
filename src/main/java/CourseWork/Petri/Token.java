package CourseWork.Petri;

import java.io.Serializable;

public record Token(
        int suitId,
        double arrivalTime,
        double end_time
) implements Serializable {
    public static final int NO_SUIT = -1;
    public static final Token NONE = new Token(NO_SUIT, Double.MAX_VALUE, Double.MAX_VALUE);
    private static int NEXT_SUIT = 0;

    public synchronized static Token newSuit(double arrival) {
        return new Token(NEXT_SUIT++, arrival, Double.MAX_VALUE);
    }

    public Token setEndTime(double time) {
        return new Token(this.suitId, this.arrivalTime, time);
    }

    /**
     * Занулити відрахунок індексів костюмів
     */
    public synchronized static void initNextSuitId() {
        NEXT_SUIT = 0;
    }

    public boolean hasSuit() {
        return suitId != NO_SUIT;
    }
}