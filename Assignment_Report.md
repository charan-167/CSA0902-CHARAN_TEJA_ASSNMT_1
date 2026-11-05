# CO1 Java Assignment 1: Campus Smart-Parking System
## Comprehensive Technical Design & Laboratory Report

**Course Outcome:** CO1 – Object-Oriented Programming Principles & Java Language Fundamentals  
**Student Name:** K V CHARAN TEJA  
**Register Number:** 192424167  
**GitHub Link:** https://github.com/charan-167/CSA0902-CHARAN_TEJA_ASSNMT_1  
**Java Version:** JDK 8 or later (Tested on OpenJDK 17 LTS)  
**System Architecture:** Object-Oriented Layered Campus Parking Facility

---

## Executive Summary
This report presents the complete architectural design, object-oriented modeling, algorithmic implementation, and empirical verification of the **Campus Smart-Parking System**. Over 12 progressive engineering tasks, the system develops from basic problem formulation and data representation to advanced object-oriented paradigms including constructor overloading, static memory management, inheritance taxonomies, dynamic method dispatch, interface abstraction, encapsulation, and scalable design adaptation.

---

## Table of Tasks
1. [Task 1 – Understand the Problem and Identify the Objects](#task-1--understand-the-problem-and-identify-the-objects)
2. [Task 2 – Choose the Data Representation](#task-2--choose-the-data-representation)
3. [Task 3 – Design the Control Logic](#task-3--design-the-control-logic)
4. [Task 4 – Design Classes, Objects and Constructors](#task-4--design-classes-objects-and-constructors)
5. [Task 5 – Apply static Members and Object Life Cycle](#task-5--apply-static-members-and-object-life-cycle)
6. [Task 6 – Design the Inheritance Hierarchy](#task-6--design-the-inheritance-hierarchy)
7. [Task 7 – Override and Specialise Behaviour](#task-7--override-and-specialise-behaviour)
8. [Task 8 – Apply Polymorphism](#task-8--apply-polymorphism)
9. [Task 9 – Introduce Abstraction](#task-9--introduce-abstraction)
10. [Task 10 – Enforce Encapsulation through Packages and Access Modifiers](#task-10--enforce-encapsulation-through-packages-and-access-modifiers)
11. [Task 11 – Implement, Test and Defend the Design](#task-11--implement-test-and-defend-the-design)
12. [Task 12 – Re-evaluate and Adapt the Design](#task-12--re-evaluate-and-adapt-the-design)

---

## Task 1 – Understand the Problem and Identify the Objects

### 1.1 Problem Context
Campus vehicular traffic requires a robust, automated management system capable of handling multi-level facilities, varied vehicle categories (two-wheelers, conventional cars, electric cars), differing user permissions (students, staff, visitors), accurate duration billing, and reliable slot allocation.

### 1.2 System Inputs and Outputs
- **Inputs:**
  - Vehicle Registration Number (`String`, e.g., `"AP21AB1234"`)
  - Vehicle Category (`TwoWheeler`, `Car`, `ElectricCar`, `EBike`, `DeliveryVan`)
  - User Role (`Student`, `Faculty`, `Visitor`)
  - Monthly Pass Status (`boolean`)
  - Entry Timestamp (`long` / `int`, minutes from midnight or epoch ms)
  - Exit Timestamp (`long` / `int`)
  - Facility Floor Configuration (`int[] slotsPerFloor`)
- **Outputs:**
  - Allocated Floor and Slot Coordinates (`[floor, slot]`)
  - Monotonic Unique Parking Ticket (`ParkingTicket`)
  - Total Stay Duration in Minutes and Billed Hours
  - Itemized Parking & Charging Fee (`double`)
  - Real-time Slot Availability Matrix

### 1.3 Candidate Classes & Single Responsibility Analysis
| Candidate Class | Architectural Responsibility | Key Attributes | Key Methods |
|---|---|---|---|
| `Vehicle` | Represents physical vehicle state and base billing rate. | `regNo`, `model`, `owner` | `getRegNo()`, `ratePerHour()` |
| `User` | Encapsulates campus driver identity and parking pass status. | `userId`, `name`, `userType`, `hasPass` | `hasMonthlyPass()`, `getUserType()` |
| `ParkingSlot` | Represents a single physical bay and its current occupancy. | `floorNumber`, `slotNumber`, `occupied`, `vehicle` | `assignVehicle()`, `vacateSlot()` |
| `ParkingTicket` | Immutable transaction token linking a vehicle to a slot at entry. | `ticketId`, `vehicle`, `slot`, `entryTime` | `getTicketId()`, `getVehicle()` |
| `ParkingFacility` | Orchestrates facility layout, slot searching, and slot releasing. | `slots[][]`, `capacity` | `allocate()`, `release()` |

### 1.4 Business Rules
1. **Slot Exclusivity:** A slot can accommodate at most one vehicle at any instant.
2. **Ticket Monotonicity:** Ticket numbers are generated sequentially and are globally unique.
3. **Mandatory Registration:** Vehicles without a valid registration string cannot enter.
4. **Non-preemptive Allocation:** Occupied slots cannot be reassigned until freed.
5. **Immediate Reusability:** Vacated slots become instantly available for new allocation.
6. **Pass Exemption:** Students and faculty holding active monthly passes pay Rs 0.0 parking fees; visitors pay standard hourly rates.
7. **Ceiling Duration Rule:** Any started hour is charged as a full hour ($130 \text{ mins} \rightarrow 3 \text{ hours}$).

### 1.5 Architecture Evaluation: Objects vs. Parallel Arrays
- **Parallel Arrays:** Storing data in separate arrays (`String[] regNos`, `int[] floors`, `boolean[] occupied`) creates tight coupling. Modifying or sorting one array requires synchronized modification across all arrays, leading to index-corruption bugs.
- **Object-Oriented Model:** Combines state and behavior into cohesive objects. Time complexity for linear scan is $O(N)$ in both, but objects enforce domain invariants, data hiding, and polymorphism.

---

## Task 2 – Choose the Data Representation

### 2.1 Data Type Mapping & Justification
| Data Element | Java Type | Category | Rationale |
|---|---|---|---|
| `floorNumber` | `int` | Primitive | Signed 32-bit integer for floor index. |
| `slotNumber` | `int` | Primitive | Signed 32-bit integer for slot index. |
| `regNo` | `String` | Reference | Alphanumeric string storing license plates. |
| `entryTime` | `long` | Primitive | 64-bit epoch timestamp prevents 32-bit integer overflow. |
| `durationMinutes` | `int` | Primitive | Standard integer storing elapsed parking duration. |
| `fee` | `double` | Primitive | 64-bit floating point accommodating decimal currency values. |
| `isOccupied` | `boolean` | Primitive | 1-bit boolean flag for occupancy state. |

### 2.2 Rectangular vs. Jagged Array Representation
- **Standard 2D Array (`String[F][S_max]`):** Requires every floor to allocate memory equal to the largest floor. If Ground Floor has 3 slots and Floor 1 has 10 slots, 7 slots are wasted on Ground Floor ($O(F \times S_{max})$ memory).
- **Jagged Array (`String[F][]`):** Allocates each row to the exact capacity of that floor:
  ```java
  int[] slotsPerFloor = { 3, 5, 2 };
  String[][] slots = new String[slotsPerFloor.length][];
  for (int f = 0; f < slotsPerFloor.length; f++) {
      slots[f] = new String[slotsPerFloor[f]];
  }
  ```
  Allocates exactly $O(\sum S_f)$ elements, saving memory and eliminating invalid slot indices.

### 2.3 Type Casting & Integer Division Traps
In Java, integer division truncates decimal values: `130 / 60 = 2`. Charging 2 hours for a 130-minute stay loses 10 minutes of fee revenue.
- **Safe Integer Ceiling Formula:** `hours = (minutes + 59) / 60`
  - $130 \text{ min}: (130 + 59) / 60 = 189 / 60 = 3 \text{ hours}$.
  - $60 \text{ min}: (60 + 59) / 60 = 119 / 60 = 1 \text{ hour}$.
  - $61 \text{ min}: (61 + 59) / 60 = 120 / 60 = 2 \text{ hours}$.
- Avoids floating-point precision issues while executing in pure integer ALU cycles.

---

## Task 3 – Design the Control Logic

### 3.1 Slot Allocation Algorithm (First-Fit)
```text
ALGORITHM AllocateSlot(vehicleNo)
INPUT: vehicleNo (String)
OUTPUT: int[] coordinates [floor, slot] or null if full

BEGIN
    FOR floor <- 0 TO slots.length - 1 DO
        FOR slot <- 0 TO slots[floor].length - 1 DO
            IF slots[floor][slot] == null THEN
                slots[floor][slot] <- vehicleNo
                RETURN new int[] { floor, slot }
            END IF
        END FOR
    END FOR
    RETURN null
END
```

### 3.2 Slot Release Algorithm with Boundary Guards
```text
ALGORITHM ReleaseSlot(floor, slot)
INPUT: floor (int), slot (int)
OUTPUT: boolean (success status)

BEGIN
    IF floor < 0 OR floor >= slots.length THEN RETURN false
    IF slot < 0 OR slot >= slots[floor].length THEN RETURN false
    IF slots[floor][slot] == null THEN RETURN false  // Prevent double release
    slots[floor][slot] <- null
    RETURN true
END
```

### 3.3 Control Flow Analysis
- `return` in nested loops immediately halts iteration upon finding a vacant slot, avoiding flag variables.
- Short-circuit boundary evaluation (`floor < 0 || floor >= slots.length`) prevents `ArrayIndexOutOfBoundsException`.
- Linear scan time complexity: worst-case $O(N)$ where $N = \sum S_f$; space complexity $O(1)$ auxiliary.

---

## Task 4 – Design Classes, Objects and Constructors

### 4.1 Class vs. Object
- A **Class** is a static blueprint compiled into bytecode residing in Metaspace.
- An **Object** is a concrete instance allocated in Heap memory with its own state.

### 4.2 Constructor Overloading & `this(...)` Chaining
Constructor overloading enables flexible object creation while avoiding redundant initialization logic:
```java
public Vehicle() {
    this("UNKNOWN", "TwoWheeler", "Guest"); // Delegates to master constructor
}

public Vehicle(String regNo, String vehicleType) {
    this(regNo, vehicleType, "Campus Visitor"); // Delegates to master constructor
}

public Vehicle(String regNo, String vehicleType, String ownerName) {
    this.regNo = regNo; // 'this' disambiguates field from parameter
    this.vehicleType = vehicleType;
    this.ownerName = ownerName;
}
```

### 4.3 Why Copy Constructors are Prohibited for Tickets
Copy constructors duplicate field values. If a `ParkingTicket` copy constructor existed:
`new ParkingTicket(existingTicket)` would replicate `ticketNumber`, producing duplicate tickets and violating the uniqueness invariant.

### 4.4 Stack vs. Heap Allocation
- **Stack:** Stores reference variables (`v1`, `v2`, `t1`) and method call frames.
- **Heap:** Stores actual objects instantiated by `new`.
- Executing `Vehicle v = new Vehicle(...)` pushes reference variable `v` onto the stack pointing to the heap object address.

---

## Task 5 – Apply static Members and Object Life Cycle

### 5.1 Static vs. Instance Variables
- **`static` Variables:** Stored once in Metaspace/Method Area and shared across all instances.
- **Instance Variables:** Re-created for every object in the Heap.
- **Why `ticketCounter` MUST be `static`:** If `ticketCounter` were an instance variable, each newly created ticket would re-initialize the counter, causing every vehicle to receive Ticket #1. A `static` counter provides a campus-wide sequence.

### 5.2 Java Object Life Cycle & Garbage Collection
1. **Instantiation:** `new CampusTicket(...)` allocates Heap memory.
2. **Active Reachability:** Object is reachable from stack reference variables.
3. **Unreachability / Dereferencing:** Setting `t = null` or removing an element leaves the heap object with zero live references.
4. **Garbage Collection:** JVM Garbage Collector marks unreachable objects and reclaims their memory.

### 5.3 Pass-by-Value Mechanics
Java is strictly pass-by-value. When an object reference is passed to a method, a copy of the reference address is passed. Mutating the object's fields modifies the shared object in the Heap; reassigning the parameter variable does not change the caller's reference.

---

## Task 6 – Design the Inheritance Hierarchy

### 6.1 Hierarchy Architecture
```text
                 +--------------------------+
                 |    Vehicle (Abstract)    |
                 +--------------------------+
                 | - regNo: String          |
                 | - model: String          |
                 +--------------------------+
                 | + ratePerHour(): double  |
                 +--------------------------+
                        ^            ^
           Hierarchical |            | Hierarchical
           Inheritance  |            | Inheritance
     +------------------+            +-------------------+
     |                                                   |
+--------------------------+               +--------------------------+
|        TwoWheeler        |               |           Car            |
+--------------------------+               +--------------------------+
| - hasHelmetStorage: bool |               | - seatingCapacity: int   |
+--------------------------+               +--------------------------+
| + ratePerHour(): double  |               | + ratePerHour(): double  |
+--------------------------+               +--------------------------+
                                                         ^
                                                         | Multilevel
                                                         | Inheritance
                                           +--------------------------+
                                           |       ElectricCar        |
                                           +--------------------------+
                                           | - batteryCapacityKWh:int |
                                           +--------------------------+
                                           | + ratePerHour(): double  |
                                           +--------------------------+
```

### 6.2 Constructor Chaining Execution Trace
When constructing `new ElectricCar("TN03C3333", "Nexon EV", 5, 40)`:
1. `ElectricCar` constructor is called.
2. `super(...)` calls `Car` constructor.
3. `Car` constructor calls `Vehicle` constructor via `super(...)`.
4. `Vehicle` constructor calls `Object()` constructor.
5. `Vehicle` initializes `regNo` and `model`.
6. `Car` initializes `seatingCapacity`.
7. `ElectricCar` initializes `batteryCapacityKWh`.

---

## Task 7 – Override and Specialise Behaviour

### 7.1 Method Overriding Rules
1. Exact same method name and parameter types.
2. Cannot narrow visibility (e.g., `protected` in superclass cannot become `private` in subclass).
3. Return type can be identical or covariant (subtype).
4. Cannot throw broader checked exceptions.

### 7.2 The `@Override` Annotation
Instructs the compiler to verify that a matching method exists in the superclass, catching spelling mistakes (`rateperhour()` vs `ratePerHour()`) at compile time.

### 7.3 Overriding `equals()`, `hashCode()`, and `toString()`
- **`equals(Object o)`:** Compares registration plates for logical equality rather than heap identity.
- **`hashCode()`:** Computes hash value from `regNo.toUpperCase().hashCode()`, ensuring that if `a.equals(b)` is true, `a.hashCode() == b.hashCode()`.
- **`toString()`:** Formats concise diagnostic details for UI/logging.

### 7.4 The `final` Keyword
- `final` variable: Immutable value or reference.
- `final` method: Cannot be overridden by subclasses.
- `final` class: Cannot be extended (e.g., `final class ParkingReceipt`).

---

## Task 8 – Apply Polymorphism

### 8.1 Compile-Time vs. Runtime Polymorphism
- **Compile-Time (Overloading):** Resolved at compilation based on static signatures (e.g., `calculateFee(int)` vs `calculateFee(int, boolean)`).
- **Runtime (Dynamic Dispatch):** Resolved at runtime based on the actual object type in Heap memory via the Virtual Method Table (vtable).

### 8.2 Heterogeneous Collection & Dispatch Trace
```java
Vehicle[] parked = { new TwoWheeler("TN01A1"), new Car("TN02B2"), new ElectricCar("TN03C3") };
for (Vehicle v : parked) {
    double fee = v.calculateFee(130);
    ...
}
```
- `v.calculateFee(130)` calls `Vehicle.calculateFee()`, which invokes `ratePerHour()`.
- For `TwoWheeler`, the JVM dynamically dispatches to `TwoWheeler.ratePerHour()` $\rightarrow$ Rs 10/hr.
- For `Car`, the JVM dynamically dispatches to `Car.ratePerHour()` $\rightarrow$ Rs 30/hr.
- For `ElectricCar`, dynamic dispatch returns Rs 30/hr, and `instanceof Chargeable` applies charging costs.
- **Advantage:** Eliminates fragile `if (v instanceof ...)` chains; adding a new vehicle type requires zero changes to the loop.

---

## Task 9 – Introduce Abstraction

### 9.1 Abstract Class vs. Interface Comparison
| Dimension | Abstract Class (`Vehicle`) | Interface (`Chargeable`) |
|---|---|---|
| **Concept** | Core shared identity ("is-a"). | Peripheral capability ("can-do"). |
| **Instance State** | Holds private instance fields (`regNo`). | Only `public static final` constants. |
| **Constructors** | Has constructors for subclass chaining. | No constructors. |
| **Inheritance** | Single class inheritance. | Multiple interface implementation. |

### 9.2 Java 8+ Interface Capabilities
- **`default` methods:** Provide concrete methods within interfaces without breaking implementing classes.
- **`static` methods:** Provide namespace-scoped helper methods (e.g., `Chargeable.calculateEstimatedCost(15)`).

---

## Task 10 – Enforce Encapsulation through Packages and Access Modifiers

### 10.1 Access Modifier Scope
- `private`: Strictly class-internal.
- *(default)*: Package-private.
- `protected`: Package-private plus external subclasses.
- `public`: Unrestricted.

### 10.2 Defensive Setter Validation
Encapsulation guards against invalid state injection:
```java
public void setDurationMinutes(int durationMinutes) {
    if (durationMinutes < 0) {
        System.out.println("Negative duration rejected!");
        return;
    }
    this.durationMinutes = durationMinutes;
}
```

### 10.3 Wrapper Classes and the Integer Cache Trap
Java caches `Integer` instances between **-128 and 127**:
- `Integer a1 = 100; Integer a2 = 100; a1 == a2` is **true** (cached reference).
- `Integer b1 = 200; Integer b2 = 200; b1 == b2` is **false** (distinct heap instances).
- **Rule:** Always use `.equals()` for comparing wrapper objects.

---

## Task 11 – Implement, Test and Defend the Design

### 11.1 Working Implementation
Implemented in [`SmartParkingSystem.java`](file:///Task11/SmartParkingSystem.java).

### 11.2 Comprehensive Verification Test Plan
| Test Case ID | Test Scenario | Input Data | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC-01 | Park Two-Wheeler in empty facility | `TwoWheeler ("TN01AB1111")` | Slot 1 allocated, Ticket #1 | Slot 1, Ticket #1 | **PASS** |
| TC-02 | Park Car when Slot 1 is taken | `Car ("TN02CD2222")` | Slot 2 allocated, Ticket #2 | Slot 2, Ticket #2 | **PASS** |
| TC-03 | Park when facility is full | Capacity = 2; 3rd Vehicle | Allocation rejected (`null`) | Third vehicle allocated: false | **PASS** |
| TC-04 | 61-minute Two-Wheeler stay | $61 \text{ min at Rs } 10/\text{hr}$ | Billed for 2 hours = Rs 20.0 | Rs 20.0 | **PASS** |
| TC-05 | 60-minute Car stay | $60 \text{ min at Rs } 30/\text{hr}$ | Billed for 1 hour = Rs 30.0 | Rs 30.0 | **PASS** |
| TC-06 | Total collection audit | Rs 20.0 + Rs 30.0 | Total = Rs 50.0 | Total collection: Rs 50.0 | **PASS** |
| TC-07 | Release valid occupied slot | Slot 1 | Slot freed, returns `true` | Release slot 1: true | **PASS** |
| TC-08 | Prevent double release | Slot 1 again | Release rejected, returns `false` | Release slot 1 again: false | **PASS** |

### 11.3 Design Defense
- **Encapsulation:** Protects internal arrays and ensures monotonic ticketing.
- **Polymorphism:** Decouples fee calculation from vehicle types.
- **Current Limitations:** In-memory array storage without disk persistence; single-threaded allocation.

---

## Task 12 – Re-evaluate and Adapt the Design

### 12.1 Four-Part Challenge Analysis
- **Part A (Impact Analysis):**
  - E-Bikes require flat-rate billing (Rs 20 flat).
  - Delivery Vans require dynamic peak-hour surge rates (Rs 60/hr from 9 AM to 5 PM; Rs 30/hr otherwise).
  - Visitor One-Day Pass holders pay Rs 0.
  - Multi-floor facility layout `{ 2, 3, 1, 2, 2 }` requires jagged array sizing.
- **Part B (Evaluation):**
  - The design is extensible via the Open-Closed Principle without rewriting core systems.
- **Part C (Adaptation):**
  - Implemented in [`DesignChallenge.java`](file:///Task12/DesignChallenge.java).
- **Part D (Evidence-Based Defense):**
  - Verification demonstrates correct flat fees, dynamic peak-hour charges, pass exemptions, and multi-floor slot tracking.

---

## Final Submission Checklist
- [x] All 12 Task README files expanded with complete theory, questions, and explanations.
- [x] Java programs created/verified in every task folder (`Task01` to `Task12`).
- [x] All Java programs compiled and executed; `expected_output.txt` generated for all tasks.
- [x] Assignment report updated comprehensively with academic rigor, diagrams, tables, and test plans.
- [ ] Replace student name, register number, and repository link before final submission.
