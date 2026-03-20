package code;

import java.util.Random;

// We make this a Runnable Interface which a Thread in Warehouse will run
// https://www.geeksforgeeks.org/java/implement-runnable-vs-extend-thread-in-java/
public class Delivery implements Runnable{
    
    private final WarehouseClock clock;
    private final StagingArea stagingArea;
    private final EventLogger logger;
    private final double deliveryProbability;
    private final Random rng = new Random();

    public Delivery(WarehouseClock clock, StagingArea stagingArea, EventLogger logger, double deliveryProbability){
        this.clock = clock;
        this.stagingArea = stagingArea;
        this.logger = logger;
        this.deliveryProbability = deliveryProbability;
    }

    // Every tick run a chance of a deilvery happening 1/100
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()){
            try {
                clock.waitTicks(1);

                if (rng.nextDouble() < deliveryProbability){
                    int[] boxCounts = randomSplit(10, BoxType.values().length);
                    stagingArea.addDelivery(boxCounts);
                    logger.deliveryArrived(boxCounts);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // An int array the size of how many sections exist is randomly populated
    // This simulates the boxes being given a type
    private int[] randomSplit(int boxes, int sections) {
        int[] counts = new int[sections];

        for (int i = 0; i < boxes; i++){
            int randomBoxType = rng.nextInt(0, sections);
            counts[randomBoxType] = counts[randomBoxType] + 1;
        }

        return counts;
    }
}
