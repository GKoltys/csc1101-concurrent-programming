package code;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TrolleyPool {
    
    // This is a thread safe queue that supports waiting when the queue is empty or full
    // https://www.geeksforgeeks.org/java/blockingqueue-interface-in-java/
    private final BlockingQueue<Trolley> available;

    public TrolleyPool(int numTrolleys){
        available = new LinkedBlockingQueue<>(numTrolleys);
        for (int i = 1; i <= numTrolleys; i++){
            available.add(new Trolley(i));
        }
    }

    public Trolley acquire() throws InterruptedException{
        return available.take(); // Blocks if there are none available
    }

    public void release(Trolley trolley){
        if (!trolley.isEmpty()){
            throw new IllegalStateException(
                "Cannot release trolley " + trolley.getId() + ", it still has " + trolley.getCurrentLoad() + " boxes"
            );
        }
        available.add(trolley);
    }
}
