package code;

import java.util.EnumMap;
import java.util.List;
import java.util.Random;

// the shared area between the delivery thread and stocker threads
public class StagingArea {
    
    private int totalBoxes = 0;
    private final EnumMap<BoxType, Integer> boxCounts = new EnumMap<>(BoxType.class);
    private final int keyCount;
    
    private final Random rng = new Random();

    public StagingArea() {
        int keyCount = 0;
        for (BoxType type: BoxType.values()) {
            boxCounts.put(type, 0);
            keyCount++;
        }
        this.keyCount = keyCount;
    }

    // called by delivery thread to add boxes, wakes any stockers blocked waiting for boxes
    public synchronized void addDelivery(int[] deliveryBoxes){
        BoxType[] types = BoxType.values();

        for (int i = 0; i < types.length; i++) {
            BoxType type = types[i];
            int amount = deliveryBoxes[i];
            boxCounts.put(type, boxCounts.get(type) + amount);
            totalBoxes += amount;
        }

        notifyAll();
    }

    // Need to allow stockers to collect from here when a box is available
    public synchronized int[] takeUpTo10(List<Integer> preferredOrder) throws InterruptedException {
        // wait if no available boxes
        while (totalBoxes == 0) {
            wait();
        }

        int[] taken = new int[BoxType.values().length];
        int remainingCapacity = 10;

        // First load 1 box per prioritised section
        for (int i : preferredOrder) {
            if (remainingCapacity == 0) {
                break;
            }

            BoxType type = BoxType.values()[i];
            int available = boxCounts.get(type);
            int amountToTake = 1;

            taken[i] += amountToTake;
            boxCounts.put(type, available - amountToTake);
            totalBoxes -= amountToTake;
            remainingCapacity -= amountToTake;
        }

        // Load remaining boxes randomly
        for (int i = 0; i < remainingCapacity; i++){
            int randomBoxType = rng.nextInt(0, keyCount);

            BoxType type = BoxType.values()[randomBoxType];
            int available = boxCounts.get(type);

            taken[randomBoxType] += 1;
            boxCounts.put(type, available - 1);
            totalBoxes -= 1;
        }

        return taken;
    }

    // top up an existing load so total carried becomes at most 10
    public synchronized int[] topUpPrioritised(int[] currentLoad, List<Integer> preferredOrder) throws InterruptedException {
        int currentTotal = total(currentLoad);

        if (currentTotal >= 10) {
            return currentLoad;
        }

        // wait only if there are no boxes at all and trolley still needs more
        while (totalBoxes == 0) {
            wait();
        }

        int remainingCapacity = 10 - currentTotal;

        // Load 1 box per prioritised section
        for (int i : preferredOrder) {
            if (remainingCapacity == 0) {
                break;
            }

            BoxType type = BoxType.values()[i];
            int available = boxCounts.get(type);
            int amountToTake = 1;

            currentLoad[i] += amountToTake;
            boxCounts.put(type, available - amountToTake);
            totalBoxes -= amountToTake;
            remainingCapacity -= amountToTake;
        }

        return currentLoad;
    }

    private int total(int[] boxes) {
        int sum = 0;
        for (int x : boxes) {
            sum += x;
        }
        return sum;
    }
}
