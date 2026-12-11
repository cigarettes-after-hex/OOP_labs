public class Penguin implements Prototype<Penguin> {
    private String name;
    private int age;
    private double weightKg;
    private PenguinHabitat habitat;

    public Penguin(String name, int age, double weightKg, PenguinHabitat habitat) {
        setName(name);
        setAge(age);
        setWeightKg(weightKg);
        setHabitat(habitat);
    }

    protected Penguin(Penguin original) {
        this(original.name, original.age, original.weightKg, original.habitat);
    }

    @Override
    public Penguin copy() {
        return new Penguin(this);
    }

    public String swim(int distanceMeters) {
        if (distanceMeters <= 0) {
            throw new IllegalArgumentException(
                    "Дистанция должна быть больше 0"
            );
        }

        return name + " проплыл " + distanceMeters + " м";
    }

    public void eatFish(double fishKg) {
        if (!Double.isFinite(fishKg) || fishKg <= 0) {
            throw new IllegalArgumentException(
                    "Масса рыбы должна быть положительным конечным числом"
            );
        }

        setWeightKg(weightKg + fishKg * 0.2);
    }

    public void celebrateBirthday() {
        setAge(Math.addExact(age, 1));
    }

    public String getInfo() {
        return "Имя: " + name
                + ", возраст: " + age + " лет"
                + ", вес: " + weightKg + " кг"
                + ", среда обитания: [" + habitat.getInfo() + "]";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Имя пингвина не может быть пустым"
            );
        }

        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException(
                    "Возраст пингвина не может быть отрицательным"
            );
        }

        this.age = age;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException(
                    "Вес пингвина должен быть положительным конечным числом"
            );
        }

        this.weightKg = weightKg;
    }

    public PenguinHabitat getHabitat() {
        return habitat.copy();
    }

    public void setHabitat(PenguinHabitat habitat) {
        if (habitat == null) {
            throw new IllegalArgumentException(
                    "Среда обитания не может быть null"
            );
        }

        this.habitat = habitat.copy();
    }
}
