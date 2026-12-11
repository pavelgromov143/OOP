
public class User {
    private final String name;
    private final double x;
    private final double y;
    private final String address;

    public User(String name, double x, double y, String address) {
        if (x < 1 || x > 100 || y < 1 || y > 100) {
            throw new IllegalArgumentException(
                "Координаты должны быть от 1 до 100"
            );
        }

        this.name = name;
        this.x = x;
        this.y = y;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getAddress() {
        return address;
    }
}
