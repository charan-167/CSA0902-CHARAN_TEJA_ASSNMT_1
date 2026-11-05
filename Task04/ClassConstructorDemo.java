/**
 * Task 04: Design Classes, Objects and Constructors
 * Demonstrates:
 * 1. Default constructor vs Parameterized constructors.
 * 2. Constructor Overloading and constructor chaining using `this(...)`.
 * 3. Field disambiguation with `this.variable`.
 * 4. Heap vs Stack memory allocation principles.
 * 5. Why copy constructor should NOT be used for Parking Tickets (unique identity invariant).
 */
public class ClassConstructorDemo {

    // Vehicle Class demonstrating Constructors & 'this'
    static class Vehicle {
        private final String regNo;
        private final String vehicleType;
        private final String ownerName;

        // 1. Default / No-argument Constructor (provides sensible default values)
        public Vehicle() {
            this("UNKNOWN", "TwoWheeler", "Guest");
            System.out.println("  [Constructor] Default Vehicle constructor invoked (chained via this(...)).");
        }

        // 2. Overloaded Constructor (2 arguments: defaults ownerName to "Campus Visitor")
        public Vehicle(String regNo, String vehicleType) {
            this(regNo, vehicleType, "Campus Visitor"); // Constructor chaining
            System.out.println("  [Constructor] 2-arg Vehicle constructor invoked (chained via this(...)).");
        }

        // 3. Fully Parameterized Constructor
        public Vehicle(String regNo, String vehicleType, String ownerName) {
            // 'this' keyword disambiguates instance variable from parameter
            this.regNo = regNo;
            this.vehicleType = vehicleType;
            this.ownerName = ownerName;
            System.out.println("  [Constructor] Master 3-arg Vehicle constructor executed: " + regNo);
        }

        public String getRegNo() { return regNo; }
        public String getVehicleType() { return vehicleType; }
        public String getOwnerName() { return ownerName; }

        @Override
        public String toString() {
            return "Vehicle [RegNo=" + regNo + ", Type=" + vehicleType + ", Owner=" + ownerName + "]";
        }
    }

    // ParkingTicket Class demonstrating unique identity invariant
    static class ParkingTicket {
        private static int idSequence = 5000;
        private final int ticketNumber;
        private final Vehicle vehicle;
        private final int slotNumber;

        // Parameterized constructor enforces valid creation
        public ParkingTicket(Vehicle vehicle, int slotNumber) {
            this.ticketNumber = ++idSequence;
            this.vehicle = vehicle;
            this.slotNumber = slotNumber;
        }

        // Deliberate design rule: No Copy Constructor provided!
        // If a copy constructor like `public ParkingTicket(ParkingTicket other)` were permitted,
        // it would clone ticketNumber, violating the fundamental business invariant of unique ticketing.

        public int getTicketNumber() { return ticketNumber; }
        public Vehicle getVehicle() { return vehicle; }
        public int getSlotNumber() { return slotNumber; }

        @Override
        public String toString() {
            return "ParkingTicket # " + ticketNumber + " for " + vehicle.getRegNo() + " at Slot " + slotNumber;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 04: Classes, Objects, and Constructors Demo ===\n");

        System.out.println("1. Instantiating via Default Constructor:");
        Vehicle v1 = new Vehicle();
        System.out.println("   v1: " + v1 + "\n");

        System.out.println("2. Instantiating via 2-argument Overloaded Constructor:");
        Vehicle v2 = new Vehicle("AP21AB1234", "Car");
        System.out.println("   v2: " + v2 + "\n");

        System.out.println("3. Instantiating via 3-argument Parameterized Constructor:");
        Vehicle v3 = new Vehicle("TN09CD5678", "ElectricCar", "Dr. Raman");
        System.out.println("   v3: " + v3 + "\n");

        System.out.println("4. Generating Unique Parking Tickets (Heap allocation & Stack references):");
        ParkingTicket t1 = new ParkingTicket(v2, 101);
        ParkingTicket t2 = new ParkingTicket(v3, 102);
        System.out.println("   " + t1);
        System.out.println("   " + t2);
        System.out.println("   Notice unique ticket numbers: " + t1.getTicketNumber() + " vs " + t2.getTicketNumber());

        System.out.println("\n5. Stack vs Heap Memory Demonstration:");
        // Reference variables v1, v2, v3, t1, t2 live in main()'s Stack frame.
        // The actual objects with their string fields reside dynamically in Heap memory.
        Vehicle refV2 = v2; // Copies 64-bit reference address from stack, not the object!
        System.out.println("   refV2 == v2: " + (refV2 == v2) + " (Both reference variables point to the identical Heap object)");
    }
}

