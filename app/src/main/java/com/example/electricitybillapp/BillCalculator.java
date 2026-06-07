package com.example.electricitybillapp;

public class BillCalculator {

    //calculate total charges based on rates
    public static double calculateTotalCharges(int units) {
        double total = 0.0;

        if(units <= 200) {
            //first 200 kwh at 21.8 sen
            total = units * 0.218;
        } else if (units <= 300) {
            total = 200 * 0.218;

            //next 100 kwh at 33.4 sen
            total += (units - 200) * 0.334;
        } else if (units <= 600) {
            //first
            total = 200 * 0.218;

            //next 33.4 sen
            total += 100 * 0.334;

            //next 300 at 51.6 sen
            total += (units - 300) * 0.516;
        } else {
            //first 200 at 21.8 sen
            total = 200 * 0.218;

            //next 100 at 33.4 sen
            total += 100 * 0.334;

            //next 300 at 51.6 sen
            total += 300 * 0.516;

            //above 600 at 54.6 sen
            total += (units - 600) * 0.546;
        }

        return total;
    }

    //calculate final cost after rebate
    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double rebateAmount = totalCharges * (rebatePercent / 100);
        return totalCharges - rebateAmount;
    }
}
