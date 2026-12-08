package day12.set1.policy;

import java.util.Locale;

public class InsuranceApp {

    public static void main(String[] args) {
        Policy[] policies = {
                new MotorPolicy("POL-1001", "Asha Menon", PolicyStatus.ACTIVE, 6000, 1, 1200),
                new MotorPolicy("POL-1002", "Rahul Verma", PolicyStatus.ACTIVE, 5000, 4, 998),
                new HealthPolicy("POL-1003", "Neha Gupta", PolicyStatus.ACTIVE, 8500, 52, 4),
                new HealthPolicy("POL-1004", "Vikram Rao", PolicyStatus.DRAFT, 7000, 34, 2),
                new TravelPolicy("POL-1005", "Sara Khan", PolicyStatus.ACTIVE, 450, 12, 2, "ASIA"),
                new TravelPolicy("POL-1006", "Imran Ali", PolicyStatus.LAPSED, 500, 8, 1, "WORLD"),
                new HomePolicy("POL-1007", "Priya Nair", PolicyStatus.ACTIVE, 6500000, 1.2),
                new HomePolicy("POL-1008", "Deepak Joshi", PolicyStatus.CANCELLED, 4200000, 0.9)
        };

        System.out.println("DAY 12 SET 1 - INSURANCE POLICY HIERARCHY");
        System.out.println("Runtime polymorphism: one loop, many premium formulas");
        System.out.printf(Locale.US, "%-9s %-9s %-11s %-18s %12s%n",
                "POLICY", "STATUS", "PRODUCT", "HOLDER", "PREMIUM");
        System.out.println("-".repeat(64));

        double portfolioTotal = 0;
        for (Policy policy : policies) {
            System.out.println(policy);
            portfolioTotal += policy.calculatePremium();
        }
        System.out.printf(Locale.US, "%-52s %12.2f%n", "Portfolio total", portfolioTotal);

        System.out.println();
        System.out.println("Monthly premium collection by region (2D array, months Jan-Jun)");
        String[] regions = {"North", "South", "East", "West"};
        double[][] monthly = {
                {12000, 13500, 11800, 14200, 15000, 13800},
                {9800, 10100, 9600, 11000, 11500, 10800},
                {15200, 14800, 16050, 15500, 14900, 16200},
                {7600, 8100, 7900, 8300, 8750, 8200}
        };
        System.out.printf(Locale.US, "%-8s %10s%n", "REGION", "TOTAL");
        double grandTotal = 0;
        for (int r = 0; r < monthly.length; r++) {
            double rowTotal = 0;
            for (int c = 0; c < monthly[r].length; c++) {
                rowTotal += monthly[r][c];
            }
            grandTotal += rowTotal;
            System.out.printf(Locale.US, "%-8s %10.2f%n", regions[r], rowTotal);
        }
        System.out.printf(Locale.US, "%-8s %10.2f%n", "ALL", grandTotal);

        System.out.println();
        System.out.println("Branch collection (jagged array: branches differ per region)");
        double[][] branches = {
                {3200, 2800, 4100},
                {5100, 4700},
                {2600, 3000, 2400, 3500},
                {6000}
        };
        double jaggedTotal = 0;
        for (int r = 0; r < branches.length; r++) {
            double regionTotal = 0;
            for (double branch : branches[r]) {
                regionTotal += branch;
            }
            jaggedTotal += regionTotal;
            System.out.printf(Locale.US, "%-8s %d branches -> %10.2f%n",
                    regions[r], branches[r].length, regionTotal);
        }
        System.out.printf(Locale.US, "%-8s %10.2f%n", "ALL", jaggedTotal);

        System.out.println();
        System.out.println("OCP: HomePolicy was added as a new subclass; no existing class changed.");
        System.out.println("The single loop over Policy[] needed no edit to price Home policies.");
    }
}
