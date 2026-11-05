/**
 * Task 05: Apply static Members and Object Life Cycle
 * Demonstrates:
 * 1. static variable (shared sequential ticket counter) vs instance variables.
 * 2. static method for facility-wide inquiries.
 * 3. Object life cycle: creation, reference passing, dereferencing, and GC eligibility.
 * 4. Pass-by-value semantics of object references in Java.
 */
public class StaticLifecycleDemo {

    static class CampusTicket {
        // STATIC MEMBER: Shared by all instances of CampusTicket in Metaspace/Method Area
        private static int globalSequenceCounter = 1000;
        private static double totalRevenueCollected = 0.0;

        // INSTANCE MEMBERS: Unique per object allocated in Heap
        private final int ticketId;
        private final String vehicleRegNo;
        private double feePaid;

        public CampusTicket(String vehicleRegNo) {
            // Increment the shared class-level static counter
            this.ticketId = ++globalSequenceCounter;
            this.vehicleRegNo = vehicleRegNo;
            this.feePaid = 0.0;
            System.out.println("  [Lifecycle: Created] Ticket #" + ticketId + " for " + vehicleRegNo);
        }

        public void settlePayment(double amount) {
            this.feePaid = amount;
            totalRevenueCollected += amount; // Updates static revenue counter
        }

        // STATIC METHOD: Can be called without creating any ticket instance
        public static int getNextAvailableId() {
            return globalSequenceCounter + 1;
        }

        public static double getTotalRevenue() {
            return totalRevenueCollected;
        }

        public int getTicketId() { return ticketId; }
        public String getVehicleRegNo() { return vehicleRegNo; }
        public double getFeePaid() { return feePaid; }

        @Override
        public String toString() {
            return "Ticket #" + ticketId + " (" + vehicleRegNo + ") - Paid: Rs " + feePaid;
        }
    }

    // Demonstrates Pass-by-Value with Object References
    public static void processAndModify(CampusTicket ticket) {
        // Mutating the object's internal state affects the caller's object in Heap
        ticket.settlePayment(50.0);

        // Reassigning the local parameter reference DOES NOT reassign the caller's reference!
        ticket = new CampusTicket("SHADOW_VEHICLE");
    }

    public static void main(String[] args) {
        System.out.println("=== Task 05: static Members and Object Life Cycle Demo ===\n");

        System.out.println("1. Static Inspection prior to object creation:");
        System.out.println("   Next Ticket ID will be: " + CampusTicket.getNextAvailableId());
        System.out.println("   Total Revenue so far: Rs " + CampusTicket.getTotalRevenue() + "\n");

        System.out.println("2. Object Creation & Static Counter Progression:");
        CampusTicket t1 = new CampusTicket("TN01AA1111");
        CampusTicket t2 = new CampusTicket("TN02BB2222");
        CampusTicket t3 = new CampusTicket("TN03CC3333");
        System.out.println("   t1 ID: " + t1.getTicketId());
        System.out.println("   t2 ID: " + t2.getTicketId());
        System.out.println("   t3 ID: " + t3.getTicketId());
        System.out.println("   Next Ticket ID is now: " + CampusTicket.getNextAvailableId() + "\n");

        System.out.println("3. Passing Object References to Methods (Pass-by-Value):");
        System.out.println("   Before method call: " + t1);
        processAndModify(t1);
        System.out.println("   After method call: " + t1);
        System.out.println("   (Notice payment was settled to 50.0, but reference was NOT replaced with SHADOW_VEHICLE)\n");

        System.out.println("4. Settle payments and query static revenue aggregator:");
        t2.settlePayment(30.0);
        System.out.println("   Total Campus Revenue Collected: Rs " + CampusTicket.getTotalRevenue() + "\n");

        System.out.println("5. Object Life Cycle & Garbage Collection Eligibility:");
        // t3 is currently reachable via reference variable 't3'
        System.out.println("   t3 is currently reachable: " + t3);

        // Dereferencing t3:
        t3 = null;
        System.out.println("   t3 has been assigned to null.");
        System.out.println("   The Ticket #1003 object in Heap is now unreachable and eligible for Garbage Collection.");

        // Requesting JVM GC run (hint only)
        System.gc();
        System.out.println("   System.gc() invoked. Memory will be reclaimed autonomously by JVM.");
    }
}

