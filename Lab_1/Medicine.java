package lab1;

public class Medicine extends PharmaceuticalProduct {
    private String activeIngredient;
    private String dosageForm;
    private int shelfLifeMonths;
    private int stockQuantity;

    public Medicine(String productName,
                    String manufacturer,
                    double price,
                    String activeIngredient,
                    String dosageForm,
                    int shelfLifeMonths,
                    int stockQuantity) {

        super(productName, manufacturer, price);

        setActiveIngredient(activeIngredient);
        setDosageForm(dosageForm);
        setShelfLifeMonths(shelfLifeMonths);
        setStockQuantity(stockQuantity);
    }

    @Override
    public String getInfo() {
        return super.getInfo() +
                ", действующее вещество: " + activeIngredient +
                ", форма: " + dosageForm +
                ", срок хранения: " + shelfLifeMonths + " мес." +
                ", на складе: " + stockQuantity + " уп.";
    }

    public boolean canBeUsedAfterStorage(int storedMonths) {
        if (storedMonths < 0) {
            throw new IllegalArgumentException(
                    "Количество месяцев не может быть отрицательным."
            );
        }

        return storedMonths <= shelfLifeMonths;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Количество упаковок должно быть больше 0."
            );
        }

        stockQuantity += quantity;
    }

    public void sellPackages(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Количество упаковок должно быть больше 0."
            );
        }

        if (quantity > stockQuantity) {
            throw new IllegalArgumentException(
                    "Недостаточно упаковок на складе."
            );
        }

        stockQuantity -= quantity;
    }

    public String getActiveIngredient() {
        return activeIngredient;
    }

    public void setActiveIngredient(String activeIngredient) {
        if (activeIngredient == null || activeIngredient.isBlank()) {
            throw new IllegalArgumentException(
                    "Действующее вещество не может быть пустым."
            );
        }

        this.activeIngredient = activeIngredient;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        if (dosageForm == null || dosageForm.isBlank()) {
            throw new IllegalArgumentException(
                    "Лекарственная форма не может быть пустой."
            );
        }

        this.dosageForm = dosageForm;
    }

    public int getShelfLifeMonths() {
        return shelfLifeMonths;
    }

    public void setShelfLifeMonths(int shelfLifeMonths) {
        if (shelfLifeMonths <= 0) {
            throw new IllegalArgumentException(
                    "Срок хранения должен быть больше 0."
            );
        }

        this.shelfLifeMonths = shelfLifeMonths;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Количество упаковок не может быть отрицательным."
            );
        }

        this.stockQuantity = stockQuantity;
    }
}