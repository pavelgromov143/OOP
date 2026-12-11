
import java.util.*;

public class Main {

    public static void main(String[] args) {

        // ==================================
        // 1. СОЗДАНИЕ ТОВАРОВ
        // ==================================

        Product apple = new Product(1, "Яблоко");
        Product milk = new Product(2, "Молоко");
        Product bread = new Product(3, "Хлеб");
        Product specialProduct = new Product(4, "Специальный товар");

        // ==================================
        // 2. СОЗДАНИЕ ПОСТАВЩИКА
        // ==================================

        Supplier supplier = new Supplier("Поставщик №1");

        supplier.addProduct(apple, 100);
        supplier.addProduct(milk, 100);
        supplier.addProduct(bread, 100);
        supplier.addProduct(specialProduct, 5);

        // ==================================
        // 3. РЕГИСТРАЦИЯ ПОЛЬЗОВАТЕЛЕЙ
        // ==================================

        User user1 = new User(
            "Иван", 20, 20, "Улица Ленина, 10"
        );

        User user2 = new User(
            "Мария", 30, 40, "Улица Мира, 5"
        );

        // ==================================
        // 4. СОЗДАНИЕ СИСТЕМЫ
        // ==================================

        DeliverySystem system = new DeliverySystem();

        system.registerUser(user1);
        system.registerUser(user2);

        // ==================================
        // 5. СОЗДАНИЕ СКЛАДОВ
        // ==================================

        Warehouse warehouse1 = new Warehouse(
            "Склад №1", 10, 10, 8, 22
        );

        Warehouse warehouse2 = new Warehouse(
            "Склад №2", 50, 50, 9, 18
        );

        system.addWarehouse(warehouse1);
        system.addWarehouse(warehouse2);

        // ==================================
        // 6. ПОСТАВКА ТОВАРОВ
        // ==================================

        for (Product product :
            Arrays.asList(apple, milk, bread)) {

            warehouse1.receiveStock(
                supplier, product, 20
            );

            warehouse2.receiveStock(
                supplier, product, 10
            );
        }

        // ==================================
        // 7. СОЗДАНИЕ РАБОТНИКОВ
        // ==================================

        Picker picker1 = new Picker("Петя");
        Courier courier1 = new Courier(
            "Вася", 10, 10
        );

        Picker picker2 = new Picker("Саша");
        Courier courier2 = new Courier(
            "Коля", 50, 50
        );

        warehouse1.hirePicker(picker1);
        warehouse1.hireCourier(courier1);

        warehouse2.hirePicker(picker2);
        warehouse2.hireCourier(courier2);

        // ==================================
        // 8. НАЧАЛО РАБОЧИХ СМЕН
        // ==================================

        for (Worker worker : Arrays.asList(
            picker1, courier1, picker2, courier2
        )) {
            worker.startShift(8, 9 * 60);
        }

        // ==================================
        // ТЕСТ 1. УСПЕШНАЯ ДОСТАВКА
        // ==================================

        System.out.println("\n===== ТЕСТ 1 =====");

        Map<Product, Integer> products1 = new HashMap<>();

        products1.put(apple, 3);
        products1.put(milk, 2);
        products1.put(bread, 1);

        Order order1 = new Order(user1, products1);

        boolean result1 = system.processOrder(
            order1, true, 1.0
        );

        assert result1;
        assert order1.getStatus().equals("Доставлен");
        assert order1.getExpectedTime() > 0;

        System.out.println("Тест 1 пройден!");

        // ==================================
        // ТЕСТ 2. ОТКАЗ ОТ НЕПОЛНОГО ЗАКАЗА
        // ==================================

        System.out.println("\n===== ТЕСТ 2 =====");

        Map<Product, Integer> products2 = new HashMap<>();

        products2.put(apple, 100);
        products2.put(milk, 100);

        Order order2 = new Order(user2, products2);

        boolean result2 = system.processOrder(
            order2, false, 1.0
        );

        assert !result2;
        assert order2.getStatus().equals("Отменен");

        System.out.println("Тест 2 пройден!");

        // ==================================
        // ТЕСТ 3. НЕЯВКА КУРЬЕРА
        // ==================================

        System.out.println("\n===== ТЕСТ 3 =====");

        Warehouse warehouse3 = new Warehouse(
            "Склад №3", 15, 15, 8, 22
        );

        system.addWarehouse(warehouse3);

        // Специальный товар есть только на третьем складе
        warehouse3.receiveStock(
            supplier, specialProduct, 5
        );

        Picker picker3 = new Picker("Дима");

        Courier courier3 = new Courier(
            "Антон", 15, 15, 1.0
        );

        warehouse3.hirePicker(picker3);
        warehouse3.hireCourier(courier3);

        picker3.startShift(8, 9 * 60);
        courier3.startShift(8, 9 * 60);

        Order order3 = new Order(
            user1,
            Collections.singletonMap(specialProduct, 1)
        );

        // При вероятности неявки 100%
        // значение 0 гарантирует неявку

        boolean result3 = system.processOrder(
            order3, true, 0.0
        );

        assert !result3;
        assert order3.getStatus().equals("Не доставлен");

        System.out.println("Тест 3 пройден!");

        // ==================================
        // ТЕСТ 4. РАСЧЕТ ЗАРПЛАТЫ
        // ==================================

        System.out.println("\n===== ТЕСТ 4 =====");

        Picker testPicker = new Picker(
            "Тестовый работник"
        );

        testPicker.startShift(8, 0);

        int salary = testPicker.finishShift(480);

        assert salary == 2400;

        System.out.println("Тест 4 пройден!");

        // ==================================
        // ТЕСТ 5. ПРОВЕРКА ОСТАТКОВ
        // ==================================

        System.out.println("\n===== ТЕСТ 5 =====");

        assert warehouse1.getStock(apple) == 17;
        assert warehouse1.getStock(milk) == 18;
        assert warehouse1.getStock(bread) == 19;

        System.out.println("Тест 5 пройден!");

        // ==================================
        // ЗАВЕРШЕНИЕ
        // ==================================

        System.out.println(
            "\n===== ВСЕ ТЕСТЫ ПРОЙДЕНЫ ====="
        );
    }
}
