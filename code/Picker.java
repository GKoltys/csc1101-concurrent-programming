package code;

import java.util.List;
import java.util.Random;

public class Picker implements Runnable{
    
    private final String tid;
    private final WarehouseClock clock;
    private final List<Section> sections;
    private final EventLogger logger;
    private final int numPickers;
    private final int dayDuration;
    private final int dailyPickAttempts = 100;
    private final Random rng = new Random();

    public Picker(String tid, WarehouseClock clock, List<Section> sections, EventLogger logger, int numPickers){
        this.tid = tid;
        this.clock = clock;
        this.sections = sections;
        this.logger = logger;
        this.numPickers = numPickers;
        this.dayDuration = WarehouseClock.dayDuration;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()){
            // Calculate the time between pick attempts based on amount of pickers
            // Lets say 1 day is 1000 ticks, and we want approximately 100 attempts per day between all pickers
            // 1 picker = wait of 1000 / 100 = 10 ticks
            // 5 pickers = wait of (1000 / 100) * numPickers = 50 ticks
            try {
                // Feels like a poor solution, doesnt take any waiting into consideration
                // and will always result in total picks being less than the dailyPickAttempts
                long waitTicks = (dayDuration / dailyPickAttempts) * numPickers;
                clock.waitTicks(waitTicks);

                // Chooses a random section
                int sectionChoice = rng.nextInt(sections.size());
                Section section = sections.get(sectionChoice);
                int pickId = logger.nextPickId(); // TODO make sure first one is 1

                // Logs pickerStart before any waiting
                logger.pickerStart(tid, pickId, section.getName());

                // Take a box and log when done
                clock.waitTicks(1);
                int waitedTicks = section.pickOneBox(clock);
                logger.pickerDone(tid, pickId, section.getName(), waitedTicks);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
