package order_processing;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

class Order {
    int id;
    int amount;

    public Order(int id, int amount) {
        this.id = id;
        this.amount = amount;
    }
}

public class OrderProcessorSmart {
    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        Random random = new Random();

        AtomicInteger processedOrders = new AtomicInteger(0);
        AtomicInteger failedOrders = new AtomicInteger(0);
        AtomicInteger totalRevenue = new AtomicInteger(0);

        for (int i = 1; i <= 50; i++) {
            int amount = random.nextInt(401) + 100;
            Order order = new Order(i, amount);

            executor.submit(() -> {
                boolean success = false;

                for (int attempt = 1; attempt <= 2; attempt++) {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    if (Math.random() >= 0.2) {
                        success = true;
                        break;
                    }
                }

                if (success) {
                    processedOrders.incrementAndGet();
                    totalRevenue.addAndGet(order.amount);
                } else {
                    failedOrders.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();

        System.out.println("--- Звіт обробки ---");
        System.out.println("Всього замовлень: 50");
        System.out.println("Успішно: " + processedOrders.get());
        System.out.println("Відхилено: " + failedOrders.get());
        System.out.println("Загальний прибуток: " + totalRevenue.get() + " грн");
        System.out.println("Час виконання: " + (endTime - startTime) + " мс");
    }
}