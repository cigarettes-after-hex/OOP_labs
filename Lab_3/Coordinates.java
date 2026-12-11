public final class Coordinates {
    private final int x;
    private final int y;

    public Coordinates(int x, int y) {
        if (x < 1 || x > 100 || y < 1 || y > 100) {
            throw new IllegalArgumentException("Координаты должны быть от 1 до 100");
        }
        this.x = x;
        this.y = y;
    }

    public double distanceTo(Coordinates other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}