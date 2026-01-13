package com.example.railwaymanagementapp.util;

import java.util.HashMap;
import java.util.Map;

public class Constants {
    // Station names
    public static final String[] PLACES = {
            "Dhaka", "Chattogram", "Rajshahi", "Khulna",
            "Sylhet", "Barisal", "Rangpur"
    };

    // Seat classes
    public static final String CLASS_A_AC = "Class A (AC)";
    public static final String CLASS_A_NON_AC = "Class A (Non-AC)";
    public static final String CLASS_B = "Class B";
    public static final String CLASS_C = "Class C";

    public static final String[] SEAT_CLASSES = {
            CLASS_A_AC, CLASS_A_NON_AC, CLASS_B, CLASS_C
    };

    // Class prices
    public static final Map<String, Double> CLASS_PRICES = new HashMap<String, Double>() {{
        put(CLASS_A_AC, 1500.0);
        put(CLASS_A_NON_AC, 1200.0);
        put(CLASS_B, 800.0);
        put(CLASS_C, 500.0);
    }};

    // Seat configuration
    public static final String[] SEAT_ROWS = {"A", "B", "C", "D", "E", "F", "G"};
    public static final int SEATS_PER_ROW_CLASS_A = 4;
    public static final int SEATS_PER_ROW_CLASS_B_C = 6;

    // Admin credentials (in production, use Firebase Auth)
    public static final String ADMIN_EMAIL = "admin@railway.com";
    public static final String ADMIN_PASSWORD = "admin123";

    // Currency symbol
    public static final String CURRENCY = "৳";
}
