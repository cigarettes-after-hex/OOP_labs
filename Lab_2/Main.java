public class Main {
    private String demonstrationName;
    private Penguin standardPrototype;
    private EmperorPenguin emperorPrototype;

    public Main(String demonstrationName,
                Penguin standardPrototype,
                EmperorPenguin emperorPrototype) {
        setDemonstrationName(demonstrationName);
        setStandardPrototype(standardPrototype);
        setEmperorPrototype(emperorPrototype);
    }

    public void demonstrateStandardCopy() {
        Penguin copy = standardPrototype.copy();
        copy.setName("Пин");
        copy.celebrateBirthday();
        copy.eatFish(1.0);

        System.out.println("\n1. Клонирование обычного пингвина:");
        System.out.println("Оригинал: " + standardPrototype.getInfo());
        System.out.println("Копия:    " + copy.getInfo());
        System.out.println(copy.swim(200));
    }

    public void demonstrateEmperorCopy() {
        Prototype<Penguin> prototype = emperorPrototype;
        Penguin result = prototype.copy();

        if (!(result instanceof EmperorPenguin)) {
            throw new IllegalStateException(
                    "Копия должна сохранить тип императорского пингвина"
            );
        }

        EmperorPenguin copy = (EmperorPenguin) result;
        copy.setName("Импи");
        copy.addColonyMembers(10);
        copy.beginCaringForChick();

        System.out.println("\n2. Клонирование императорского пингвина:");
        System.out.println("Оригинал: " + emperorPrototype.getInfo());
        System.out.println("Копия:    " + copy.getInfo());
        System.out.println("Может нырнуть на 400 м: " + copy.canDiveTo(400));
    }

    public void demonstrateDeepCopy() {
        Penguin copy = standardPrototype.copy();
        PenguinHabitat newHabitat = copy.getHabitat();
        newHabitat.changeTemperature(5);
        newHabitat.expandIceArea(300);
        copy.setHabitat(newHabitat);

        System.out.println("\n3. Проверка глубокого копирования:");
        System.out.println("Среда оригинала: "
                + standardPrototype.getHabitat().getInfo());
        System.out.println("Среда копии:     "
                + copy.getHabitat().getInfo());
        System.out.println("Среда копии подходит для 50 пингвинов: "
                + copy.getHabitat().canSupportColony(50));
    }

    public String getDemonstrationName() {
        return demonstrationName;
    }

    public void setDemonstrationName(String demonstrationName) {
        if (demonstrationName == null || demonstrationName.isBlank()) {
            throw new IllegalArgumentException(
                    "Название демонстрации не может быть пустым"
            );
        }

        this.demonstrationName = demonstrationName;
    }

    public Penguin getStandardPrototype() {
        return standardPrototype.copy();
    }

    public void setStandardPrototype(Penguin standardPrototype) {
        if (standardPrototype == null) {
            throw new IllegalArgumentException(
                    "Прототип пингвина не может быть null"
            );
        }

        this.standardPrototype = standardPrototype.copy();
    }

    public EmperorPenguin getEmperorPrototype() {
        return emperorPrototype.copy();
    }

    public void setEmperorPrototype(EmperorPenguin emperorPrototype) {
        if (emperorPrototype == null) {
            throw new IllegalArgumentException(
                    "Прототип императорского пингвина не может быть null"
            );
        }

        this.emperorPrototype = emperorPrototype.copy();
    }

    public static void main(String[] args) {
        PenguinHabitat antarctica = new PenguinHabitat("Антарктида", -25, 1000);

        Penguin penguin = new Penguin("Пип", 3, 12.5, antarctica);
        EmperorPenguin emperor = new EmperorPenguin(
                "Император", 7, 30.0, antarctica, 550, 100, false
        );

        Main demonstration = new Main(
                "Лабораторная работа №2: паттерн Прототип",
                penguin,
                emperor
        );

        System.out.println(demonstration.getDemonstrationName());
        demonstration.demonstrateStandardCopy();
        demonstration.demonstrateEmperorCopy();
        demonstration.demonstrateDeepCopy();
    }
}