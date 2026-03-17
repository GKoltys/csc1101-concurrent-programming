package code;

import java.util.Random;

public class Delivery {
    
    private final StagingArea stagingArea;
    private final EventLogger logger;
    private final Random rng = new Random();

    public Delivery(StagingArea stagingArea, EventLogger logger){
        this.stagingArea = stagingArea;
        this.logger = logger;
    }

    // Every tick run a chance of a deilvery happening 1/100

    // If delivery happens populate the staging area with 10 new boxes

    // Find a way to randomly allocate the different types of boxes equalling to 10
}
