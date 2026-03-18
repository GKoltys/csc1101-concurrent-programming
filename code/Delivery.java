package code;

import java.util.Random;

// We make this a Runnable Interface which a Thread in Warehouse will run
// https://www.geeksforgeeks.org/java/implement-runnable-vs-extend-thread-in-java/
public class Delivery implements Runnable{
    
    private final WarehouseClock clock;
    private final StagingArea stagingArea;
    private final EventLogger logger;
    private final Random rng = new Random();

    public Delivery(WarehouseClock clock, StagingArea stagingArea, EventLogger logger){
        this.clock = clock;
        this.stagingArea = stagingArea;
        this.logger = logger;
    }

    // Every tick run a chance of a deilvery happening 1/100
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()){
            try {
                clock.waitTicks(1);

                if (rng.nextFloat() < 0.01){
                    int[] boxCounts = randomSplit(10, BoxType.values().length);
                    stagingArea.addDelivery(boxCounts);
                    logger.deliveryArrived(boxCounts);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int[] randomSplit(int boxes, int sections) {
        int[] counts = new int[sections];

        for (int i = 0; i < sections; i++){
            int randomBoxType = rng.nextInt(0, sections);
            counts[randomBoxType] = counts[randomBoxType] + 1;
        }

        return counts;
    }

    
    // If delivery happens populate the staging area with 10 new boxes

    // Find a way to randomly allocate the different types of boxes equalling to 10
}
