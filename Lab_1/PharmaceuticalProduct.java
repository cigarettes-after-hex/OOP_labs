package lab1;

public class PharmaceuticalProduct {
    private String productName;
    private String manufacturer;
    private double price;

    public PharmaceuticalProduct(String productName,
                                 String manufacturer,
                                 double price) {
        setProductName(productName);
        setManufacturer(manufacturer);
        setPrice(price);
    }

    public String getInfo() {
        return "Название: " + productName +
                ", производитель: " + manufacturer +
                ", цена: " + price + " руб.";
    }

    public void applyDiscount(double percent) {
        if (percent <= 0 || percent > 100) {
            throw new IllegalArgumentException(
                    "Скидка должна быть больше 0 и не больше 100."
            );
        }

        price = price - price * percent / 100;
    }

    public double calculateTotalCost(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Количество упаковок должно быть больше 0."
            );
        }

        return price * quantity;
    }

    public double calculateChange(double paidAmount, int quantity) {
        if (paidAmount < 0) {
            throw new IllegalArgumentException(
                    "Сумма покупателя не может быть отрицательной."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Количество упаковок должно быть больше 0."
            );
        }

        double totalCost = calculateTotalCost(quantity);

        if (paidAmount < totalCost) {
            throw new IllegalArgumentException(
                    "Покупатель дал недостаточно денег."
            );
        }

        return paidAmount - totalCost;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Название продукта не может быть пустым."
            );
        }

        this.productName = productName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        if (manufacturer == null || manufacturer.isBlank()) {
            throw new IllegalArgumentException(
                    "Производитель не может быть пустым."
            );
        }

        this.manufacturer = manufacturer;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException(
                    "Цена должна быть больше 0."
            );
        }

        this.price = price;
    }
}