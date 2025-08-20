package com.example.uniproject;
import java.util.HashMap;
import java.util.Map;

public final class TimeTermLabels {
    public static String name(int id) {
        switch (id) {
            case 1: return "Before breakfast";
            case 2: return "At breakfast";
            case 3: return "After breakfast";
            case 4: return "Before lunch";
            case 5: return "At lunch";
            case 6: return "After lunch";
            case 7: return "Before dinner";
            case 8: return "At dinner";
            case 9: return "After dinner";
            default: return "Unknown";
        }
    }
    private TimeTermLabels() {}
}