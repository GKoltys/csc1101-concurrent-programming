package code;

public class Trolley {
    
    private final int id;
    private final int capacity = 10;
    private int currentLoad = 0;

    public Trolley(int id){
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public int getCapacity(){
        return capacity;
    }

    public int getCurrentLoad(){
        return currentLoad;
    }

    // Making sure the trolley capacity does not fall outside the bounds.
    // Throwing exception to easily notice error when testing
    public void setLoad(int load){
        if (load < 0 || load > capacity){
            throw new IllegalArgumentException(
                "Trolley load must be between 0 and " + capacity + ", got: " + load
            );
        }
        this.currentLoad = load;
    }

    public boolean isEmpty(){
        return currentLoad == 0;
    }

    @Override
    public String toString(){
        return "trolley_" + id;
    }
}
