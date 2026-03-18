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
    
    public synchronized void deliveryArrived(BoxCount[] boxes){
        System.out.printf("tick=%d tid=DEL event=delivery_arrived " +
            "electronics=%d books=%d medicines=%d clothes=%d tools=%d",
            clock.getTick(), boxes[0].count, boxes[1].count, boxes[2].count, boxes[3].count, boxes[4].count
        );
    }

    // Stocker logs
    public synchronized void stockerLoad(String tid, BoxCount[] boxes, int total){
        System.out.printf("tick=%d tid=%s event=stocker_load " +
            "electronics=%d books=%d medicines=%d clothes=%d tools=%d total_load=%d",
            clock.getTick(), tid, boxes[0].count, boxes[1].count, boxes[2].count, boxes[3].count, boxes[4].count, total
        );
    }

    public synchronized void stockerMove(String tid, String from, String to, int load){
        System.out.printf("tick=%d tid=%s event=move from=%s to=%s load=%d",
            clock.getTick(), tid, from, to, load
        );
    }

    public synchronized void stockerBegin(String tid, String section, int amount){
        System.out.printf("tick=%d tid=%s event=stock_begin section=%s amount=%d",
            clock.getTick(), tid, section, amount
        );
    }

    public synchronized void stockerEnd(String tid, String section, int stocked, int remaining){
        System.out.printf("tick=%d tid=%s event=stock_end section=%s stocked=%d remaining_load=%d",
            clock.getTick(), tid, section, stocked, remaining
        );
    }

    // Could add more logs for idling?

    // Picker logs
    public synchronized void pickerStart(String tid, int pickId, String section){
        System.out.printf("tick=%d tid=%s event=pick_start pick_id=%d section=%s",
            clock.getTick(), tid, pickId, section
        );
    }

    public synchronized void pickerDone(String tid, int pickId, String section, int waitedTicks){
        System.out.printf("tick=%d tid=%s event=pick_done pick_id=%d section=%s waited_ticks=%d",
            clock.getTick(), tid, pickId, section, waitedTicks
        );
    }

    // Could add more logs for idling?
}
