import java.util.concurrent.atomic.AtomicInteger;

public class KitchenMonitor {

    private final AtomicInteger activeOrders = new AtomicInteger();

    public void startCooking() {
        activeOrders.incrementAndGet();
    }

    public void finishCooking() {
        activeOrders.decrementAndGet();
    }

    public int getActiveOrders() {
        return activeOrders.get();
    }
}
