package code;

import java.util.List;

public class Stocker {
    
    private final String tid;
    private final StagingArea stagingArea;
    private final List<Section> sections;
    private final EventLogger logger;

    public Stocker(String tid, StagingArea stagingArea, List<Section> sections, EventLogger logger){
        this.tid = tid;
        this.stagingArea = stagingArea;
        this.sections = sections;
        this.logger = logger;
    }

    // Collect boxes from staging area, if empty then wait

    // Distribute them across all the different sections accordingly

    // Return to staging area
}
