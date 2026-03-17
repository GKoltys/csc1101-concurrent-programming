package code;

import java.util.List;
import java.util.Random;

public class Picker {
    
    private final String tid;
    private final List<Section> sections;
    private final EventLogger logger;
    private final int numPickers;
    private final Random rng = new Random(); // need to choose between a per-tick probability or using a set seed like described in the assignment

    public Picker(String tid, List<Section> sections, EventLogger logger, int numPickers){
        this.tid = tid;
        this.sections = sections;
        this.logger = logger;
        this.numPickers = numPickers;
    }

    // Compute pick rate

    // Choose a section to go to

    // Start picking

    // Acquire access and either wait for a box to arrive or take an existing box

    // Done picking and go again
}
