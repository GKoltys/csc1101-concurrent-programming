package code;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {
    
    public static void main(String[] args){

        String configPath = args.length > 0 ? args[0] : "config.properties";
        WarehouseConfig config = new WarehouseConfig(configPath);

        System.out.println("Warehouse simulation started");
        WarehouseClock clock = new WarehouseClock();
        EventLogger logger = new EventLogger(clock);
        StagingArea stagingArea = new StagingArea();
        TrolleyPool trolleyPool = new TrolleyPool(config.numTrolleys);

        List<Section> sections = new ArrayList<>();
        sections.add(new Section("electronics"));
        sections.add(new Section("medicines"));
        sections.add(new Section("books"));
        sections.add(new Section("clothes"));
        sections.add(new Section("tools"));
        
        clock.start();
 
        // Start delivery thread with configuration
        Thread deliveryThread = new Thread(new Delivery(clock, stagingArea, logger, config.deliveryProbability));
        deliveryThread.start();

        // Initialise a Stocker
        Thread stockerThread = new Thread(new Stocker("S1", clock, stagingArea, sections, logger));
        stockerThread.start();

        // Initialise pickers with configurations
        List<Thread> pickerThreads = new ArrayList<>();
        for (int i = 0; i < config.numPickers; i++){
            String tid = "P" + (i + 1);
            pickerThreads.add(new Thread(new Picker(tid, clock, sections, logger, trolleyPool, config.dailyPickAttempts, config.numPickers)));
            pickerThreads.get(i).start();
        }

        // Something for shutting down the program?
    }
}
