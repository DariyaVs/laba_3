import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Chef implements Runnable {

    private final int id;
    private final BlockingQueue<Order> kitchenQueue;
    private final KitchenMonitor monitor;
    private final Kitchen kitchen;
    private final StatisticsCollector stats;
    private final AtomicBoolean kitchenRunning;

    public Chef(int id,
                BlockingQueue<Order> kitchenQueue,
                KitchenMonitor monitor,
                Kitchen kitchen,
                StatisticsCollector stats,
                AtomicBoolean kitchenRunning) {
        this.id = id;
        this.kitchenQueue = kitchenQueue;
        this.monitor = monitor;
        this.kitchen = kitchen;
        this.stats = stats;
        this.kitchenRunning = kitchenRunning;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Order order = kitchenQueue.poll(200, TimeUnit.MILLISECONDS);

                if (order == null) {
                    if (!kitchenRunning.get() && kitchenQueue.isEmpty()) {
                        break;
                    }
                    continue;
                }

                cook(order);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.printf("Chef-%d finished the shift%n", id);
    }

    private void cook(Order order) throws InterruptedException {
        long startNanos = System.nanoTime();
        long waitNanos = startNanos - order.getCreatedAtNanos();

        monitor.startCooking();
        System.out.printf("Chef-%d started order #%d %s | waited %.1fs | Active orders: %d%n",
                id, order.getId(), order, waitNanos / 1e9, monitor.getActiveOrders());

        try {
            for (Dish dish : order.getDishes()) {
                EquipmentType equipment = dish.getEquipment();

                kitchen.acquire(equipment);
                try {
                    long dishStart = System.nanoTime();
                    System.out.printf("Chef-%d cooking %s for #%d on %s%n",
                            id, dish, order.getId(), equipment.getTitle());

                    Thread.sleep(dish.getCookTime() * 1000L);

                    stats.recordDish(id, equipment, System.nanoTime() - dishStart);
                } finally {
                    kitchen.release(equipment);
                }
            }
        } finally {
            monitor.finishCooking();
        }

        long totalNanos = System.nanoTime() - order.getCreatedAtNanos();
        stats.recordOrder(id, waitNanos, totalNanos);
        order.complete();

        System.out.printf("Chef-%d finished #%d | Active orders: %d%n",
                id, order.getId(), monitor.getActiveOrders());
    }
}
