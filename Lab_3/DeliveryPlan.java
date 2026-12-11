import java.util.Collections;
import java.util.Map;

public final class DeliveryPlan {
    public final Warehouse warehouse;
    public final Map<Integer, Integer> acceptedItems;
    public final Map<Integer, Integer> missingItems;
    public final Storekeeper storekeeper;
    public final Courier courier;
    public final long assemblyStart;
    public final long assemblyEnd;
    public final long pickupTime;
    public final long deliveryTime;
    public final long returnTime;

    DeliveryPlan(Warehouse warehouse, Map<Integer, Integer> acceptedItems, Map<Integer, Integer> missingItems,
                 Storekeeper storekeeper, Courier courier, long assemblyStart, long assemblyEnd,
                 long pickupTime, long deliveryTime, long returnTime) {
        this.warehouse = warehouse;
        this.acceptedItems = Collections.unmodifiableMap(acceptedItems);
        this.missingItems = Collections.unmodifiableMap(missingItems);
        this.storekeeper = storekeeper;
        this.courier = courier;
        this.assemblyStart = assemblyStart;
        this.assemblyEnd = assemblyEnd;
        this.pickupTime = pickupTime;
        this.deliveryTime = deliveryTime;
        this.returnTime = returnTime;
    }
}