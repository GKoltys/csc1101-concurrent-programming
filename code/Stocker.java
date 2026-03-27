package code;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.Comparator;

public class Stocker implements Runnable {
    
    private final String tid;
    private final StagingArea stagingArea;
    private final List<Section> sections;
    private final EventLogger logger;
    private final TrolleyPool trolleyPool;

    private final int breakIntervalMin;
    private final int breakIntervalMax;
    private final int breakDuration;
    private final Random rng = new Random();
    private long nextBreakTick;

    private final WarehouseClock clock;

    public Stocker(String tid, WarehouseClock clock, StagingArea stagingArea, List<Section> sections, EventLogger logger, 
        TrolleyPool trolleyPool, int breakIntervalMin, int breakIntervalMax, int breakDuration) {
        this.tid = tid;
        this.stagingArea = stagingArea;
        this.sections = sections;
        this.logger = logger;
        this.trolleyPool = trolleyPool;
        this.clock = clock;
        this.breakIntervalMin = breakIntervalMin;
        this.breakIntervalMax = breakIntervalMax;
        this.breakDuration = breakDuration;

        this.nextBreakTick = clock.getTick() + randomBreakInterval();
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Take breaks only at staging, before starting a new load
                if (clock.getTick() >= nextBreakTick) {
                    logger.stockerBreakStart(tid, breakDuration);
                    clock.waitTicks(breakDuration);
                    logger.stockerBreakEnd(tid);

                    nextBreakTick = clock.getTick() + randomBreakInterval();
                }

                // Acquire trolley before collecting boxes
                long trolleyWaitStart = clock.getTick();
                Trolley trolley = trolleyPool.acquire(); // Blocks if none available
                long trolleyWaitedTicks = clock.getTick() - trolleyWaitStart;
                logger.acquireTrolley(tid, trolley.getId(), trolleyWaitedTicks);
                
                try {
                    int[] load = stagingArea.takeUpTo10();

                    // taking from staging takes 1 tick
                    clock.waitTicks(1);

                    int remainingLoad = total(load);
                    trolley.setLoad(remainingLoad);
                    logger.stockerLoad(tid, load, remainingLoad);

                    String from = "staging";

                    // Keep trying until all carried boxes are stocked
                    while (remainingLoad > 0) {
                        boolean stockedAnything = false;
                        Section blockedSection = null;

                        // prioritise sections
                        List<Integer> sectionOrder = new ArrayList<>();
                        for (int i = 0; i < load.length; i++) {
                            if (load[i] > 0) {
                                sectionOrder.add(i);
                            }
                        }
                        sectionOrder.sort(Comparator.comparingInt(
                            (Integer i) -> sections.get(i).getPriorityScore()
                        ).reversed());

                        // loop through each section type to stock
                        for (int i : sectionOrder) {
                            int amount = load[i];
                            if (amount == 0) {
                                continue;
                            }

                            Section section = sections.get(i);

                            // when moving between sections
                            if (!from.equals(section.getName())) {
                                logger.stockerMove(tid, from, section.getName(), remainingLoad, trolley.getId());

                                // 10 ticks + remaining load
                                clock.waitTicks(10 + remainingLoad);
                            }

                            boolean beganStocking = false;

                            // Once stocker has access let them stock boxes of a section type
                            try {
                                section.beginStocking();
                                beganStocking = true;

                                logger.stockerBegin(tid, section.getName(), amount, trolley.getId());

                                // attempt stocking, may be partial
                                int stocked = section.addBoxes(amount);

                                // if section full
                                if (stocked == 0) {

                                    // Remember one blocked section to wait on later
                                    if (blockedSection == null) {
                                        blockedSection = section;
                                    }
                                }

                                // 1 tick per box stocked
                                clock.waitTicks(stocked);

                                load[i] -= stocked;
                                remainingLoad -= stocked;
                                trolley.setLoad(remainingLoad);

                                logger.stockerEnd(tid, section.getName(), stocked, remainingLoad, trolley.getId());

                                if (stocked > 0) {
                                    stockedAnything = true;
                                }

                            } finally {
                                // Release exclusive stocking access for this section
                                if (beganStocking){
                                    section.endStocking();

                                }
                            }

                            from = section.getName();
                        }

                        // if nothing was stocked
                        if (remainingLoad > 0 && !stockedAnything) {
                                // instead of waiting on full section forever, return to staging
                                logger.stockerMove(tid, from, "staging", remainingLoad, trolley.getId());

                                clock.waitTicks(10 + remainingLoad);

                                break;
                        }

                    }
                 
                    // return to staging once all boxes were stocked
                    if (!from.equals("staging")) {
                        logger.stockerMove(tid, from, "staging", 0, trolley.getId());
                        clock.waitTicks(10);
                    }

                } finally {
                    trolley.setLoad(0);
                    trolleyPool.release(trolley);
                    logger.releaseTrolley(tid, trolley.getId());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // calculates number of boxes currently carried
    private int total(int[] boxes) {
        int sum = 0;
        for (int x : boxes) {
            sum += x;
        }
        return sum;
    }

    // create a stocker break time between 200 - 300 ticks
    private int randomBreakInterval() {
        return breakIntervalMin + rng.nextInt(breakIntervalMax - breakIntervalMin + 1);
    }

}
