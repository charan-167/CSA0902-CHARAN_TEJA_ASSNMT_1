/**
 * Task 10: Enforce Encapsulation through Packages and Access Modifiers
 * Demonstrates:
 * 1. Data hiding with `private` fields and guarded public getters/setters.
 * 2. Setter validation rejecting invalid or negative inputs.
 * 3. Access levels (private, package-private, protected, public).
 * 4. Wrapper classes (Integer, Double), Autoboxing, and Unboxing.
 * 5. The dangerous `==` vs `.equals()` trap with Object wrappers.
 */
public class EncapsulationDemo {

    // Encapsulated Domain Model
    static class ProtectedParkingRecord {
        // Data Hiding: Private fields cannot be directly modified from outside
        private String regNo;
        private int slotNumber;
        private int durationMinutes;
        private double feePaid;

        public ProtectedParkingRecord(String regNo, int slotNumber) {
            setRegNo(regNo);
            setSlotNumber(slotNumber);
            this.durationMinutes = 0;
            this.feePaid = 0.0;
        }

        // Getter for regNo
        public String getRegNo() {
            return regNo;
        }

        // Setter with defensive validation
        public void setRegNo(String regNo) {
            if (regNo == null || regNo.trim().isEmpty()) {
                throw new IllegalArgumentException("Registration number cannot be null or blank!");
            }
            this.regNo = regNo.trim().toUpperCase();
        }

        public int getSlotNumber() {
            return slotNumber;
        }

        // Setter guarding physical slot bounds
        public void setSlotNumber(int slotNumber) {
            if (slotNumber <= 0 || slotNumber > 500) {
                throw new IllegalArgumentException("Invalid slot number: " + slotNumber + ". Must be between 1 and 500.");
            }
            this.slotNumber = slotNumber;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        // Guard against negative time tampering
        public void setDurationMinutes(int durationMinutes) {
            if (durationMinutes < 0) {
                System.out.println("  [Validation Error] Negative duration (" + durationMinutes + " mins) rejected! Value unchanged.");
                return;
            }
            this.durationMinutes = durationMinutes;
        }

        public double getFeePaid() {
            return feePaid;
        }

        public void setFeePaid(double feePaid) {
            if (feePaid < 0.0) {
                System.out.println("  [Validation Error] Negative fee payment (Rs " + feePaid + ") rejected! Value unchanged.");
                return;
            }
            this.feePaid = feePaid;
        }

        @Override
        public String toString() {
            return "Record [" + regNo + ", Slot: " + slotNumber + ", Duration: " + durationMinutes + " min, Paid: Rs " + feePaid + "]";
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Task 10: Encapsulation and Wrapper Classes Demo ===\n");

        System.out.println("1. Defensive Setter Validation in Action:");
        ProtectedParkingRecord record = new ProtectedParkingRecord("tn01aa1234", 15);
        System.out.println("   Initial State: " + record);

        // Attempting to set illegal values:
        System.out.println("   Attempting to inject negative duration (-45 minutes):");
        record.setDurationMinutes(-45);

        System.out.println("   Attempting to inject negative fee (-250.0):");
        record.setFeePaid(-250.0);

        System.out.println("   State remains protected: " + record);

        // Setting legal values:
        record.setDurationMinutes(120);
        record.setFeePaid(60.0);
        System.out.println("   Updated with legal values: " + record + "\n");

        System.out.println("2. Wrapper Classes, Autoboxing & Unboxing:");
        int primitiveMinutes = 90;
        Integer boxedMinutes = primitiveMinutes; // Autoboxing: primitive int -> Integer object
        int unboxedMinutes = boxedMinutes;      // Auto-unboxing: Integer object -> primitive int
        System.out.println("   Primitive: " + primitiveMinutes + ", Boxed Integer: " + boxedMinutes + ", Unboxed: " + unboxedMinutes);
        System.out.println();

        System.out.println("3. The Dangerous `==` vs `.equals()` Wrapper Trap:");
        // Values within Byte Cache (-128 to 127) reuse cached objects
        Integer a1 = 100;
        Integer a2 = 100;
        System.out.println("   a1 = 100, a2 = 100");
        System.out.println("   a1 == a2:       " + (a1 == a2) + " (Cached in Integer pool)");
        System.out.println("   a1.equals(a2):  " + a1.equals(a2));

        // Values OUTSIDE Byte Cache (> 127) allocate new heap objects!
        Integer b1 = 200;
        Integer b2 = 200;
        System.out.println("\n   b1 = 200, b2 = 200");
        System.out.println("   b1 == b2:       " + (b1 == b2) + " (DANGER: False! Different Heap addresses!)");
        System.out.println("   b1.equals(b2):  " + b1.equals(b2) + " (CORRECT: Always use .equals() for objects!)");
    }
}

