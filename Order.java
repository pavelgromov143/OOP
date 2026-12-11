
import java.util.HashMap;
import java.util.Map;

public class Order {
    private final User user;
    private final Map<Product, Integer> products;

    private Warehouse warehouse;
    private String status;
    private double expectedTime;

    public Order(User user, Map<Product, Integer> products) {
        if (user == null || products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Некорректный заказ");
        }

        for (int amount : products.values()) {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                    "Количество товара должно быть положительным"
                );
            }
        }

        this.user = user;
        this.products = new HashMap<>(products);
        this.status = "Создан";
    }

    public User getUser() {
        return user;
    }

    public Map<Product, Integer> getProducts() {
        return new HashMap<>(products);
    }

    public void setProducts(Map<Product, Integer> newProducts) {
        products.clear();
        products.putAll(newProducts);
    }

    public int getTotalItems() {
        return products.values()
            .stream()
            .mapToInt(Integer::intValue)
            .sum();
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setExpectedTime(double time) {
        expectedTime = time;
    }

    public double getExpectedTime() {
        return expectedTime;
    }
}
