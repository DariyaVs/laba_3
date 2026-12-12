import java.util.concurrent.BlockingQueue;

public class Chef implements Runnable {

    private final int id;
    private final BlockingQueue<Order> kitchenQueue;
    private final KitchenMonitor monitor;

    public Chef(int id, BlockingQueue<Order> kitchenQueue, KitchenMonitor monitor) {
        this.id = id;
        this.kitchenQueue = kitchenQueue;
        this.monitor = monitor;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Order order = kitchenQueue.take();
                monitor.startCooking();

                System.out.printf(
                        "Chef-%d started cooking #%d (%s) | Active orders: %d%n",
                        id, order.getId(), order.getDish(), monitor.getActiveOrders()
                );

                Thread.sleep(order.getDish().getCookTime() * 1000L);

                monitor.finishCooking();
                order.complete();

                System.out.printf(
                        "Chef-%d finished #%d | Active orders: %d%n",
                        id, order.getId(), monitor.getActiveOrders()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
