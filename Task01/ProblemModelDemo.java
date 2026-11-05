/**
 * Task 01: Understand the Problem and Identify the Objects
 * Demonstrates Object-Oriented Domain Modeling for Campus Smart-Parking System
 * vs Fragile Parallel Arrays.
 */
public class ProblemModelDemo {

    // Domain Entity: User
    static class User {
        private final String userId;
        private final String name;
        private final String userType; // "Student", "Faculty", "Visitor"
        private final boolean hasMonthlyPass;

        public User(String userId, String name, String userType, boolean hasMonthlyPass) {
            this.userId = userId;
            this.name = name;
            this.userType = userType;
            this.hasMonthlyPass = hasMonthlyPass;
        }

        public String getUserId() { return userId; }
        public String getName() { return name; }
        public String getUserType() { return userType; }
        public boolean hasMonthlyPass() { return hasMonthlyPass; }

        @Override
        public String toString() {
            return userType + " [" + name + " (ID: " + userId + "), Pass: " + hasMonthlyPass + "]";
        }
    }

    // Domain Entity: Vehicle
    static class Vehicle {
        private final String regNo;
        private final String vehicleType; // "TwoWheeler", "Car", "ElectricCar"
        private final User owner;

        public Vehicle(String regNo, String vehicleType, User owner) {
            this.regNo = regNo;
            this.vehicleType = vehicleType;
            this.owner = owner;
        }

        public String getRegNo() { return regNo; }
        public String getVehicleType() { return vehicleType; }
        public User getOwner() { return owner; }

        @Override
        public String toString() {
            return vehicleType + " (" + regNo + ") owned by " + owner.getName();
        }
    }

    // Domain Entity: ParkingSlot
    static class ParkingSlot {
        private final int floorNumber;
        private final int slotNumber;
        private boolean occupied;
        private Vehicle parkedVehicle;

        public ParkingSlot(int floorNumber, int slotNumber) {
            this.floorNumber = floorNumber;
            this.slotNumber = slotNumber;
            this.occupied = false;
            this.parkedVehicle = null;
        }

        public boolean isOccupied() { return occupied; }

        public void assignVehicle(Vehicle vehicle) {
            this.parkedVehicle = vehicle;
            this.occupied = true;
        }

        public void vacateSlot() {
            this.parkedVehicle = null;
            this.occupied = false;
        }

        public int getFloorNumber() { return floorNumber; }
        public int getSlotNumber() { return slotNumber; }
        public Vehicle getParkedVehicle() { return parkedVehicle; }

        @Override
        public String toString() {
            return "Floor " + floorNumber + ", Slot " + slotNumber + " [" + (occupied ? "OCCUPIED by " + parkedVehicle.getRegNo() : "FREE") + "]";
        }
    }

    // Domain Entity: ParkingTicket
    static class ParkingTicket {
        private static int counter = 1001;
        private final int ticketId;
        private final Vehicle vehicle;
        private final ParkingSlot slot;
        private final long entryTimeMinutes;

        public ParkingTicket(Vehicle vehicle, ParkingSlot slot, long entryTimeMinutes) {
            this.ticketId = counter++;
            this.vehicle = vehicle;
            this.slot = slot;
            this.entryTimeMinutes = entryTimeMinutes;
        }

        public int getTicketId() { return ticketId; }
        public Vehicle getVehicle() { return vehicle; }
        public ParkingSlot getSlot() { return slot; }
        public long getEntryTimeMinutes() { return entryTimeMinutes; }

        @Override
        public String toString() {
            return "Ticket #" + ticketId + " -> Vehicle: " + vehicle.getRegNo() + " (" + vehicle.getVehicleType() + ")"
                    + " at Floor " + slot.getFloorNumber() + " Slot " + slot.getSlotNumber();
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 01: Object-Oriented Domain Modeling Demo ===");

        // 1. Create Users
        User student = new User("S101", "Charan Teja", "Student", true);
        User visitor = new User("V202", "Alex Kumar", "Visitor", false);

        // 2. Create Vehicles
        Vehicle bike = new Vehicle("AP21AB1234", "TwoWheeler", student);
        Vehicle car = new Vehicle("TN09CD5678", "Car", visitor);

        // 3. Create Slots
        ParkingSlot slot1 = new ParkingSlot(1, 1);
        ParkingSlot slot2 = new ParkingSlot(1, 2);

        // 4. Assign Vehicle to Slot & Generate Ticket
        slot1.assignVehicle(bike);
        ParkingTicket t1 = new ParkingTicket(bike, slot1, 600); // 10:00 AM in minutes

        slot2.assignVehicle(car);
        ParkingTicket t2 = new ParkingTicket(car, slot2, 630); // 10:30 AM in minutes

        // 5. Output generated records
        System.out.println(student);
        System.out.println(visitor);
        System.out.println(slot1);
        System.out.println(slot2);
        System.out.println(t1);
        System.out.println(t2);

        // 6. Demonstrate Release
        slot1.vacateSlot();
        System.out.println("After vacating slot 1: " + slot1);
    }
}

