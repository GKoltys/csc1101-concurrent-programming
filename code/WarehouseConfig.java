package code;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class WarehouseConfig {
    
    public final long tickDurationMS;
    public final long dayDurationTicks;

    public final int sectionCapacity;

    public final int numStockers;
    public final int numPickers;

    public final int numTrolleys;

    public final double deliveryProbability;

    public final int dailyPickAttempts;

    public final int breakIntervalMin;
    public final int breakIntervalMax;
    public final int breakDuration;

    // Using java.util.Properties as a handy way to handle configurations
    // https://docs.oracle.com/javase/8/docs/api/java/util/Properties.html
    public WarehouseConfig(String configFilePath){
        Properties properties = new Properties();

        try (FileInputStream fis = new FileInputStream(configFilePath)){
            properties.load(fis);
            System.out.println("Config loaded from " + configFilePath);
        } catch (IOException e){
            System.out.println("Could not load config file, using defaults." + e.getMessage() + "\n");
        }

        tickDurationMS = getLong(properties, "tickDurationMs", 100);
        dayDurationTicks = getInt(properties, "dayDurationTicks", 1000);
        sectionCapacity = getInt(properties, "sectionCapacity", 10);
        numStockers = getInt(properties, "numStockers", 1);
        numPickers = getInt(properties, "numPickers", 5);
        
        int defualtTrolleys = (int) Math.floor((numStockers + numPickers) / 2);
        numTrolleys = getInt(properties, "numTrolleys", defualtTrolleys);

        deliveryProbability = getDouble(properties, "deliveryProbability", 0.01);
        dailyPickAttempts = getInt(properties, "dailyPickAttempts", 100);
        breakIntervalMin = getInt(properties, "breakIntervalMin", 200);
        breakIntervalMax = getInt(properties, "breakIntervalMax", 300);
        breakDuration = getInt(properties, "breakDuration", 150);

        printSummary();
    }

    private int getInt(Properties properties, String key, int defaultValue){
        String val = properties.getProperty(key);
        if (val == null || val.isBlank()) return defaultValue;

        try{
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e){
            System.out.printf("Invalid value for '%s' : '%s', using default %d%n", key, val, defaultValue);
            return defaultValue;
        }
    }

    private long getLong(Properties properties, String key, long defaultValue){
        String val = properties.getProperty(key);

        if (val == null || val.isBlank()) return defaultValue;

        try{
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e){
            System.out.printf("Invalid value for '%s' : '%s', using default %d%n", key, val, defaultValue);
            return defaultValue;
        }
    }

    private double getDouble(Properties properties, String key, double defaultValue){
        String val = properties.getProperty(key);

        if (val == null || val.isBlank()) return defaultValue;

        try{
            return Float.parseFloat(val.trim());
        } catch (NumberFormatException e){
            System.out.printf("Invalid value for '%s' : '%s', using default %d%n", key, val, defaultValue);
            return defaultValue;
        }
    }

    private void printSummary() {
        System.out.println("Warehouse Configurations:\n");
        System.out.printf("tickDuration = %dms%n", tickDurationMS);
        System.out.printf("dayDurationTicks = %d%n", dayDurationTicks);
        System.out.printf("sectionCapacity = %d%n", sectionCapacity);
        System.out.printf("numStockers = %d%n", numStockers);
        System.out.printf("numPickers = %d%n", numPickers);
        System.out.printf("numTrolleys = %d%n", numTrolleys);
        System.out.printf("deliveryProbability = %f%n", deliveryProbability);
        System.out.printf("dailyPickAttempts = %d%n", dailyPickAttempts);
        System.out.printf("breakInterval = %d - %d ticks%n", breakIntervalMin, breakIntervalMax);
        System.out.printf("breakDuration = %d%n%n", breakDuration);
    }
}
