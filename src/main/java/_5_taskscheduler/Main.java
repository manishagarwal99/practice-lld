package _5_taskscheduler;
import java.util.concurrent.*;


public class Main {
    public static void main(String[] args) {

        _5_taskscheduler.Executors scheduler = new Executors(3);

        Runnable runnable = () -> System.out.println("Run once after 2s");
        scheduler.schedule(runnable, 2, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(
            () -> System.out.println("Fixed rate task: " + System.currentTimeMillis()),
            1, 3, TimeUnit.SECONDS
        );

        scheduler.scheduleWithFixedDelay(
            () -> System.out.println("Fixed delay task: " + System.currentTimeMillis()),
            1, 2, TimeUnit.SECONDS
        );

        // Stop after some time (for demo)
        try {
            Thread.sleep(10000);
        } catch (InterruptedException ignored) {}
        scheduler.shutdown();
    }
}