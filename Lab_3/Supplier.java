import java.util.HashMap;
import java.util.Map;

public final class Supplier {
    private final Map<Integer, Integer> stock = new HashMap<>();

    public void addStock(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
        stock.merge(product.getId(), quantity, Math::addExact);
    }

    public int getStock(int productId) {
        return stock.getOrDefault(productId, 0);
    }

    int supply(int productId, int quantity) {
        int available = getStock(productId);
        int supplied = Math.min(quantity, available);
        if (supplied > 0) {
            stock.put(productId, available - supplied);
        }
        return supplied;
    }
}
