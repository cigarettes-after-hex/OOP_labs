import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class DeliveryService {
    public enum Result {
        ACCEPTED("Заказ принят"),
        UNAVAILABLE("Нет открытого склада с нужным товаром и доступными работниками"),
        DECLINED("Клиент отказался от частичного заказа");

        private final String message;

        Result(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private final List<Warehouse> warehouses;

    public DeliveryService(List<Warehouse> warehouses) {
        this.warehouses = List.copyOf(warehouses);
    }

    public Result placeOrder(Order order, long time, boolean acceptPartialOrder) {
        return placeOrder(order, time, missingItems -> acceptPartialOrder);
    }

    public Result placeOrder(Order order, long time, Predicate<Map<Integer, Integer>> confirmPartialOrder) {
        if (time < 0) {
            throw new IllegalArgumentException("Время должно быть неотрицательным");
        }
        order.checkNew();
        DeliveryPlan best = null;
        for (Warehouse warehouse : warehouses) {
            DeliveryPlan candidate = warehouse.plan(order, time);
            if (candidate != null && isBetterPlan(candidate, best)) {
                best = candidate;
            }
        }
        if (best == null) {
            order.cancel();
            return Result.UNAVAILABLE;
        }
        if (!best.missingItems.isEmpty()) {
            if (!confirmPartialOrder.test(best.missingItems)) {
                order.cancel();
                return Result.DECLINED;
            }
            DeliveryPlan confirmed = best.warehouse.plan(order, time);
            if (confirmed == null || !confirmed.missingItems.equals(best.missingItems)) {
                order.cancel();
                return Result.UNAVAILABLE;
            }
            best = confirmed;
        }
        best.warehouse.accept(order, best);
        return Result.ACCEPTED;
    }

    private static boolean isBetterPlan(DeliveryPlan candidate, DeliveryPlan best) {
        if (best == null) {
            return true;
        }
        boolean candidateIsComplete = candidate.missingItems.isEmpty();
        boolean bestIsComplete = best.missingItems.isEmpty();
        if (candidateIsComplete != bestIsComplete) {
            return candidateIsComplete;
        }
        return candidate.pickupTime < best.pickupTime;
    }
}
