import java.util.Scanner;

public class Main {

    private static final int DEFAULT_WAITERS = 3;
    private static final int DEFAULT_CHEFS = 2;
    private static final int DEFAULT_WORK_TIME_SECONDS = 60;

    public static void main(String[] args) throws InterruptedException {

        int waiters;
        int chefs;
        int workTime;

        if (args.length >= 2) {
            waiters = Integer.parseInt(args[0]);
            chefs = Integer.parseInt(args[1]);
            workTime = args.length >= 3 ? Integer.parseInt(args[2]) : DEFAULT_WORK_TIME_SECONDS;
        } else {
            Scanner sc = new Scanner(System.in);
            waiters = readInt(sc, "Количество официантов", DEFAULT_WAITERS);
            chefs = readInt(sc, "Количество поваров", DEFAULT_CHEFS);
            workTime = readInt(sc, "Время работы ресторана (сек)", DEFAULT_WORK_TIME_SECONDS);
        }

        Restaurant restaurant = new Restaurant(waiters, chefs);

        System.out.printf("Restaurant opened for %d seconds (waiters: %d, chefs: %d)%n",
                workTime, waiters, chefs);

        Thread.sleep(workTime * 1000L);

        System.out.println("Restaurant is closing: no new orders, finishing accepted ones...");
        restaurant.shutdown();

        System.out.println("Restaurant closed");
    }

    private static int readInt(Scanner sc, String prompt, int defaultValue) {
        System.out.printf("%s [%d]: ", prompt, defaultValue);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";
        if (line.isEmpty()) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(line);
            return value > 0 ? value : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
