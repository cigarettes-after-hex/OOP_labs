public final class Courier extends Worker {
    private final double absenceProbability;
    private final int absencePenalty;

    public Courier(String name, double absenceProbability, int absencePenalty) {
        super(name);
        if (!(0 <= absenceProbability && absenceProbability <= 1) || absencePenalty < 0) {
            throw new IllegalArgumentException("Вероятность должна быть от 0 до 1, штраф неотрицательным");
        }
        this.absenceProbability = absenceProbability;
        this.absencePenalty = absencePenalty;
    }

    @Override
    protected boolean attendsShift() {
        return Math.random() >= absenceProbability;
    }

    @Override
    protected int missedShiftPenalty() {
        return absencePenalty;
    }
}