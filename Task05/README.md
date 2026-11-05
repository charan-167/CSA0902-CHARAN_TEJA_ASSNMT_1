# Task 05: Apply static Members and Object Life Cycle

## 1. Objective
Analyze and demonstrate:
- The role and memory allocation of `static` class members versus instance members.
- Why ticket identification counters must be declared `static` across the smart-parking facility.
- The complete Java Object Life Cycle: instantiating via `new`, active reachable reference state, dereferencing, unreachability, and JVM Garbage Collection eligibility.
- Java's Pass-by-Value mechanism when passing object references to methods.

---

## 2. Static Members vs. Instance Members

| Aspect | `static` Member | Instance Member |
|---|---|---|
| **Memory Allocation** | Allocated once per class in **Metaspace / Method Area** when the class is loaded by JVM ClassLoader. | Allocated per object in **Heap memory** whenever `new` is invoked. |
| **Copies in Memory** | Exactly **one shared copy** regardless of how many objects are instantiated (or even if 0 objects exist). | **One distinct copy** per instantiated object. |
| **Access Syntax** | Invoked directly using class name (e.g., `CampusTicket.getNextAvailableId()`). | Invoked using object reference variable (e.g., `t1.getTicketId()`). |
| **`this` Keyword** | Cannot access `this` or instance members directly from static contexts. | Has full access to `this`, instance fields, and static fields. |
| **Use Case in System** | Global ticket counter (`globalSequenceCounter`), total revenue aggregator (`totalRevenueCollected`). | Specific ticket number (`ticketId`), vehicle registration (`vehicleRegNo`), fee paid (`feePaid`). |

---

## 3. Why the Ticket Counter Must Be `static`

If `ticketCounter` were declared as an **instance variable**:
```java
// ANTI-PATTERN:
public class ParkingTicket {
    private int ticketCounter = 1000; // Resets for every new instance!
    public ParkingTicket(...) {
        this.ticketId = ++ticketCounter; // Every ticket would get ID: 1001!
    }
}
```
- Every new `ParkingTicket` object allocated in heap would get its own separate variable initialized to 1000.
- Result: **Every single vehicle ticket issued across the entire campus would receive Ticket #1001!**
- By declaring `private static int globalSequenceCounter = 1000;`, all instances share the single memory cell in Metaspace. Incrementing it produces a strictly increasing, monotonic sequence (1001, 1002, 1003...).

---

## 4. Object Life Cycle & Garbage Collection (GC)

### 4.1 Phases of an Object's Life Cycle
1. **Class Loading**: `CampusTicket.class` bytecode loaded into Metaspace; static variables initialized.
2. **Instantiation & Initialization**: `new CampusTicket(...)` allocates Heap memory, zeros memory, calls constructor, and returns reference.
3. **Active Reachability**: The object is referenced by active roots (e.g., local stack variable `t1`, collection in `ParkingFacility`).
4. **Dereferencing / Unreachability**:
   - Explicit nullification: `t3 = null;`
   - Scope exit: Method returns, stack frame pops, local references vanish.
   - Slot release: `tickets[slotIndex] = null;`
5. **Garbage Collection (GC)**: The JVM GC (e.g., G1GC / ZGC) traces reachability from GC Roots. Unreachable objects are marked and swept, returning their memory to the Heap free list.

---

## 5. Pass-by-Value Mechanics in Java

Java is **strictly pass-by-value**:
- For primitive types: The actual bit-value is copied into the method parameter.
- For object reference variables: **The value of the reference (the 64-bit memory address pointing to the Heap object) is copied by value.**

### Demonstration:
```java
public static void processAndModify(CampusTicket ticket) {
    ticket.settlePayment(50.0);           // 1. Mutates object in Heap (Visible to caller!)
    ticket = new CampusTicket("SHADOW"); // 2. Rebinds local parameter only (Caller unaffected!)
}
```
- Mutating internal state through the copied reference modifies the underlying heap object shared by caller and callee.
- Reassigning the parameter variable `ticket = ...` merely changes which heap address the local parameter pointer holds inside that method frame. The caller's reference variable (`t1`) remains pointing to the original object.

---

## 6. Code Demonstration & Output

### Source File
- [`StaticLifecycleDemo.java`](file:///Task05/StaticLifecycleDemo.java)

### Compilation and Execution
```bash
cd Task05
javac StaticLifecycleDemo.java
java StaticLifecycleDemo
```

### Expected Output
```text
=== Task 05: static Members and Object Life Cycle Demo ===

1. Static Inspection prior to object creation:
   Next Ticket ID will be: 1001
   Total Revenue so far: Rs 0.0

2. Object Creation & Static Counter Progression:
  [Lifecycle: Created] Ticket #1001 for TN01AA1111
  [Lifecycle: Created] Ticket #1002 for TN02BB2222
  [Lifecycle: Created] Ticket #1003 for TN03CC3333
   t1 ID: 1001
   t2 ID: 1002
   t3 ID: 1003
   Next Ticket ID is now: 1004

3. Passing Object References to Methods (Pass-by-Value):
   Before method call: Ticket #1001 (TN01AA1111) - Paid: Rs 0.0
  [Lifecycle: Created] Ticket #1004 for SHADOW_VEHICLE
   After method call: Ticket #1001 (TN01AA1111) - Paid: Rs 50.0
   (Notice payment was settled to 50.0, but reference was NOT replaced with SHADOW_VEHICLE)

4. Settle payments and query static revenue aggregator:
   Total Campus Revenue Collected: Rs 80.0

5. Object Life Cycle & Garbage Collection Eligibility:
   t3 is currently reachable: Ticket #1003 (TN03CC3333) - Paid: Rs 0.0
   t3 has been assigned to null.
   The Ticket #1003 object in Heap is now unreachable and eligible for Garbage Collection.
   System.gc() invoked. Memory will be reclaimed autonomously by JVM.
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Can a `static` method access instance variables or use `this`?**  
   **A:** No. A `static` method belongs to the class itself and can be invoked when no instances exist in memory. It has no implicit `this` reference and cannot access instance variables directly without an explicit object reference.

2. **Q: When does an object in Java become eligible for Garbage Collection?**  
   **A:** An object becomes eligible for garbage collection when there are no live references pointing to it from any GC Root (such as active stack frames, static references, or JNI pointers).
