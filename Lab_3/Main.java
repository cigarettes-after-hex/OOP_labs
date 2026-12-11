import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public final class Main {
    private static final int HOUR = Worker.SECONDS_PER_HOUR;
    private static final long NOW = 10L * HOUR;
    private static final int SHIFT_HOURS = 2;
    private static final Product TEA = new Product(101, "чай");
    private static final Product COFFEE = new Product(202, "кофе");

    public static void main(String[] args) {
        checkSingleWarehouse();
        checkWarehouseChoice();
        checkPartialOrder();
        checkCourierAbsence();

        if (Main.class.desiredAssertionStatus()) {
            checkCompleteOrderPreferred();
            checkShiftWithoutWarehouse();
            System.out.println("Все проверки assert прошли.");
        }

        if (args.length > 0 && args[0].equals("--interactive")) {
            askAboutPartialOrder();
        }
    }

    private static void checkSingleWarehouse() {
        Warehouse warehouse = new Warehouse("Основной", 10, 10);
        Supplier supplier = new Supplier();
        supplier.addStock(TEA, 5);
        supplier.addStock(COFFEE, 3);
        int supplied = warehouse.restock(supplier, TEA.getId(), 8);
        warehouse.restock(supplier, COFFEE.getId(), 3);
        assert supplied == 5 && supplier.getStock(TEA.getId()) == 0;

        Courier courier = startTeam(warehouse, NOW, 0);
        User user = User.register("Ольга", "ул. Садовая, 12", 13, 14);
        Order order = user.createOrder(Map.of(TEA.getId(), 2, COFFEE.getId(), 1));
        DeliveryService service = new DeliveryService(List.of(warehouse));
        DeliveryService.Result result = service.placeOrder(order, NOW, true);
        assert result == DeliveryService.Result.ACCEPTED;

        DeliveryPlan plan = order.getDeliveryPlan();
        long assemblyTime = plan.assemblyEnd - plan.assemblyStart;
        assert warehouse.getStock(TEA.getId()) == 3 && warehouse.getStock(COFFEE.getId()) == 2;
        assert assemblyTime == 90 && plan.pickupTime == plan.assemblyEnd;
        assert plan.deliveryTime - plan.pickupTime == 60 + 150 + 60;
        assert plan.returnTime - plan.deliveryTime == 150;
        assert order.getStatusAt(plan.deliveryTime) == Order.Status.DELIVERED;
        assert courier.isBusyAt(plan.returnTime - 1) && !courier.isBusyAt(plan.returnTime);

        long shiftEnd = NOW + SHIFT_HOURS * HOUR;
        courier.finishShift(shiftEnd);
        courier.finishShift(shiftEnd);
        assert courier.getBalance() == 600;
        courier.startShift(shiftEnd, 1);
        assert courier.isOnShiftAt(shiftEnd);

        System.out.printf("1. Один склад: получено %d из 8 упаковок чая. Сборка — %d с, вручение — через %d с.%n",
                supplied, assemblyTime, plan.deliveryTime - NOW);
    }

    private static void checkWarehouseChoice() {
        Warehouse closed = new Warehouse("Закрытый", 10, 10, 11, 18);
        Warehouse near = new Warehouse("Ближний", 10, 10);
        Warehouse fast = new Warehouse("Быстрый", 13, 14, 9, 18);
        for (Warehouse warehouse : List.of(closed, near, fast)) {
            stockTea(warehouse, 2);
        }
        startTeam(closed, NOW, 0);
        startTeam(near, NOW + 120, 0);
        startTeam(fast, NOW, 0);

        User user = User.register("Вера", "ул. Речная, 6", 10, 10);
        Order order = user.createOrder(Map.of(TEA.getId(), 1));
        DeliveryService service = new DeliveryService(List.of(closed, near, fast));
        DeliveryService.Result result = service.placeOrder(order, NOW, false);

        assert result == DeliveryService.Result.ACCEPTED;
        DeliveryPlan plan = order.getDeliveryPlan();
        assert !closed.isOpenAt(NOW) && plan.warehouse == fast;
        assert plan.pickupTime == NOW + 45 && plan.deliveryTime == NOW + 315;
        assert closed.getStock(TEA.getId()) == 2 && near.getStock(TEA.getId()) == 2;
        System.out.printf("2. Несколько складов: выбран «%s». Курьер заберёт заказ через %d с.%n",
                plan.warehouse.getName(), plan.pickupTime - NOW);
    }

    private static void checkCompleteOrderPreferred() {
        Warehouse partial = new Warehouse("С частичным запасом", 10, 10);
        Warehouse complete = new Warehouse("С полным запасом", 10, 10);
        stockTea(partial, 2);
        stockTea(complete, 4);
        startTeam(partial, NOW, 0);
        startTeam(complete, NOW + 60, 0);

        User user = User.register("Вера", "ул. Речная, 6", 10, 10);
        Order order = user.createOrder(Map.of(TEA.getId(), 4));
        DeliveryService service = new DeliveryService(List.of(partial, complete));
        DeliveryService.Result result = service.placeOrder(order, NOW, missing -> {
            throw new AssertionError("Есть склад, который может собрать заказ целиком");
        });

        assert result == DeliveryService.Result.ACCEPTED;
        assert order.getDeliveryPlan().warehouse == complete;
        assert partial.getStock(TEA.getId()) == 2 && complete.getStock(TEA.getId()) == 0;
    }

    private static void checkPartialOrder() {
        Warehouse warehouse = new Warehouse("Основной", 10, 10);
        stockTea(warehouse, 2);
        Courier courier = startTeam(warehouse, NOW, 0);
        User user = User.register("Ирина", "ул. Лесная, 5", 12, 12);
        Map<Integer, Integer> items = Map.of(TEA.getId(), 4);
        DeliveryService service = new DeliveryService(List.of(warehouse));

        Order declined = user.createOrder(items);
        DeliveryService.Result refusal = service.placeOrder(declined, NOW, false);
        assert refusal == DeliveryService.Result.DECLINED;
        assert declined.getStatusAt(NOW) == Order.Status.CANCELLED;
        assert warehouse.getStock(TEA.getId()) == 2 && !courier.isBusyAt(NOW + 45);

        Order accepted = user.createOrder(items);
        DeliveryService.Result approval = service.placeOrder(accepted, NOW, true);
        assert approval == DeliveryService.Result.ACCEPTED;
        assert accepted.getDeliveryPlan().acceptedItems.equals(Map.of(TEA.getId(), 2));
        assert warehouse.getStock(TEA.getId()) == 0;
        System.out.println("3. Частичный заказ: отказ сохраняет остатки, согласие списывает доступные товары.");
    }

    private static void checkCourierAbsence() {
        Warehouse warehouse = new Warehouse("Основной", 10, 10);
        stockTea(warehouse, 2);
        Courier courier = startTeam(warehouse, NOW, 1);
        User user = User.register("Алексей", "ул. Полевая, 8", 11, 11);
        Order order = user.createOrder(Map.of(TEA.getId(), 1));
        DeliveryService service = new DeliveryService(List.of(warehouse));
        DeliveryService.Result result = service.placeOrder(order, NOW, true);

        assert result == DeliveryService.Result.UNAVAILABLE && !courier.isOnShiftAt(NOW);
        assert warehouse.getStock(TEA.getId()) == 2;
        courier.finishShift(NOW + SHIFT_HOURS * HOUR);
        assert courier.getBalance() == -200;
        System.out.printf("4. Неявка курьера: заказ отменён, штраф — %d руб.%n", -courier.getBalance());
    }

    private static void checkShiftWithoutWarehouse() {
        Storekeeper storekeeper = new Storekeeper("Анна");
        try {
            storekeeper.startShift(NOW, SHIFT_HOURS);
            throw new AssertionError("Работник без склада смог начать смену");
        } catch (IllegalStateException expected) {
            assert !storekeeper.isOnShiftAt(NOW);
        }
    }

    private static void askAboutPartialOrder() {
        Warehouse warehouse = new Warehouse("Основной", 10, 10);
        stockTea(warehouse, 2);
        startTeam(warehouse, NOW, 0);
        User user = User.register("Ирина", "ул. Лесная, 5", 12, 12);
        Order order = user.createOrder(Map.of(TEA.getId(), 4));
        DeliveryService service = new DeliveryService(List.of(warehouse));

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            DeliveryService.Result result = service.placeOrder(order, NOW, missing -> {
                System.out.printf("Не хватает чая: %d уп.%n", missing.get(TEA.getId()));
                System.out.println("Согласны на частичный заказ? Введите 1 (да) или 2 (нет).");
                String answer = scanner.hasNextLine() ? scanner.nextLine().strip() : "";
                return answer.equals("1") || answer.equalsIgnoreCase("да");
            });
            System.out.println(result.getMessage());
        }
    }

    private static void stockTea(Warehouse warehouse, int quantity) {
        Supplier supplier = new Supplier();
        supplier.addStock(TEA, quantity);
        warehouse.restock(supplier, TEA.getId(), quantity);
    }

    private static Courier startTeam(Warehouse warehouse, long time, double absenceProbability) {
        Storekeeper storekeeper = new Storekeeper("Анна");
        Courier courier = new Courier("Иван", absenceProbability, 200);
        warehouse.addStorekeeper(storekeeper);
        warehouse.addCourier(courier);
        storekeeper.startShift(time, SHIFT_HOURS);
        courier.startShift(time, SHIFT_HOURS);
        return courier;
    }
}
