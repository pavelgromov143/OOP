
import java.util.*;

public class Warehouse {
    private final String name;
    private final double x;
    private final double y;

    private final int openingHour;
    private final int closingHour;

    private final Map<Product, Integer> stock;

    private final List<Picker> pickers;
    private final List<Courier> couriers;

    public Warehouse(
        String name,
        double x,
        double y,
        int openingHour,
        int closingHour
    ) {
        if (openingHour < 0 || closingHour > 24 ||
            openingHour >= closingHour) {
            throw new IllegalArgumentException(
                "Неверное время работы склада"
            );
        }

        this.name = name;
        this.x = x;
        this.y = y;
        this.openingHour = openingHour;
        this.closingHour = closingHour;

        stock = new HashMap<>();
        pickers = new ArrayList<>();
        couriers = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public void receiveStock(
        Supplier supplier,
        Product product,
        int amount
    ) {
        int delivered = supplier.supply(product, amount);

        stock.merge(product, delivered, Integer::sum);
    }

    public void hirePicker(Picker picker) {
        pickers.add(picker);
    }

    public void hireCourier(Courier courier) {
        couriers.add(courier);
    }

    public boolean isOpen(double time) {
        double hour = (time % 1440) / 60;

        return hour >= openingHour && hour < closingHour;
    }

    public double nextOpening(double time) {
        double dayStart = Math.floor(time / 1440) * 1440;

        double opening = dayStart + openingHour * 60;
        double closing = dayStart + closingHour * 60;

        if (time < opening) {
            return opening;
        }

        if (time < closing) {
            return time;
        }

        return opening + 1440;
    }

    public Map<Product, Integer> availableProducts(Order order) {
        Map<Product, Integer> result = new HashMap<>();

        for (Map.Entry<Product, Integer> entry :
            order.getProducts().entrySet()) {

            Product product = entry.getKey();
            int requested = entry.getValue();

            int available = stock.getOrDefault(product, 0);

            if (available > 0) {
                result.put(
                    product,
                    Math.min(requested, available)
                );
            }
        }

        return result;
    }

    public Picker getAvailablePicker() {
        return pickers.stream()
            .min(Comparator.comparingDouble(
                Worker::getBusyUntil
            ))
            .orElse(null);
    }

    public Courier getAvailableCourier() {
        return couriers.stream()
            .min(Comparator.comparingDouble(
                Worker::getBusyUntil
            ))
            .orElse(null);
    }

    public void removeProducts(
        Map<Product, Integer> products
    ) {
        for (Map.Entry<Product, Integer> entry :
            products.entrySet()) {

            Product product = entry.getKey();
            int amount = entry.getValue();

            int current = stock.getOrDefault(product, 0);

            if (current < amount) {
                throw new IllegalStateException(
                    "Недостаточно товара на складе"
                );
            }

            stock.put(product, current - amount);
        }
    }

    public double estimateTime(
        Order order,
        double currentTime
    ) {
        Picker picker = getAvailablePicker();
        Courier courier = getAvailableCourier();

        if (picker == null || courier == null) {
            return Double.POSITIVE_INFINITY;
        }

        Map<Product, Integer> available =
            availableProducts(order);

        if (available.isEmpty()) {
            return Double.POSITIVE_INFINITY;
        }

        Order temporaryOrder =
            new Order(order.getUser(), available);

        double pickingTime = picker.work(temporaryOrder);
        double deliveryTime = courier.work(temporaryOrder);

        double start = nextOpening(
            Math.max(
                currentTime,
                Math.max(
                    picker.getBusyUntil(),
                    courier.getBusyUntil()
                )
            )
        );

        return start - currentTime
            + pickingTime
            + deliveryTime;
    }
}
