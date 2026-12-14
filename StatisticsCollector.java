import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class StatisticsCollector {

    private final int chefsCount;

    private final Map<Integer, LongAdder> chefBusyNanos = new ConcurrentHashMap<>();
    private final Map<Integer, LongAdder> chefOrders = new ConcurrentHashMap<>();
    private final Map<EquipmentType, LongAdder> equipmentUses = new EnumMap<>(EquipmentType.class);
    private final Map<EquipmentType, LongAdder> equipmentBusyNanos = new EnumMap<>(EquipmentType.class);

    private final LongAdder totalOrders = new LongAdder();
    private final LongAdder totalWaitNanos = new LongAdder();
    private final LongAdder totalTimeNanos = new LongAdder();
    private final AtomicLong maxWaitNanos = new AtomicLong();

    public StatisticsCollector(int chefsCount) {
        this.chefsCount = chefsCount;
        for (int i = 1; i <= chefsCount; i++) {
            chefBusyNanos.put(i, new LongAdder());
            chefOrders.put(i, new LongAdder());
        }

        for (EquipmentType type : EquipmentType.values()) {
            equipmentUses.put(type, new LongAdder());
            equipmentBusyNanos.put(type, new LongAdder());
        }
    }

    public void recordDish(int chefId, EquipmentType equipment, long cookNanos) {
        chefBusyNanos.get(chefId).add(cookNanos);
        equipmentUses.get(equipment).increment();
        equipmentBusyNanos.get(equipment).add(cookNanos);
    }

    /**
     * @param waitNanos 
     * @param totalNanos 
     * /** */
    public void recordOrder(int chefId, long waitNanos, long totalNanos) {
        chefOrders.get(chefId).increment();
        totalOrders.increment();
        totalWaitNanos.add(waitNanos);
        totalTimeNanos.add(totalNanos);
        maxWaitNanos.accumulateAndGet(waitNanos, Math::max);
    }

    public void printReport(long elapsedNanos, Kitchen kitchen) {
        double elapsedSec = elapsedNanos / 1e9;
        long orders = totalOrders.sum();

        System.out.println();
        System.out.println("================ СТАТИСТИКА ================");
        System.out.printf("Общее время работы: %.1f с%n", elapsedSec);
        System.out.printf("Выполнено заказов: %d%n%n", orders);

        System.out.println("Загрузка поваров:");
        System.out.println("+--------+---------+-------------+-----------+");
        System.out.println("| Повар  | Заказов | Готовил (с) | Загрузка  |");
        System.out.println("+--------+---------+-------------+-----------+");
        for (int i = 1; i <= chefsCount; i++) {
            double busySec = chefBusyNanos.get(i).sum() / 1e9;
            double load = elapsedSec > 0 ? busySec / elapsedSec * 100 : 0;
            System.out.printf("| Chef-%-2d| %7d | %11.1f | %8.1f%% |%n",
                    i, chefOrders.get(i).sum(), busySec, load);
        }
        System.out.println("+--------+---------+-------------+-----------+");

        System.out.println();
        System.out.println("Время ожидания заказов (создание -> начало готовки):");
        if (orders > 0) {
            double avg = totalWaitNanos.sum() / 1e9 / orders;
            double max = maxWaitNanos.get() / 1e9;
            double avgTotal = totalTimeNanos.sum() / 1e9 / orders;
            System.out.printf("  среднее: %.2f с, максимальное: %.2f с%n", avg, max);
            System.out.printf("Среднее время от заказа до готовности: %.2f с%n", avgTotal);
        } else {
            System.out.println("  заказов не было");
        }

        System.out.println();
        System.out.println("Использование оборудования:");
        for (EquipmentType type : EquipmentType.values()) {
            int units = kitchen.getCapacity(type);
            double busySec = equipmentBusyNanos.get(type).sum() / 1e9;
            double load = elapsedSec > 0 ? busySec / (elapsedSec * units) * 100 : 0;
            System.out.printf("  %-8s (x%d): блюд %d, загрузка %.1f%%%n",
                    type.getTitle(), units, equipmentUses.get(type).sum(), load);
        }
        System.out.println("============================================");
    }
}
