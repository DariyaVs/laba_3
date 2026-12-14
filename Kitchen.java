import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class Kitchen {

    private final Map<EquipmentType, Semaphore> equipment = new EnumMap<>(EquipmentType.class);
    private final Map<EquipmentType, Integer> capacity = new EnumMap<>(EquipmentType.class);

    public Kitchen() {
        for (EquipmentType type : EquipmentType.values()) {
            capacity.put(type, type.getDefaultCount());
            equipment.put(type, new Semaphore(type.getDefaultCount(), true));
        }
    }

    public void acquire(EquipmentType type) throws InterruptedException {
        equipment.get(type).acquire();
    }

    public void release(EquipmentType type) {
        equipment.get(type).release();
    }

    public int getCapacity(EquipmentType type) {
        return capacity.get(type);
    }

    public int getAvailable(EquipmentType type) {
        return equipment.get(type).availablePermits();
    }
}
