import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Warehouse {
    private static final long SECONDS_PER_DAY = 24 * Worker.SECONDS_PER_HOUR;
    private static final int SECONDS_PER_ITEM_TYPE = 45;
    private static final int SECONDS_PER_DISTANCE_UNIT = 30;
    private static final int TRANSFER_SECONDS = 60;

    private final String name;
    private final Coordinates coordinates;
    private final long openingTime;
    private final long openDuration;
    private final Map<Integer, Integer> stock = new HashMap<>();
    private final List<Storekeeper> storekeepers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();

    public Warehouse(String name, int x, int y) {
        this(name, x, y, 0, 24);
    }

    public Warehouse(String name, int x, int y, int openingHour, int closingHour) {
        if (openingHour < 0 || openingHour >= 24 || closingHour < 0 || closingHour > 24
                || openingHour == closingHour) {
            throw new IllegalArgumentException("Задайте часы работы склада");
        }
        this.name = name;
        this.coordinates = new Coordinates(x, y);
        this.openingTime = (long) openingHour * Worker.SECONDS_PER_HOUR;
        long duration = (long) (closingHour - openingHour) * Worker.SECONDS_PER_HOUR;
        this.openDuration = duration > 0 ? duration : duration + SECONDS_PER_DAY;
    }

    public String getName() {
        return name;
    }

    public int getStock(int productId) {
        return stock.getOrDefault(productId, 0);
    }

    public int restock(Supplier supplier, int productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
        int available = getStock(productId);
        Math.addExact(available, Math.min(quantity, supplier.getStock(productId)));
        int supplied = supplier.supply(productId, quantity);
        if (supplied > 0) {
            stock.put(productId, available + supplied);
        }
        return supplied;
    }

    public void addStorekeeper(Storekeeper storekeeper) {
        storekeeper.assignTo(this);
        storekeepers.add(storekeeper);
    }

    public void addCourier(Courier courier) {
        courier.assignTo(this);
        couriers.add(courier);
    }

    public boolean isOpenAt(long time) {
        return secondsSinceOpening(time) < openDuration;
    }

    private long secondsSinceOpening(long time) {
        return Math.floorMod(time - openingTime, SECONDS_PER_DAY);
    }

    DeliveryPlan plan(Order order, long time) {
        if (!isOpenAt(time)) {
            return null;
        }
        Map<Integer, Integer> accepted = new LinkedHashMap<>();
        Map<Integer, Integer> missing = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> item : order.getRequestedItems().entrySet()) {
            int id = item.getKey();
            int requested = item.getValue();
            int available = Math.min(requested, getStock(id));
            if (available > 0) {
                accepted.put(id, available);
            }
            if (available < requested) {
                missing.put(id, requested - available);
            }
        }
        if (accepted.isEmpty()) {
            return null;
        }

        long assemblyDuration = (long) accepted.size() * SECONDS_PER_ITEM_TYPE;
        long assemblyStart = Long.MAX_VALUE;
        Storekeeper selectedStorekeeper = null;
        for (Storekeeper storekeeper : storekeepers) {
            long start = firstStartDuringOpening(storekeeper, time, assemblyDuration, assemblyDuration);
            if (start >= 0 && start < assemblyStart) {
                assemblyStart = start;
                selectedStorekeeper = storekeeper;
            }
        }
        if (selectedStorekeeper == null) {
            return null;
        }
        long assemblyEnd = assemblyStart + assemblyDuration;

        double distance = coordinates.distanceTo(order.getUser().getCoordinates());
        long travelTime = (long) Math.ceil(distance * SECONDS_PER_DISTANCE_UNIT);
        long deliveryDuration = 2 * TRANSFER_SECONDS + travelTime;
        long roundTripDuration = deliveryDuration + travelTime;
        long pickupTime = Long.MAX_VALUE;
        Courier selectedCourier = null;
        for (Courier courier : couriers) {
            // Склад должен быть открыт при выдаче. Курьер занят до возвращения.
            long start = firstStartDuringOpening(courier, assemblyEnd, roundTripDuration, 0);
            if (start >= 0 && start < pickupTime) {
                pickupTime = start;
                selectedCourier = courier;
            }
        }
        if (selectedCourier == null) {
            return null;
        }
        return new DeliveryPlan(this, accepted, missing, selectedStorekeeper, selectedCourier,
                assemblyStart, assemblyEnd, pickupTime, Math.addExact(pickupTime, deliveryDuration),
                Math.addExact(pickupTime, roundTripDuration));
    }

    private long firstStartDuringOpening(Worker worker, long earliest, long busyTime, long timeAtWarehouse) {
        boolean alwaysOpen = openDuration == SECONDS_PER_DAY;
        if (!alwaysOpen && timeAtWarehouse > openDuration) {
            return -1;
        }
        long start = worker.firstFreeTime(earliest, busyTime);
        while (start >= 0) {
            long untilShiftEnd = worker.getShiftEnd() - start;
            if (timeAtWarehouse > untilShiftEnd) {
                return -1;
            }
            long elapsed = secondsSinceOpening(start);
            long untilClosing = openDuration - elapsed;
            if (untilClosing > 0 && (alwaysOpen || timeAtWarehouse <= untilClosing)) {
                return start;
            }
            long untilNextOpening = SECONDS_PER_DAY - elapsed;
            if (untilNextOpening >= untilShiftEnd) {
                return -1;
            }
            start = worker.firstFreeTime(start + untilNextOpening, busyTime);
        }
        return -1;
    }

    void accept(Order order, DeliveryPlan plan) {
        order.schedule(plan);
        for (Map.Entry<Integer, Integer> item : plan.acceptedItems.entrySet()) {
            stock.put(item.getKey(), getStock(item.getKey()) - item.getValue());
        }
        plan.storekeeper.bookWork(plan.assemblyStart, plan.assemblyEnd);
        plan.courier.bookWork(plan.pickupTime, plan.returnTime);
    }
}
