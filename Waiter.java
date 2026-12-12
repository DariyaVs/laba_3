import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class Waiter implements Runnable {

    private final int id;
    private final BlockingQueue<Order> kitchenQueue;
    private final Random random = new Random();

    public Waiter(int id, BlockingQueue<Order> kitchenQueue) {
        this.id = id;
        this.kitchenQueue = kitchenQueue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(700 + random.nextInt(600));

                Order order = new Order(Dish.random());

                System.out.printf(
                        "Waiter-%d took order #%d (%s) | Queue size: %d%n",
                        id, order.getId(), order.getDish(), kitchenQueue.size()
                );

                kitchenQueue.put(order);

                order.readyFuture().join();

                System.out.printf(
                        "Waiter-%d served order #%d%n",
                        id, order.getId()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
