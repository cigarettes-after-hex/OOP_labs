public class EmperorPenguin extends Penguin {
    private int maxDiveDepthMeters;
    private int colonySize;
    private boolean caringForChick;

    public EmperorPenguin(String name,
                          int age,
                          double weightKg,
                          PenguinHabitat habitat,
                          int maxDiveDepthMeters,
                          int colonySize,
                          boolean caringForChick) {
        super(name, age, weightKg, habitat);
        setMaxDiveDepthMeters(maxDiveDepthMeters);
        setColonySize(colonySize);
        setCaringForChick(caringForChick);
    }

    private EmperorPenguin(EmperorPenguin original) {
        super(original);
        setMaxDiveDepthMeters(original.maxDiveDepthMeters);
        setColonySize(original.colonySize);
        setCaringForChick(original.caringForChick);
    }

    @Override
    public EmperorPenguin copy() {
        return new EmperorPenguin(this);
    }

    public boolean canDiveTo(int depthMeters) {
        if (depthMeters <= 0) {
            throw new IllegalArgumentException(
                    "Глубина погружения должна быть больше 0"
            );
        }

        return depthMeters <= maxDiveDepthMeters;
    }

    public void addColonyMembers(int newcomers) {
        if (newcomers <= 0) {
            throw new IllegalArgumentException(
                    "Количество новых членов колонии должно быть больше 0"
            );
        }

        setColonySize(Math.addExact(colonySize, newcomers));
    }

    public void beginCaringForChick() {
        if (getAge() < 5) {
            throw new IllegalStateException(
                    "Пингвин ещё не достиг необходимого возраста."
            );
        }

        if (caringForChick) {
            throw new IllegalStateException(
                    "Пингвин уже заботится о птенце."
            );
        }

        setCaringForChick(true);
    }

    @Override
    public String getInfo() {
        return super.getInfo()
                + ", максимальная глубина: " + maxDiveDepthMeters + " м"
                + ", пингвинов в колонии: " + colonySize
                + ", заботится о птенце: " + (caringForChick ? "да" : "нет");
    }

    public int getMaxDiveDepthMeters() {
        return maxDiveDepthMeters;
    }

    public void setMaxDiveDepthMeters(int maxDiveDepthMeters) {
        if (maxDiveDepthMeters <= 0) {
            throw new IllegalArgumentException(
                    "Максимальная глубина должна быть больше 0"
            );
        }

        this.maxDiveDepthMeters = maxDiveDepthMeters;
    }

    public int getColonySize() {
        return colonySize;
    }

    public void setColonySize(int colonySize) {
        if (colonySize <= 0) {
            throw new IllegalArgumentException(
                    "Размер колонии должен быть больше 0"
            );
        }

        this.colonySize = colonySize;
    }

    public boolean isCaringForChick() {
        return caringForChick;
    }

    public void setCaringForChick(boolean caringForChick) {
        this.caringForChick = caringForChick;
    }
}