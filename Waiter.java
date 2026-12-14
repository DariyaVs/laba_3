import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class Waiter implements Runnable {

    private final int id;
    private final BlockingQueue<Order> kitchenQueue;
    private final AtomicBoolean open;
    private final Random random = new Random();

    public Waiter(int id, BlockingQueue<Order> kitchenQueue, AtomicBoolean open) {
        this.id = id;
        this.kitchenQueue = kitchenQueue;
        this.open = open;
    }

    @Override
    public void run() {
        try {
            while (open.get()) {
                Thread.sleep(700 + random.nextInt(1300));

                if (!open.get()) {
                    break;
                }

                Order order = Order.random();

                System.out.printf("Waiter-%d took order #%d %s | Queue size: %d%n",
                        id, order.getId(), order, kitchenQueue.size());

                order.readyFuture().thenRun(() ->
                        System.out.printf("Waiter-%d served order #%d%n", id, order.getId()));

                if (!kitchenQueue.offer(order)) {
                    System.out.printf("Waiter-%d: queue is full, waiting to hand over order #%d%n",
                            id, order.getId());
                    kitchenQueue.put(order);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.printf("Waiter-%d finished the shift%n", id);
    }
}
