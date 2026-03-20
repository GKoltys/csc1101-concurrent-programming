package code;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {
    
    private static final int numPickers = 5;
    private static final int numStockers = 3;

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

        // Initialise stockers based on numStockers
        List<Thread> stockerThreads = new ArrayList<>();
        for (int i = 0; i < numStockers; i++){
            String tid = "S" + (i + 1);
            stockerThreads.add(new Thread(new Stocker(tid, clock, stagingArea, sections, logger)));
            stockerThreads.get(i).start();
        }

        // Initialise pickers based on numPickers
        List<Thread> pickerThreads = new ArrayList<>();
        for (int i = 0; i < numPickers; i++){
            String tid = "P" + (i + 1);
            pickerThreads.add(new Thread(new Picker(tid, clock, sections, logger, numPickers)));
            pickerThreads.get(i).start();
        }

        // Something for shutting down the program?
    }
}

class BoxCount{
    public BoxType boxType;
    public int count;
}
