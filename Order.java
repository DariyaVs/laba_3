import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Order {

    private static final AtomicInteger ID_GEN = new AtomicInteger();
    private static final int MAX_DISHES = 3;

    private final int id;
    private final List<Dish> dishes;
    private final long createdAtNanos = System.nanoTime();
    private final CompletableFuture<Order> readyFuture = new CompletableFuture<>();

    public Order(List<Dish> dishes) {
        this.id = ID_GEN.incrementAndGet();
        this.dishes = Collections.unmodifiableList(new ArrayList<>(dishes));
    }

    public static Order random() {
        int count = 1 + ThreadLocalRandom.current().nextInt(MAX_DISHES);
        List<Dish> dishes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            dishes.add(Dish.random());
        }
        return new Order(dishes);
    }

    public int getId() {
        return id;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    public int getTotalCookTime() {
        return dishes.stream().mapToInt(Dish::getCookTime).sum();
    }

    public long getCreatedAtNanos() {
        return createdAtNanos;
    }

    public CompletableFuture<Order> readyFuture() {
        return readyFuture;
    }

    public void complete() {
        readyFuture.complete(this);
    }

    @Override
    public String toString() {
        return dishes.toString();
    }
}
