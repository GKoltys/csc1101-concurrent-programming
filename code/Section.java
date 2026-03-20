package code;
public class Section {
    
    private final String name;
    private int boxCount = 0;

    private boolean stockerPresent = false;
    private int pickerCount = 0;

    public Section(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public synchronized int getBoxCount(){
        return boxCount;
    }

    // // Picker waits while stocker is active or while the section is empty
    public synchronized void beginStocking() throws InterruptedException {
        while (stockerPresent || pickerCount > 0) {
            wait();
        }
        stockerPresent = true;
    }

    public synchronized void addBoxes(int amount) {
        boxCount += amount;
    }

    // Stocker will release access when finished
    public synchronized void endStocking() {
        stockerPresent = false;
        notifyAll();
    }

    // ----

    // Acquire access for picking, blocks for picker if stocker is stocking this section
    public synchronized int pickOneBox(WarehouseClock clock, Trolley trolley) throws InterruptedException {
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
            trolley.setLoad(1);
        } finally {
            // Picker will release access when finished
            pickerCount--;
            notifyAll();
        }

        return waitedTicks;
    }

}
