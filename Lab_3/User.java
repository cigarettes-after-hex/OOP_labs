import java.util.Map;

public final class User {
    private final String name;
    private final String address;
    private final Coordinates coordinates;

    private User(String name, String address, Coordinates coordinates) {
        if (name == null || name.isBlank() || address == null || address.isBlank()) {
            throw new IllegalArgumentException("Укажите имя и адрес пользователя");
        }
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
    }

    public static User register(String name, String address, int x, int y) {
        return new User(name, address, new Coordinates(x, y));
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public Order createOrder(Map<Integer, Integer> items) {
        return new Order(this, items);
    }
}
