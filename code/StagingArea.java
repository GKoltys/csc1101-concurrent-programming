package code;

import java.util.Map;

public class StagingArea {
    
    private int totalBoxes = 0;
    private Map<BoxType, Integer> boxCounts = Map.ofEntries(
        Map.entry(BoxType.ELECTRONICS, 0),
        Map.entry(BoxType.MEDICINES, 0),
        Map.entry(BoxType.BOOKS, 0),
        Map.entry(BoxType.CLOTHES, 0),
        Map.entry(BoxType.TOOLS, 0)
    );

    // Might need to lock this?
    public void addDelivery(BoxCount[] deliveryBoxes){
        for (BoxCount boxes : deliveryBoxes){
            boxCounts.put(boxes.boxType, boxCounts.get(boxes.boxType) + boxes.count);
            totalBoxes += 1;
        }
    }

    // Need to allow stockers to collect from here when a box is available
    // maybe based on a Condition like available boxes

    // Might need to lock this?
    public int getTotalBoxes(){
        return totalBoxes;
    }
}
