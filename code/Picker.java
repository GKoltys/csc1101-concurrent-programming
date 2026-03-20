package code;

import java.util.List;
import java.util.Random;

public class Picker implements Runnable{
    
    private final String tid;
    private final WarehouseClock clock;
    private final List<Section> sections;
    private final EventLogger logger;
    private final int dailyPickAttempts = 100; // Configurable field which controls how many picks should happen on average during a day
    private final float pickAttemptChance;
    private final Random rng = new Random();

    public Picker(String tid, WarehouseClock clock, List<Section> sections, EventLogger logger, int numPickers){
        this.tid = tid;
        this.clock = clock;
        this.sections = sections;
        this.logger = logger;
        this.pickAttemptChance = (float) dailyPickAttempts / WarehouseClock.dayDuration / numPickers; // Calculation for the chance of a picker to pick every tick
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()){
            try {
                clock.waitTicks(1);
                
                if (rng.nextFloat() < pickAttemptChance){
                    // Chooses a random section
                    int sectionChoice = rng.nextInt(sections.size());
                    Section section = sections.get(sectionChoice);
                    int pickId = logger.nextPickId();

                    // Logs pickerStart before any waiting
                    logger.pickerStart(tid, pickId, section.getName());

                    // Take a box and log when done
                    int waitedTicks = section.pickOneBox(clock);
                    clock.waitTicks(1);

                    logger.pickerDone(tid, pickId, section.getName(), waitedTicks);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
