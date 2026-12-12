import java.util.Random;

public enum Dish {
    SOUP(5),
    PASTA(8),
    PIZZA(12),
    STEAK(15);

    private final int cookTime;

    Dish(int cookTime) {
        this.cookTime = cookTime;
    }

    public int getCookTime() {
        return cookTime;
    }

    public static Dish random() {
        Dish[] values = values();
        return values[new Random().nextInt(values.length)];
    }
}
