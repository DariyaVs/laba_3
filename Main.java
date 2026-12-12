public class Main {

    private static final int WORK_TIME_SECONDS = 60;

    public static void main(String[] args) throws InterruptedException {

        Restaurant restaurant = new Restaurant(
                3, // waiters
                2  // chefs
        );

        System.out.println("Restaurant opened for " + WORK_TIME_SECONDS + " seconds");

        Thread.sleep(WORK_TIME_SECONDS * 1000L);

        restaurant.shutdown();

        System.out.println("Restaurant closed");
    }
}
