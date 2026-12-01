package CourseWork;

public class LaundryConfig {
    private final double damageProb;
    private final double arrivalInterval;
    private final double op1Time;
    private final double op2Time ;
    private final double op3Time;
    private final double op4Time;
    private final double op4TimeDamaged;
    private final double op5Time;
    private final double op2DamageProb;
    private final double op3DamageProb;

    private static final String[] configNames = new String[]{
            "Інтервал надходження",
            "Часова затримка оператора 1",
            "Часова затримка оператора 2",
            "Часова затримка оператора 3",
            "Часова затримка оператора 4 (цілі)",
            "Часова затримка оператора 4 (пошкоджені)",
            "Часова затримка оператора 5",
            "Ймовірність пошкодження оператором 2",
            "Ймовірність пошкодження оператором 3"
    };

    public LaundryConfig (
            double arrivalInterval,
            double op1Time,
            double op2Time,
            double op3Time,
            double op4Time,
            double op4TimeDamaged,
            double op5Time,
            double op2DamageProb,
            double op3DamageProb
    ) {
        double damageProb = 1 - ((1 - op2DamageProb) * (1 - op3DamageProb));
        validateConfig(arrivalInterval, op1Time, op2Time, op3Time, op4Time, op4TimeDamaged, op5Time, damageProb);

        this.arrivalInterval = arrivalInterval;
        this.op1Time = op1Time;
        this.op2Time = op2Time;
        this.op3Time = op3Time;
        this.op4Time = op4Time;
        this.op4TimeDamaged = op4TimeDamaged;
        this.op5Time = op5Time;
        this.op2DamageProb = op2DamageProb;
        this.op3DamageProb = op3DamageProb;
        this.damageProb = damageProb;
    }

    public LaundryConfig (
            double arrivalInterval,
            double op1Time,
            double op2Time,
            double op3Time,
            double op4Time,
            double op4TimeDamaged,
            double op5Time,
            double damageProb
    ) {
        validateConfig(arrivalInterval, op1Time, op2Time, op3Time, op4Time, op4TimeDamaged, op5Time, damageProb);
        this.arrivalInterval = arrivalInterval;
        this.op1Time = op1Time;
        this.op2Time = op2Time;
        this.op3Time = op3Time;
        this.op4Time = op4Time;
        this.op4TimeDamaged = op4TimeDamaged;
        this.op5Time = op5Time;
        this.damageProb = damageProb;
        this.op2DamageProb = damageProb;
        this.op3DamageProb = 0;
    }

    private static void validateConfig(
            double arrivalInterval,
            double op1Time,
            double op2Time,
            double op3Time,
            double op4Time,
            double op4TimeDamaged,
            double op5Time,
            double damageProb
    ){
        if(arrivalInterval < 0) throw new IllegalArgumentException("Arrival interval cannot be negative");
        if(op1Time < 0) throw new IllegalArgumentException("Op1 time cannot be negative");
        if(op2Time < 0) throw new IllegalArgumentException("Op2 time cannot be negative");
        if(op3Time < 0) throw new IllegalArgumentException("Op3 time cannot be negative");
        if(op4Time < 0) throw new IllegalArgumentException("Op4 time cannot be negative");
        if(op4TimeDamaged < 0) throw new IllegalArgumentException("Op4 time damaged cannot be negative");
        if(op5Time < 0) throw new IllegalArgumentException("Op5 time cannot be negative");
        if(damageProb < 0 || damageProb > 1) throw new IllegalArgumentException("Probability cannot be or higher than 1");
    }

    public static final LaundryConfig DEFAULT = new LaundryConfig(
            10,
            6, 5, 4, 5, 8, 12,
            0.05, 0.1
    );

    public double getDamageProbability() {
        return damageProb;
    }

    public LaundryConfig(){
        this(
            10,
            6, 5, 4, 5, 8, 12,
            0.05, 0.1
        );
    }

    public double getArrivalInterval() {
        return arrivalInterval;
    }

    public double getOp1Time() {
        return op1Time;
    }

    public double getOp2Time() {
        return op2Time;
    }

    public double getOp3Time() {
        return op3Time;
    }

    public double getOp4Time() {
        return op4Time;
    }

    public double getOp4TimeDamaged() {
        return op4TimeDamaged;
    }

    public double getOp5Time() {
        return op5Time;
    }

    public static String[] getConfigNames() {
        return configNames;
    }

    public double[] configToValues() {
        return new double[]{
                this.arrivalInterval,
                this.op1Time,
                this.op2Time,
                this.op3Time,
                this.op4Time,
                this.op4TimeDamaged,
                this.op5Time,
                this.op2DamageProb,
                this.op3DamageProb
        };
    }

    public static LaundryConfig valuesToConfig(double[] values) {
        if(values.length == configNames.length - 1) {
            return new LaundryConfig(
                    values[0],
                    values[1],
                    values[2],
                    values[3],
                    values[4],
                    values[5],
                    values[6],
                    values[7]
            );
        }
        return new LaundryConfig(
                values[0],
                values[1],
                values[2],
                values[3],
                values[4],
                values[5],
                values[6],
                values[7],
                values[8]
        );
    }
}
