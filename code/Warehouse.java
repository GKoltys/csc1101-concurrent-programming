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
        sections.add(new Section("electronics", config.sectionCapacity));
        sections.add(new Section("medicines", config.sectionCapacity));
        sections.add(new Section("books", config.sectionCapacity));
        sections.add(new Section("clothes", config.sectionCapacity));
        sections.add(new Section("tools", config.sectionCapacity));
        
        clock.start();
 
        // Start delivery thread with configuration
        Thread deliveryThread = new Thread(new Delivery(clock, stagingArea, logger, config.deliveryProbability));
        deliveryThread.start();

        // Initialise stockers
        List<Thread> stockerThreads = new ArrayList<>();
        for (int i = 0; i < config.numStockers; i++){
            String tid = "S" + (i + 1);
            stockerThreads.add(new Thread(new Stocker(tid, clock, stagingArea, sections, logger,
                trolleyPool, config.breakIntervalMin, config.breakIntervalMax, config.breakDuration)));
            stockerThreads.get(i).start();
        }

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
