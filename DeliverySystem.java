
import java.util.*;

public class DeliverySystem {
    private final List<Warehouse> warehouses;
    private final List<User> users;

    private double currentTime;

    public DeliverySystem() {
        warehouses = new ArrayList<>();
        users = new ArrayList<>();

        // Начало рабочего дня — 09:00
        currentTime = 9 * 60;
    }

    public void addWarehouse(Warehouse warehouse) {
        warehouses.add(warehouse);
    }

    public void registerUser(User user) {
        users.add(user);
    }

    public Warehouse chooseWarehouse(Order order) {
        Warehouse bestWarehouse = null;
        double bestTime = Double.POSITIVE_INFINITY;

        for (Warehouse warehouse : warehouses) {
            if (!warehouse.isOpen(currentTime)) {
                continue;
            }

            double time = warehouse.estimateTime(
                order,
                currentTime
            );

            if (time < bestTime) {
                bestTime = time;
                bestWarehouse = warehouse;
            }
        }

        return bestWarehouse;
    }

    public boolean processOrder(
        Order order,
        boolean acceptPartial,
        Double courierRandomValue
    ) {
        Warehouse warehouse = chooseWarehouse(order);

        if (warehouse == null) {
            System.out.println("Нет доступного склада.");
            order.setStatus("Отклонен");
            return false;
        }

        order.setWarehouse(warehouse);

        Map<Product, Integer> available =
            warehouse.availableProducts(order);

        boolean hasMissingProducts =
            !available.equals(order.getProducts());

        if (hasMissingProducts) {
            System.out.println(
                "Не все товары есть на складе."
            );

            if (!acceptPartial) {
                System.out.println(
                    "Клиент отказался от заказа."
                );

                order.setStatus("Отменен");
                return false;
            }

            System.out.println(
                "Клиент согласился на частичный заказ."
            );
        }

        if (available.isEmpty()) {
            order.setStatus("Отклонен");
            return false;
        }

        order.setProducts(available);

        Picker picker = warehouse.getAvailablePicker();
        Courier courier = warehouse.getAvailableCourier();

        double start = warehouse.nextOpening(
            Math.max(
                currentTime,
                Math.max(
                    picker.getBusyUntil(),
                    courier.getBusyUntil()
                )
            )
        );

        double pickingTime = picker.work(order);
        double deliveryTime = courier.work(order);
        double returnTime = courier.returnTime(order);

        if (!picker.canWork(start, pickingTime)) {
            System.out.println(
                "Сборщик не успевает выполнить заказ."
            );

            order.setStatus("Отклонен");
            return false;
        }

        double courierStart = start + pickingTime;

        if (!courier.canWork(
            courierStart,
            deliveryTime + returnTime
        )) {
            System.out.println(
                "Курьер не успевает выполнить заказ."
            );

            order.setStatus("Отклонен");
            return false;
        }

        // Проверка неявки курьера
        boolean appears = courierRandomValue == null
            ? courier.appears()
            : courier.appears(courierRandomValue);

        if (!appears) {
            courier.addFine(500);

            System.out.println(
                "Курьер не явился на склад!"
            );

            System.out.println(
                "Назначен штраф 500 рублей."
            );

            order.setStatus("Не доставлен");
            return false;
        }

        // Списание товаров
        warehouse.removeProducts(available);

        // Резервирование времени работников
        picker.setBusyUntil(start + pickingTime);

        courier.setBusyUntil(
            courierStart + deliveryTime + returnTime
        );

        // Расчет ожидаемого времени доставки
        double expectedTime =
            start - currentTime
            + pickingTime
            + deliveryTime;

        order.setExpectedTime(expectedTime);
        order.setStatus("Доставлен");

        currentTime = courierStart + deliveryTime;

        System.out.println("\nЗаказ успешно доставлен!");

        System.out.println(
            "Склад: " + warehouse.getName()
        );

        System.out.println(
            "Пользователь: " + order.getUser().getName()
        );

        System.out.println(
            "Сборщик: " + picker.getName()
        );

        System.out.println(
            "Курьер: " + courier.getName()
        );

        System.out.printf(
            "Время сборки: %.2f мин.%n",
            pickingTime
        );

        System.out.printf(
            "Время доставки: %.2f мин.%n",
            deliveryTime
        );

        System.out.printf(
            "Возвращение курьера: %.2f мин.%n",
            returnTime
        );

        System.out.printf(
            "Ожидаемое время: %.2f мин.%n",
            expectedTime
        );

        return true;
    }
}
