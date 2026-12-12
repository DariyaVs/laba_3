import java.util.concurrent.*;

public class Restaurant {

    private final BlockingQueue<Order> kitchenQueue =
            new ArrayBlockingQueue<>(10);

    private final KitchenMonitor monitor = new KitchenMonitor();

    private final ExecutorService chefsPool;
    private final ExecutorService waitersPool;

    public Restaurant(int waitersCount, int chefsCount) {

        chefsPool = Executors.newFixedThreadPool(chefsCount);
        waitersPool = Executors.newFixedThreadPool(waitersCount);

        for (int i = 1; i <= chefsCount; i++) {
            chefsPool.submit(new Chef(i, kitchenQueue, monitor));
        }

        for (int i = 1; i <= waitersCount; i++) {
            waitersPool.submit(new Waiter(i, kitchenQueue));
        }
    }

    public void shutdown() {
        chefsPool.shutdownNow();
        waitersPool.shutdownNow();
    }
}
