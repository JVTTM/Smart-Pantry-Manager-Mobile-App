package com.example.smartpantry;

public class UnitUtil {
    public static String family(String unit) {
        switch (unit) {
            case "g": case "kg": return "mass";
            case "ml": case "l": case "tsp": case "tbsp": case "cup": return "volume";
            default: return "count";
        }
    }

    public static double toBase(double quantity, String unit) {
        switch (unit) {
            case "kg": case "l": return quantity * 1000;
            case "tsp": return quantity * 5;
            case "tbsp": return quantity * 15;
            case "cup": return quantity * 240;
            default: return quantity;
        }
    }
}
