/**
 * Task 06: Design the Inheritance Hierarchy
 * Demonstrates:
 * 1. Superclass `Vehicle` and Subclasses `TwoWheeler`, `Car`, and `ElectricCar`.
 * 2. Hierarchical and Multilevel inheritance models.
 * 3. Constructor chaining execution trace using `super(...)`.
 * 4. Specialization of attributes across the hierarchy.
 */
public class InheritanceDemo {

    // Base Superclass
    static class Vehicle {
        private final String regNo;
        private final String model;

        public Vehicle(String regNo, String model) {
            System.out.println("  [Step 1 - Vehicle Constructor] Initializing Vehicle: " + regNo + ", model: " + model);
            this.regNo = regNo;
            this.model = model;
        }

        public String getRegNo() { return regNo; }
        public String getModel() { return model; }

        public double ratePerHour() {
            return 20.0; // Base default rate
        }

        @Override
        public String toString() {
            return "Vehicle [" + regNo + ", Model: " + model + ", Rate: Rs " + ratePerHour() + "/hr]";
        }
    }

    // Subclass 1: TwoWheeler (Hierarchical Inheritance from Vehicle)
    static class TwoWheeler extends Vehicle {
        private final boolean hasHelmetStorage;

        public TwoWheeler(String regNo, String model, boolean hasHelmetStorage) {
            super(regNo, model); // Invokes Vehicle constructor
            System.out.println("  [Step 2 - TwoWheeler Constructor] Initializing TwoWheeler: helmetStorage=" + hasHelmetStorage);
            this.hasHelmetStorage = hasHelmetStorage;
        }

        public boolean hasHelmetStorage() { return hasHelmetStorage; }

        @Override
        public double ratePerHour() {
            return 10.0;
        }
    }

    // Subclass 2: Car (Hierarchical Inheritance from Vehicle)
    static class Car extends Vehicle {
        private final int seatingCapacity;

        public Car(String regNo, String model, int seatingCapacity) {
            super(regNo, model); // Invokes Vehicle constructor
            System.out.println("  [Step 2 - Car Constructor] Initializing Car: seatingCapacity=" + seatingCapacity);
            this.seatingCapacity = seatingCapacity;
        }

        public int getSeatingCapacity() { return seatingCapacity; }

        @Override
        public double ratePerHour() {
            return 30.0;
        }
    }

    // Subclass 3: ElectricCar (Multilevel Inheritance: Vehicle -> Car -> ElectricCar)
    static class ElectricCar extends Car {
        private final int batteryCapacityKWh;

        public ElectricCar(String regNo, String model, int seatingCapacity, int batteryCapacityKWh) {
            super(regNo, model, seatingCapacity); // Invokes Car constructor (which invokes Vehicle constructor)
            System.out.println("  [Step 3 - ElectricCar Constructor] Initializing ElectricCar: battery=" + batteryCapacityKWh + " kWh");
            this.batteryCapacityKWh = batteryCapacityKWh;
        }

        public int getBatteryCapacityKWh() { return batteryCapacityKWh; }

        @Override
        public double ratePerHour() {
            return 30.0; // Standard car parking rate
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 06: Inheritance Hierarchy and Constructor Chaining Demo ===\n");

        System.out.println("1. Instantiating TwoWheeler (Hierarchical Inheritance):");
        TwoWheeler bike = new TwoWheeler("TN01A1111", "Honda Activa", true);
        System.out.println("   Result: " + bike + "\n");

        System.out.println("2. Instantiating Car (Hierarchical Inheritance):");
        Car sedan = new Car("TN02B2222", "Honda City", 5);
        System.out.println("   Result: " + sedan + "\n");

        System.out.println("3. Instantiating ElectricCar (Multilevel Inheritance: Vehicle -> Car -> ElectricCar):");
        ElectricCar ev = new ElectricCar("TN03C3333", "Tata Nexon EV", 5, 40);
        System.out.println("   Result: " + ev + "\n");

        System.out.println("4. Verifying Subclass Relationships with instanceof:");
        System.out.println("   ev instanceof ElectricCar: " + (ev instanceof ElectricCar));
        System.out.println("   ev instanceof Car:         " + (ev instanceof Car));
        System.out.println("   ev instanceof Vehicle:     " + (ev instanceof Vehicle));
        System.out.println("   ev instanceof Object:      " + (ev instanceof Object));
    }
}

