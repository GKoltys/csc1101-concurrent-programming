package code;

import java.util.List;

public class Stocker implements Runnable {
    
    private final String tid;
    private final StagingArea stagingArea;
    private final List<Section> sections;
    private final EventLogger logger;

    private final WarehouseClock clock;

    public Stocker(String tid, WarehouseClock clock, StagingArea stagingArea, List<Section> sections, EventLogger logger) {
        this.tid = tid;
        this.stagingArea = stagingArea;
        this.sections = sections;
        this.logger = logger;
        this.clock = clock;
    }

        @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                int[] load = stagingArea.takeUpTo10();

                // taking from staging takes 1 tick
                clock.waitTicks(1);

                int remainingLoad = total(load);
                logger.stockerLoad(tid, load, remainingLoad);

                String from = "staging";

                // Collect boxes from staging area, if empty then wait
                // Distribute them across all the different sections accordingly
                for (int i = 0; i < load.length; i++) {
                    int amount = load[i];
                    if (amount == 0) {
                        continue;
                    }

                    Section section = sections.get(i);

                    logger.stockerMove(tid, from, section.getName(), remainingLoad);

                    // move from current place to next section:
                    // 10 ticks + remaining load
                    clock.waitTicks(10 + remainingLoad);

                    // Once stocker has access let them stock boxes of this sections type here. (unlimited space atm but will have limits in the "good project")
                    section.beginStocking();
                    try {
                        logger.stockerBegin(tid, section.getName(), amount);

                        // 1 tick per box stocked
                        clock.waitTicks(amount);
                        section.addBoxes(amount);

                        remainingLoad -= amount;

                        logger.stockerEnd(tid, section.getName(), amount, remainingLoad);
                    } finally {
                        // Release exclusive stocking access for this section
                        section.endStocking();
                    }

                    from = section.getName();
                }

                if (!from.equals("staging")) {
                    logger.stockerMove(tid, from, "staging", 0);
                    clock.waitTicks(10);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int total(int[] boxes) {
        int sum = 0;
        for (int x : boxes) {
            sum += x;
        }
        return sum;
    }

}
