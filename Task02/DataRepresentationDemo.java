/**
 * Task 02: Choose the Data Representation
 * Demonstrates:
 * 1. Primitive vs Reference data types.
 * 2. Jagged 2D array representation for parking floors with variable capacities.
 * 3. Type casting, integer truncation pitfalls, and safe ceiling arithmetic.
 */
public class DataRepresentationDemo {

    public static void main(String[] args) {
        System.out.println("=== Task 02: Data Representation and Arithmetic Demo ===\n");

        // 1. Primitive and Reference Types
        int floorNumber = 1;                         // Primitive: 32-bit signed integer
        int slotNumber = 3;                          // Primitive: 32-bit signed integer
        long entryTimestampMs = 1714650000000L;      // Primitive: 64-bit epoch timestamp
        int durationMinutes = 130;                   // Primitive: elapsed time
        double hourlyRate = 30.0;                    // Primitive: double-precision floating point
        String regNo = "AP21AB1234";                 // Reference: points to String object in Heap

        System.out.println("Data Types & Values:");
        System.out.println("  Floor (int): " + floorNumber);
        System.out.println("  Slot (int): " + slotNumber);
        System.out.println("  Entry Time (long): " + entryTimestampMs + " ms");
        System.out.println("  Duration (int): " + durationMinutes + " minutes");
        System.out.println("  Rate (double): Rs " + hourlyRate);
        System.out.println("  Vehicle RegNo (String): " + regNo);
        System.out.println();

        // 2. Jagged Array Representation: Floors with different slot capacities
        // Floor 0: Ground level (3 slots - VIP/Handicap)
        // Floor 1: Level 1 (5 slots)
        // Floor 2: Level 2 (2 slots)
        int[] slotsPerFloor = { 3, 5, 2 };
        String[][] parkingGrid = new String[slotsPerFloor.length][];

        for (int f = 0; f < slotsPerFloor.length; f++) {
            parkingGrid[f] = new String[slotsPerFloor[f]];
        }

        // Park sample vehicles
        parkingGrid[0][0] = "AP21AB1234";
        parkingGrid[0][1] = "TN09CD5678";
        parkingGrid[1][0] = "KA05EF9999";

        System.out.println("Jagged Array Layout (Floors with Variable Capacities):");
        for (int f = 0; f < parkingGrid.length; f++) {
            System.out.print("  Floor " + f + " (" + parkingGrid[f].length + " slots): [ ");
            for (int s = 0; s < parkingGrid[f].length; s++) {
                String status = (parkingGrid[f][s] == null) ? "FREE" : parkingGrid[f][s];
                System.out.print(status + (s < parkingGrid[f].length - 1 ? " | " : " "));
            }
            System.out.println("]");
        }
        System.out.println();

        // 3. Type Casting, Truncation Pitfall, and Ceiling Division
        System.out.println("Time Calculation & Truncation Pitfalls:");
        int testMinutes = 130;

        // Truncation error using pure integer division
        int truncatedHours = testMinutes / 60; // 130 / 60 = 2 (10 minutes lost!)
        double underchargedFee = truncatedHours * hourlyRate;

        // Safe integer ceiling formula: (minutes + 59) / 60
        int ceilingHoursInt = (testMinutes + 59) / 60; // (130 + 59) / 60 = 189 / 60 = 3
        double correctFeeInt = ceilingHoursInt * hourlyRate;

        // Using floating point conversion and Math.ceil()
        int ceilingHoursMath = (int) Math.ceil((double) testMinutes / 60.0);
        double correctFeeMath = ceilingHoursMath * hourlyRate;

        System.out.println("  Test Duration: " + testMinutes + " minutes");
        System.out.println("  1. Truncated integer division (testMinutes / 60): " + truncatedHours + " hrs -> Rs " + underchargedFee + " (ERROR: Undercharged!)");
        System.out.println("  2. Safe integer ceiling ((testMinutes + 59) / 60): " + ceilingHoursInt + " hrs -> Rs " + correctFeeInt + " (CORRECT)");
        System.out.println("  3. Math.ceil((double) testMinutes / 60.0): " + ceilingHoursMath + " hrs -> Rs " + correctFeeMath + " (CORRECT)");
    }
}

