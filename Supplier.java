
import java.util.HashMap;
import java.util.Map;

public class Supplier {
    private final String name;
    private final Map<Product, Integer> stock;

    public Supplier(String name) {
        this.name = name;
        this.stock = new HashMap<>();
    }

    public void addProduct(Product product, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException(
                "Количество не может быть отрицательным"
            );
        }

        stock.merge(product, amount, Integer::sum);
    }

    public int supply(Product product, int requestedAmount) {
        if (requestedAmount < 0) {
            throw new IllegalArgumentException(
                "Количество не может быть отрицательным"
            );
        }

        int available = stock.getOrDefault(product, 0);
        int delivered = Math.min(available, requestedAmount);

        stock.put(product, available - delivered);

        System.out.println(
            name + " привез " + delivered +
            " шт. товара " + product.getName()
        );

        return delivered;
    }
}
