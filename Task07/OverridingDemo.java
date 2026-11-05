import java.util.Objects;

/**
 * Task 07: Override and Specialise Behaviour
 * Demonstrates:
 * 1. Method Overriding using the @Override annotation.
 * 2. Specialized subclass implementations of `ratePerHour()`.
 * 3. The `final` keyword: immutable fields, final methods, and final classes.
 * 4. Overriding java.lang.Object methods: `equals()`, `hashCode()`, and `toString()`.
 */
public class OverridingDemo {

    // Base Class
    static class BaseVehicle {
        private final String regNo; // final variable: immutable once assigned

        public BaseVehicle(String regNo) {
            this.regNo = Objects.requireNonNull(regNo, "Registration number cannot be null");
        }

        public final String getRegNo() { // final method: prevents tampering or overriding in subclasses
            return regNo;
        }

        // Method intended for subclass overriding
        public double ratePerHour() {
            return 20.0;
        }

        // Method calculating fee using overridden ratePerHour()
        public double calculateFee(int minutes) {
            if (minutes <= 0) return 0.0;
            int hours = (minutes + 59) / 60;
            return hours * ratePerHour();
        }

        // Overriding java.lang.Object equals()
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true; // Identity check
            if (obj == null || !(obj instanceof BaseVehicle)) return false; // Null and type check
            BaseVehicle other = (BaseVehicle) obj;
            return this.regNo.equalsIgnoreCase(other.regNo); // Logical equality on regNo
        }

        // Overriding java.lang.Object hashCode() - MUST be consistent with equals()
        @Override
        public int hashCode() {
            return regNo.toUpperCase().hashCode();
        }

        // Overriding java.lang.Object toString()
        @Override
        public String toString() {
            return getClass().getSimpleName() + " [RegNo: " + regNo + ", Rate: Rs " + ratePerHour() + "/hr]";
        }
    }

    // Subclass 1: Bike overrides ratePerHour()
    static class Bike extends BaseVehicle {
        public Bike(String regNo) {
            super(regNo);
        }

        @Override
        public double ratePerHour() {
            return 10.0; // Overridden rate for bikes
        }
    }

    // Subclass 2: Sedan overrides ratePerHour()
    static class Sedan extends BaseVehicle {
        public Sedan(String regNo) {
            super(regNo);
        }

        @Override
        public double ratePerHour() {
            return 30.0; // Overridden rate for sedans
        }
    }

    // Final Class: Cannot be extended (prevents security or structural tampering)
    static final class ParkingReceipt {
        private final String receiptId;
        private final double amount;

        public ParkingReceipt(String receiptId, double amount) {
            this.receiptId = receiptId;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return "RECEIPT#" + receiptId + " - Total Paid: Rs " + amount;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 07: Method Overriding and Object Methods Demo ===\n");

        BaseVehicle v1 = new Bike("TN01AA1111");
        BaseVehicle v2 = new Sedan("TN02BB2222");
        BaseVehicle v3 = new Bike("tn01aa1111"); // Same regNo, different casing

        System.out.println("1. Method Overriding in Action (Dynamic dispatch):");
        System.out.println("   v1 (Bike) toString():   " + v1);
        System.out.println("   v2 (Sedan) toString():  " + v2);
        System.out.println("   v1 120-min fee: Rs " + v1.calculateFee(120)); // 2 hrs * 10 = Rs 20
        System.out.println("   v2 120-min fee: Rs " + v2.calculateFee(120)); // 2 hrs * 30 = Rs 60
        System.out.println();

        System.out.println("2. Object Equality: equals() vs ==");
        System.out.println("   v1 == v3:       " + (v1 == v3) + " (Different heap memory references)");
        System.out.println("   v1.equals(v3):  " + v1.equals(v3) + " (Logical equality on regNo)");
        System.out.println("   v1.equals(v2):  " + v1.equals(v2) + " (Different regNos)");
        System.out.println();

        System.out.println("3. hashCode() Consistency Contract:");
        System.out.println("   v1 hashCode(): " + v1.hashCode());
        System.out.println("   v3 hashCode(): " + v3.hashCode());
        System.out.println("   v1.hashCode() == v3.hashCode(): " + (v1.hashCode() == v3.hashCode()));
        System.out.println();

        System.out.println("4. Final Class Demonstration:");
        ParkingReceipt receipt = new ParkingReceipt("RCP-9901", 60.0);
        System.out.println("   " + receipt);
    }
}

