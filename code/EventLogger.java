package code;

import java.util.concurrent.atomic.AtomicInteger;

// Thread safe event logger using synchronisation and atomic variables
public class EventLogger {

    private final WarehouseClock clock;
    private final AtomicInteger pickIdCounter = new AtomicInteger(1);

    public EventLogger(WarehouseClock clock){
        this.clock = clock;
    }

    public int nextPickId(){
        return pickIdCounter.getAndIncrement();
    }
    
    public synchronized void deliveryArrived(int[] boxes){
        System.out.printf("tick=%d tid=DEL event=delivery_arrived " +
            "electronics=%d medicines=%d books=%d clothes=%d tools=%d%n",
            clock.getTick(), boxes[0], boxes[1], boxes[2], boxes[3], boxes[4]
        );
    }

    // Stocker logs
    public synchronized void stockerLoad(String tid, int[] boxes, int total){
        System.out.printf("tick=%d tid=%s event=stocker_load " +
            "electronics=%d medicines=%d books=%d clothes=%d tools=%d total_load=%d%n",
            clock.getTick(), tid, boxes[0], boxes[1], boxes[2], boxes[3], boxes[4], total
        );
    }

    public synchronized void stockerMove(String tid, String from, String to, int load, int trolleyId){
        System.out.printf("tick=%d tid=%s event=move from=%s to=%s load=%d trolley_id=%d%n",
            clock.getTick(), tid, from, to, load, trolleyId
        );
    }

    public synchronized void stockerBegin(String tid, String section, int amount, int trolleyId){
        System.out.printf("tick=%d tid=%s event=stock_begin section=%s amount=%d trolley_id=%d%n",
            clock.getTick(), tid, section, amount, trolleyId
        );
    }

    public synchronized void stockerEnd(String tid, String section, int stocked, int remaining, int trolleyId){
        System.out.printf("tick=%d tid=%s event=stock_end section=%s stocked=%d remaining_load=%d trolley_id=%d%n",
            clock.getTick(), tid, section, stocked, remaining, trolleyId
        );
    }

    public synchronized void stockerBreakStart(String tid, int duration) {
        System.out.printf("tick=%d tid=%s event=break_start duration=%d%n",
        clock.getTick(), tid, duration
    );
}

    public synchronized void stockerBreakEnd(String tid) {
        System.out.printf("tick=%d tid=%s event=break_end%n",
        clock.getTick(), tid
    );
}

    // Picker logs
    public synchronized void pickerStart(String tid, int pickId, String section, int trolleyId){
        System.out.printf("tick=%d tid=%s event=pick_start pick_id=%d section=%s trolley_id=%d%n",
            clock.getTick(), tid, pickId, section, trolleyId
        );
    }

    public synchronized void pickerDone(String tid, int pickId, String section, int waitedTicks, int trolleyId){
        System.out.printf("tick=%d tid=%s event=pick_done pick_id=%d section=%s waited_ticks=%d trolley_id=%d%n",
            clock.getTick(), tid, pickId, section, waitedTicks, trolleyId
        );
    }

    // Trolley logs
    public synchronized void acquireTrolley(String tid, int trolleyId, long waitedTicks) {
        System.out.printf("tick=%d tid=%s event=acquire_trolley trolley_id=%d waited_ticks=%d%n",
            clock.getTick(), tid, trolleyId, waitedTicks
        );
    }

    public synchronized void releaseTrolley(String tid, int trolleyId) {
        System.out.printf("tick=%d tid=%s event=release_trolley trolley_id=%d%n",
            clock.getTick(), tid, trolleyId
        );
    }
}
