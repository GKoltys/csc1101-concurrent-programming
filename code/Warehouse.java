package code;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {
    
    private static final int numPickers = 0;

    public static void main(String[] args){

        System.out.println("Warehouse simulation started");
        WarehouseClock clock = new WarehouseClock();
        EventLogger logger = new EventLogger(clock);
        StagingArea stagingArea = new StagingArea();

        List<Section> sections = new ArrayList<>();
        sections.add(new Section("electronics"));
        sections.add(new Section("medicines"));
        sections.add(new Section("books"));
        sections.add(new Section("clothes"));
        sections.add(new Section("tools"));
        
        clock.start();
 
        // Start delivery thread
        Thread deliveryThread = new Thread(new Delivery(clock, stagingArea, logger));
        deliveryThread.start();

        // Initialise a Stocker
        Thread stockerThread = new Thread(new Stocker("S1", clock, stagingArea, sections, logger));
        stockerThread.start();

        // Initialise pickers based on numPickers

        // Something for shutting down the program?
    }
}

class BoxCount{
    public BoxType boxType;
    public int count;
}
