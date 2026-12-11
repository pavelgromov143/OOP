
public class Picker extends Worker {

    public Picker(String name) {
        super(name);
    }

    @Override
    public double work(Order order) {
        // 45 секунд на одну единицу товара
        return order.getTotalItems() * 0.75;
    }
}
