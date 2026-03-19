package code;

import java.util.concurrent.atomic.AtomicLong;

public class WarehouseClock {
    // Configurable tickDuration field which can be used to change the speed of the program
    public static final long tickDuration = 100;

    // Configurable dayDuration field which will alter pick frequency
    public static final int dayDuration = 1000;

    // https://docs.oracle.com/javase/tutorial/essential/concurrency/atomicvars.html
    // Using an AtomicInteger we avoid unnecessary synchronisation
    private final AtomicLong currentTick = new AtomicLong(0);

    // https://www.geeksforgeeks.org/java/killing-threads-in-java/
    // Made var volatile in order to avoid visibility issues for threads
    private volatile boolean running = true;

    // This starts the clock thread and returns it so callers can access it
    public Thread start() {
        Thread t = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(tickDuration);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                currentTick.incrementAndGet();
            }
        });

        t.start();
        return t;
    }

    public long getTick(){
        return currentTick.get();
    }

    public void stop(){
        running = false;
    }

    public void waitTicks(long ticks) throws InterruptedException {
        if (ticks <= 0) return;
        long start = getTick();
        long finish = start + ticks;
        
        while (getTick() < finish){
            Thread.sleep(tickDuration);
        }
    }

}
