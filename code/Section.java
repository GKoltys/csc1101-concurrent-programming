package code;
public class Section {
    
    private final String name;
    private final int capacity;
    private int boxCount = 0;

    private boolean stockerPresent = false;
    private int pickerCount = 0;

    public Section(String name, int capacity){
        this.name = name;
        this.capacity = capacity;
    }

    public String getName(){
        return name;
    }

    public synchronized int getBoxCount(){
        return boxCount;
    }

    // // Stocker waits while another stocker or picker is active
    public synchronized void beginStocking() throws InterruptedException {
        while (stockerPresent || pickerCount > 0) {
            wait();
        }
        stockerPresent = true;
    }

    public synchronized int addBoxes(int amount) {
        int freeSpace = capacity - boxCount;
        int toAdd = Math.min(amount, freeSpace);

        System.out.println(
        "[DEBUG] Section=" + name +
        " before=" + boxCount +
        " free=" + freeSpace +
        " requested=" + amount +
        " stocked=" + toAdd
    );
        boxCount += toAdd;
        notifyAll();
        return toAdd;
    }

    // Stocker will release access when finished
    public synchronized void endStocking() {
        stockerPresent = false;
        notifyAll();
    }

    // Acquire access for picking, blocks for picker if stocker is stocking this section
    public synchronized int pickOneBox(WarehouseClock clock) throws InterruptedException {
        long waitStart = clock.getTick();

        // Wait for box if picker arrives at an empty section
        while (stockerPresent || boxCount == 0) {
            wait();
        }

        int waitedTicks = (int)(clock.getTick() - waitStart);
        
        pickerCount++;
        try {
            // Picker takes a box if there is one present at the chosen section
            boxCount--;
            // space may now be available for a waiting stocker
            notifyAll();
        } finally {
            // Picker will release access when finished
            pickerCount--;
            notifyAll();
        }

        return waitedTicks;
    }

    public synchronized void waitForSpace() throws InterruptedException {
        while (boxCount >= capacity) {
            wait();
        }  
    }

}
