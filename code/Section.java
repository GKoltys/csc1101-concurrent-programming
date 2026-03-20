package code;
public class Section {
    
    private final String name;
    private final int capacity;
    private int boxCount = 0;

    private boolean stockerPresent = false;
    private int pickerCount = 0;
    private int waitingPickers = 0;

    public Section(String name, int capacity){
        this.name = name;
        this.capacity = capacity;
    }

    // return section name
    public String getName(){
        return name;
    }

    // Stocker waits while another stocker or picker is active
    public synchronized void beginStocking() throws InterruptedException {
        while (stockerPresent || pickerCount > 0) {
            wait();
        }
        stockerPresent = true;
    }

    // called by stockers attempting to add a box, adds boxes up to section capacity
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

        // wake waiting pickers and stockers
        notifyAll();

        // returns number of boxes stocked
        return toAdd;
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
        boolean countedAsWaiting = false;

        // Wait for box if picker arrives at an empty section
        try {
            while (stockerPresent || boxCount == 0) {
                if (!countedAsWaiting) {
                    waitingPickers++;
                    countedAsWaiting = true;
                }
                wait();
            }
        } finally {
            if (countedAsWaiting) {
                waitingPickers--;
            }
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

    // called by stockers when section is full
    public synchronized void waitForSpace() throws InterruptedException {
        while (boxCount >= capacity) {
            wait();
        }  
    }

    // give section a priority score based on number of waiting pickers and if its empty
    public synchronized int getPriorityScore() {
        int score = waitingPickers * 100;
        if (boxCount == 0) {
            score += 10;
        }
        return score;
    }

}
