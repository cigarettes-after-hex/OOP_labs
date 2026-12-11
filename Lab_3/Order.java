import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Order {
    public enum Status {
        NEW, CANCELLED, WAITING_FOR_ASSEMBLY, ASSEMBLING, READY_FOR_PICKUP, IN_TRANSIT, DELIVERED
    }

    private final User user;
    private final Map<Integer, Integer> requestedItems;
    private DeliveryPlan deliveryPlan;
    private boolean cancelled;

    Order(User user, Map<Integer, Integer> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Добавьте хотя бы один товар");
        }
        Map<Integer, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> item : items.entrySet()) {
            if (item.getKey() == null || item.getValue() == null || item.getValue() <= 0) {
                throw new IllegalArgumentException("Укажите ID товара и положительное количество");
            }
            copy.put(item.getKey(), item.getValue());
        }
        this.user = user;
        this.requestedItems = Collections.unmodifiableMap(copy);
    }

    public User getUser() {
        return user;
    }

    public Map<Integer, Integer> getRequestedItems() {
        return requestedItems;
    }

    public DeliveryPlan getDeliveryPlan() {
        return deliveryPlan;
    }

    void checkNew() {
        if (deliveryPlan != null || cancelled) {
            throw new IllegalStateException("Решение по заказу уже принято");
        }
    }

    void schedule(DeliveryPlan plan) {
        checkNew();
        deliveryPlan = plan;
    }

    void cancel() {
        checkNew();
        cancelled = true;
    }

    public Status getStatusAt(long time) {
        if (cancelled) {
            return Status.CANCELLED;
        }
        if (deliveryPlan == null) {
            return Status.NEW;
        }
        if (time < deliveryPlan.assemblyStart) {
            return Status.WAITING_FOR_ASSEMBLY;
        }
        if (time < deliveryPlan.assemblyEnd) {
            return Status.ASSEMBLING;
        }
        if (time < deliveryPlan.pickupTime) {
            return Status.READY_FOR_PICKUP;
        }
        if (time < deliveryPlan.deliveryTime) {
            return Status.IN_TRANSIT;
        }
        return Status.DELIVERED;
    }
}