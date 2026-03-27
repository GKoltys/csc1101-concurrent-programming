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
                    int[] load = stagingArea.takeUpTo10(buildPriorityOrderForLoading());

                    // taking from staging takes 1 tick
                    clock.waitTicks(1);

                    int remainingLoad = total(load);
                    trolley.setLoad(remainingLoad);
                    logger.stockerLoad(tid, load, remainingLoad);

                    String from = "staging";

                    // Keep trying until all carried boxes are stocked
                    while (remainingLoad > 0) {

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

                                // 1 tick per box stocked
                                clock.waitTicks(stocked);

                                load[i] -= stocked;
                                remainingLoad -= stocked;
                                trolley.setLoad(remainingLoad);

                                logger.stockerEnd(tid, section.getName(), stocked, remainingLoad, trolley.getId());

                            } finally {
                                // Release exclusive stocking access for this section
                                if (beganStocking){
                                    section.endStocking();

                                }
                            }

                            from = section.getName();
                        }

                        // if still has load
                        if (remainingLoad > 0) {
                            if (!from.equals("staging")) {
                                logger.stockerMove(tid, from, "staging", remainingLoad, trolley.getId());
                                clock.waitTicks(10 + remainingLoad);
                                from = "staging";
                            }

                            stagingArea.topUpPrioritised(load, buildPriorityOrderForLoading());
                            clock.waitTicks(1);

                            remainingLoad = total(load);
                            trolley.setLoad(remainingLoad);
                            logger.stockerLoad(tid, load, remainingLoad);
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

    // when taking boxes from staging prioritise empty sections and waiting pickers
    private List<Integer> buildPriorityOrderForLoading() {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getPriorityScore() != 0) order.add(i);
        }

        order.sort(Comparator.comparingInt(
            (Integer i) -> sections.get(i).getPriorityScore()
        ).reversed());

        return order;
    }

}
