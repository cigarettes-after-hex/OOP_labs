package lab1;

public class Main {
    public static void main(String[] args) {

        PrescriptionMedicine medicine =
                new PrescriptionMedicine(
                        "Амоксициллин",
                        "Фармстандарт",
                        450.0,
                        "Амоксициллин",
                        "Таблетки",
                        24,
                        20,
                        "RX-12345",
                        "Иванов И.И.",
                        1500
                );

        PharmaceuticalProduct product = medicine;

        System.out.println("Информация о лекарстве:");
        System.out.println(product.getInfo());

        medicine.applyDiscount(10);

        System.out.println(
                "Цена после скидки: "
                        + medicine.getPrice()
                        + " руб."
        );

        int quantity = 2;
        double paidAmount = 1000;

        double totalCost = medicine.calculateTotalCost(quantity);

        System.out.println(
                "Количество упаковок: "
                        + quantity
        );

        System.out.println(
                "Стоимость покупки: "
                        + totalCost
                        + " руб."
        );

        System.out.println(
                "Покупатель дал "
                        + paidAmount
                        + " руб. Сдача: "
                        + medicine.calculateChange(paidAmount, quantity)
                        + " руб."
        );

        System.out.println(
                "Можно использовать после 12 месяцев хранения: "
                        + medicine.canBeUsedAfterStorage(12)
        );

        System.out.println(
                "На складе до поставки: "
                        + medicine.getStockQuantity()
        );

        medicine.addStock(5);

        System.out.println(
                "После поставки на складе: "
                        + medicine.getStockQuantity()
        );

        String enteredPrescription = "RX-12345";

        if (medicine.verifyPrescription(enteredPrescription)) {

            medicine.sellPackages(quantity);

            System.out.println(
                    "Рецепт правильный. Продано "
                            + quantity
                            + " упаковки."
            );

            System.out.println(
                    "После продажи осталось: "
                            + medicine.getStockQuantity()
            );

        } else {
            System.out.println(
                    "Неверный рецепт. Продажа запрещена."
            );
        }

        System.out.println(
                "Допустима ли доза 500 мг 2 раза в день: "
                        + medicine.checkDailyDose(500, 2)
        );

        medicine.updatePrescriptionData(
                "RX-54321",
                "Петров П.П."
        );

        System.out.println(
                "Новый номер рецепта: "
                        + medicine.getPrescriptionNumber()
        );

        System.out.println(
                "Новый врач: "
                        + medicine.getDoctorName()
        );

        System.out.println("Итоговая информация:");
        System.out.println(medicine.getInfo());
    }
}