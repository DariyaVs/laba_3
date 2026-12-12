import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class Order {

    private static final AtomicInteger ID_GEN = new AtomicInteger();

    private final int id;
    private final Dish dish;
    private final CompletableFuture<Order> readyFuture = new CompletableFuture<>();

    public Order(Dish dish) {
        this.id = ID_GEN.incrementAndGet();
        this.dish = dish;
    }

    public int getId() {
        return id;
    }

    public Dish getDish() {
        return dish;
    }

    public CompletableFuture<Order> readyFuture() {
        return readyFuture;
    }

    public void complete() {
        readyFuture.complete(this);
    }
}
