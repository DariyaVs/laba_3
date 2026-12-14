import java.util.concurrent.ThreadLocalRandom;

public enum Dish {
    SOUP(2, EquipmentType.STOVE),
    PASTA(3, EquipmentType.STOVE),
    PIZZA(4, EquipmentType.OVEN),
    STEAK(5, EquipmentType.GRILL);

    private final int cookTime;
    private final EquipmentType equipment;

    Dish(int cookTime, EquipmentType equipment) {
        this.cookTime = cookTime;
        this.equipment = equipment;
    }

    public int getCookTime() {
        return cookTime;
    }

    public EquipmentType getEquipment() {
        return equipment;
    }

    public static Dish random() {
        Dish[] values = values();
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }
}
