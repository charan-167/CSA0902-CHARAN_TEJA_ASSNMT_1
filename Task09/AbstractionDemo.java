/**
 * Task 09: Introduce Abstraction
 * Demonstrates:
 * 1. Abstract class `Vehicle` with concrete methods and abstract `ratePerHour()`.
 * 2. Interface `Chargeable` declaring capability-based contracts.
 * 3. Java 8+ Interface features: `default` methods and `static` utility methods.
 * 4. Multiple interface implementation and the Diamond Problem prevention.
 */
public class AbstractionDemo {

    // Capability Interface 1: Chargeable
    interface Chargeable {
        // Constant (public static final by default)
        double BASE_RATE_PER_KWH = 12.0;

        // Abstract method: implementing classes must provide body
        double chargingFee(int kWh);

        // Java 8+ Default Method: Provides backward-compatible default implementation
        default void logChargingSession(String regNo, int kWh) {
            System.out.println("  [Chargeable Log] Vehicle " + regNo + " consumed " + kWh + " kWh at Rs " + BASE_RATE_PER_KWH + "/kWh.");
        }

        // Java 8+ Static Method: Utility tied to interface namespace
        static double calculateEstimatedCost(int kWh) {
            return kWh * BASE_RATE_PER_KWH;
        }
    }

    // Capability Interface 2: Trackable
    interface Trackable {
        default void trackLocation(String regNo) {
            System.out.println("  [Trackable Log] Vehicle " + regNo + " RFID sensor pinged at Campus Gate 1.");
        }
    }

    // Abstract Class: Partial abstraction containing state and common logic
    abstract static class AbstractVehicle {
        private final String regNo;

        // Constructor in abstract class: cannot be called via `new AbstractVehicle(...)`,
        // but is invoked by subclass constructors via `super(...)`
        public AbstractVehicle(String regNo) {
            this.regNo = regNo;
        }

        public String getRegNo() { return regNo; }

        // Abstract method: forces subclasses to provide specific pricing
        public abstract double ratePerHour();

        // Concrete template method: common fee logic for all vehicles
        public double calculateParkingFee(int minutes) {
            if (minutes <= 0) return 0.0;
            int hours = (minutes + 59) / 60;
            return hours * ratePerHour();
        }
    }

    // Concrete Subclass 1: Conventional Car
    static class GasolineCar extends AbstractVehicle {
        public GasolineCar(String regNo) {
            super(regNo);
        }

        @Override
        public double ratePerHour() {
            return 30.0;
        }
    }

    // Concrete Subclass 2: EV implements multiple interfaces (Chargeable AND Trackable)
    static class ElectricSedan extends AbstractVehicle implements Chargeable, Trackable {
        public ElectricSedan(String regNo) {
            super(regNo);
        }

        @Override
        public double ratePerHour() {
            return 30.0;
        }

        @Override
        public double chargingFee(int kWh) {
            return kWh * BASE_RATE_PER_KWH;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 09: Abstraction (Abstract Classes & Interfaces) Demo ===\n");

        System.out.println("1. Static Interface Method Call (without any instance):");
        System.out.println("   Estimated cost for 15 kWh: Rs " + Chargeable.calculateEstimatedCost(15) + "\n");

        System.out.println("2. Concrete Subclass of Abstract Class (GasolineCar):");
        GasolineCar car = new GasolineCar("TN01AA5555");
        System.out.println("   Car RegNo: " + car.getRegNo());
        System.out.println("   Parking Fee for 90 mins: Rs " + car.calculateParkingFee(90) + "\n");

        System.out.println("3. Subclass with Multiple Interface Implementations (ElectricSedan):");
        ElectricSedan ev = new ElectricSedan("TN02EV9999");
        System.out.println("   EV RegNo: " + ev.getRegNo());
        System.out.println("   Parking Fee for 90 mins: Rs " + ev.calculateParkingFee(90));
        System.out.println("   Charging Fee for 20 kWh: Rs " + ev.chargingFee(20));

        // Calling Default methods from both interfaces
        ev.logChargingSession(ev.getRegNo(), 20);
        ev.trackLocation(ev.getRegNo());
        System.out.println();

        System.out.println("4. Polymorphic Interface Reference:");
        Chargeable chargerPort = ev; // Upcasting to interface type
        System.out.println("   Through Chargeable reference: Fee for 10 kWh = Rs " + chargerPort.chargingFee(10));
    }
}

