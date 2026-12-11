
public class Courier extends Worker {
    private final double x;
    private final double y;
    private final double absenceProbability;

    public Courier(String name, double x, double y) {
        this(name, x, y, 0);
    }

    public Courier(
        String name,
        double x,
        double y,
        double absenceProbability
    ) {
        super(name);

        if (absenceProbability < 0 || absenceProbability > 1) {
            throw new IllegalArgumentException(
                "Вероятность должна быть от 0 до 1"
            );
        }

        this.x = x;
        this.y = y;
        this.absenceProbability = absenceProbability;
    }

    public double distanceTo(User user) {
        return Math.sqrt(
            Math.pow(user.getX() - x, 2) +
            Math.pow(user.getY() - y, 2)
        );
    }

    @Override
    public double work(Order order) {
        double distance = distanceTo(order.getUser());

        // 30 секунд на единицу расстояния
        // 1 минута на выход со склада
        // 1 минута на выдачу заказа

        return distance * 0.5 + 2;
    }

    public double returnTime(Order order) {
        return distanceTo(order.getUser()) * 0.5;
    }

    public boolean appears() {
        return Math.random() >= absenceProbability;
    }

    // Метод для тестирования неявки
    public boolean appears(double randomValue) {
        return randomValue >= absenceProbability;
    }
}
