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

    // Might need to lock this since its changing
    public int getBoxCount(){
        return boxCount;
    }

    // Give stocker exclusive access here for stocking. Is blocked while pickers are active at this section

    // Once stocker has access let them stock boxes of this sections type here. (unlimited space atm but will have limits in the "good project")

    // Stocker will release access when finished

    // ----

    // Acquire access for picking, blocks for picker if stocker is stocking this section

    // Wait for box if picker arrives at an empty section

    // Picker takes a box if there is one present at the chosen section

    // Picker will release access when finished
}
