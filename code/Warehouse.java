package code;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {
    
    private static final int numPickers = 0;

    public static void main(String[] args){

        EventLogger logger = new EventLogger();
        StagingArea stagingArea = new StagingArea();

        List<Section> sections = new ArrayList<>();
        sections.add(new Section("electronics"));
        sections.add(new Section("medicines"));
        sections.add(new Section("books"));
        sections.add(new Section("clothes"));
        sections.add(new Section("tools"));
        

        // Start clock/ticks

        // Initialise deliveries

        // Initialise a Stocker

        // Initialise pickers based on numPickers

        // Something for shutting down the program?
    }
}

class BoxCount{
    public BoxType boxType;
    public int count;
}
