package com.example.tenagasmart;

public class BillCalculator {
    public static double calculateTotalCharges(double units) {
        double charges = 0;

        if (units <= 200) {
            charges = units * 0.218; // 21.8 sen [cite: 21]
        } else if (units <= 300) {
            charges = (200 * 0.218) + ((units - 200) * 0.334); // Next 100 kWh [cite: 21]
        } else if (units <= 600) {
            charges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516); // Next 300 kWh [cite: 21]
        } else {
            charges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546); // Next 300 kWh onwards [cite: 21]
        }
        return charges;
    }
}
