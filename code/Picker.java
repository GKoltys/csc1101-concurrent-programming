package code;

import java.util.List;
import java.util.Random;

public class Picker implements Runnable{
    
    private final String tid;
    private final WarehouseClock clock;
    private final List<Section> sections;
    private final EventLogger logger;
    private final TrolleyPool trolleyPool;
    private final float pickAttemptChance;
    private final Random rng = new Random();

    public Picker(String tid, WarehouseClock clock, List<Section> sections, EventLogger logger, TrolleyPool trolleyPool, int dailyPickAttempts, int numPickers){
        this.tid = tid;
        this.clock = clock;
        this.sections = sections;
        this.logger = logger;
        this.trolleyPool = trolleyPool;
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

                    long trolleyWaitStart = clock.getTick();
                    Trolley trolley = trolleyPool.acquire(); // Blocks if none available
                    long trolleyWaitedTicks = clock.getTick() - trolleyWaitStart;
                    logger.acquireTrolley(tid, trolley.getId(), trolleyWaitedTicks);

                    try{
                        // Logs pickerStart before any waiting
                        logger.pickerStart(tid, pickId, section.getName(), trolley.getId());

                        // Take a box and log when done
                        int waitedTicks = section.pickOneBox(clock, trolley);
                        clock.waitTicks(1);

                        logger.pickerDone(tid, pickId, section.getName(), waitedTicks, trolley.getId());
                    } finally{
                        // Process of releasing a trolley back to the pool
                        trolley.setLoad(trolley.getCurrentLoad() - 1); // Picking one box
                        trolleyPool.release(trolley);
                        logger.releaseTrolley(tid, trolley.getId());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
