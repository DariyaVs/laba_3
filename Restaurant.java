import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Restaurant {

    private static final int QUEUE_CAPACITY = 5;

    private final BlockingQueue<Order> kitchenQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);

    private final KitchenMonitor monitor = new KitchenMonitor();
    private final Kitchen kitchen = new Kitchen();
    private final StatisticsCollector stats;

    private final AtomicBoolean open = new AtomicBoolean(true);
    private final AtomicBoolean kitchenRunning = new AtomicBoolean(true);

    private final ExecutorService chefsPool;
    private final ExecutorService waitersPool;

    private final long openedAtNanos = System.nanoTime();

    public Restaurant(int waitersCount, int chefsCount) {
        this.stats = new StatisticsCollector(chefsCount);

        chefsPool = Executors.newFixedThreadPool(chefsCount);
        waitersPool = Executors.newFixedThreadPool(waitersCount);

        for (int i = 1; i <= chefsCount; i++) {
            chefsPool.submit(new Chef(i, kitchenQueue, monitor, kitchen, stats, kitchenRunning));
        }

        for (int i = 1; i <= waitersCount; i++) {
            waitersPool.submit(new Waiter(i, kitchenQueue, open));
        }
    }

    public void shutdown() throws InterruptedException {
        open.set(false);
        waitersPool.shutdown();
        waitersPool.awaitTermination(1, TimeUnit.DAYS);

        kitchenRunning.set(false);
        chefsPool.shutdown();
        chefsPool.awaitTermination(1, TimeUnit.DAYS);

        stats.printReport(System.nanoTime() - openedAtNanos, kitchen);
    }
}
