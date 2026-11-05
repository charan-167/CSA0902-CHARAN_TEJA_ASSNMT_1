# Task 04: Design Classes, Objects and Constructors

## 1. Objective
Explore the fundamental concepts of Object-Oriented Programming in Java:
- Defining classes as structural blueprints and instantiating objects.
- Developing default, parameterized, and overloaded constructors.
- Utilizing constructor chaining and field disambiguation using the `this` keyword.
- Analyzing Stack memory vs. Heap memory allocation.
- Evaluating why copy constructors are counterproductive for unique transaction entities like `ParkingTicket`.

---

## 2. Core Concepts: Class vs. Object

- **Class**: A logical blueprint, template, or user-defined type defining the state (fields) and behavior (methods) common to all objects of that kind. (e.g., `Vehicle`, `ParkingTicket`). It does not consume runtime heap space for instance data until instantiated.
- **Object**: A concrete runtime instance created in JVM **Heap memory** using the `new` operator. Each object possesses its own copy of instance fields while sharing the class's bytecode methods.

---

## 3. Constructor Varieties & The `this` Keyword

### 3.1 Types of Constructors
1. **Default / No-Argument Constructor**:
   - Takes no arguments and initializes fields with sensible system defaults or delegates to another constructor via `this(...)`.
2. **Parameterized Constructor**:
   - Accepts initial values as arguments, ensuring an object cannot be instantiated in an uninitialized or corrupt state.
3. **Constructor Overloading**:
   - Defining multiple constructors with the same name but differing parameter lists (different number, types, or order of parameters).

### 3.2 Constructor Chaining with `this(...)`
To follow the **DRY (Don't Repeat Yourself)** principle, overloaded constructors chain to a single master constructor using `this(...)`:
```java
public Vehicle() {
    this("UNKNOWN", "TwoWheeler", "Guest"); // Chaining to 3-arg constructor
}

public Vehicle(String regNo, String vehicleType) {
    this(regNo, vehicleType, "Campus Visitor"); // Chaining to 3-arg constructor
}
```
*Note: `this(...)` must always be the very first statement in a constructor.*

### 3.3 Field Disambiguation with `this`
When parameter names shadow instance field names, `this.regNo` explicitly identifies the instance variable of the current object being constructed:
```java
public Vehicle(String regNo, String vehicleType, String ownerName) {
    this.regNo = regNo;               // 'this.regNo' refers to instance field
    this.vehicleType = vehicleType;   // 'regNo' refers to the parameter
    this.ownerName = ownerName;
}
```

---

## 4. Why Copy Constructors are Prohibited for `ParkingTicket`

A copy constructor duplicates the internal state of an existing object:
```java
// ANTI-PATTERN FOR TICKETS:
public ParkingTicket(ParkingTicket original) {
    this.ticketNumber = original.ticketNumber; // DANGER: Duplicate ticket number!
    this.vehicle = original.vehicle;
    this.slotNumber = original.slotNumber;
}
```
**Why this is dangerous in the Smart Parking System:**
1. **Violation of Uniqueness Invariant**: Business Rule #2 dictates that ticket numbers must be globally unique. Copying an existing ticket creates two distinct physical records carrying the exact same ticket ID.
2. **Audit and Billing Corruption**: Duplicate tickets cause billing conflicts at exit kiosks and disrupt revenue auditing.
3. **Correct Pattern**: Tickets must only be minted via factory or parameterized constructors that auto-increment a central sequential sequence.

---

## 5. Memory Architecture: Stack vs. Heap

| Memory Region | What is Stored | Lifetime | Access Speed |
|---|---|---|---|
| **Stack Memory** | Local reference variables (`v1`, `v2`, `t1`), method call frames, primitive variables. | Bound to method execution scope; popped when method returns. | Extremely fast (LIFO execution). |
| **Heap Memory** | All instantiated objects (`Vehicle` object, `String` instances, arrays). | Managed dynamically by JVM; reclaimed by Garbage Collector when unreferenced. | Managed via reference pointers. |

When executing `Vehicle v2 = new Vehicle("AP21AB1234", "Car");`:
1. `new Vehicle(...)` allocates space in **Heap memory** for the object and initializes its fields.
2. The reference variable `v2` is pushed onto the **Stack frame** of `main()`, holding the 64-bit memory address pointing to the Heap object.
3. Executing `Vehicle refV2 = v2;` copies only the memory reference address in the Stack, not the underlying object (`refV2 == v2` evaluates to `true`).

---

## 6. Code Demonstration & Output

### Source File
- [`ClassConstructorDemo.java`](file:///Task04/ClassConstructorDemo.java)

### Compilation and Execution
```bash
cd Task04
javac ClassConstructorDemo.java
java ClassConstructorDemo
```

### Expected Output
```text
=== Task 04: Classes, Objects, and Constructors Demo ===

1. Instantiating via Default Constructor:
  [Constructor] Master 3-arg Vehicle constructor executed: UNKNOWN
  [Constructor] Default Vehicle constructor invoked (chained via this(...)).
   v1: Vehicle [RegNo=UNKNOWN, Type=TwoWheeler, Owner=Guest]

2. Instantiating via 2-argument Overloaded Constructor:
  [Constructor] Master 3-arg Vehicle constructor executed: AP21AB1234
  [Constructor] 2-arg Vehicle constructor invoked (chained via this(...)).
   v2: Vehicle [RegNo=AP21AB1234, Type=Car, Owner=Campus Visitor]

3. Instantiating via 3-argument Parameterized Constructor:
  [Constructor] Master 3-arg Vehicle constructor executed: TN09CD5678
   v3: Vehicle [RegNo=TN09CD5678, Type=ElectricCar, Owner=Dr. Raman]

4. Generating Unique Parking Tickets (Heap allocation & Stack references):
   ParkingTicket # 5001 for AP21AB1234 at Slot 101
   ParkingTicket # 5002 for TN09CD5678 at Slot 102
   Notice unique ticket numbers: 5001 vs 5002

5. Stack vs Heap Memory Demonstration:
   refV2 == v2: true (Both reference variables point to the identical Heap object)
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Why must `this(...)` be the first statement in a constructor?**  
   **A:** In Java, object initialization must precede any access to the object's state. Placing `this(...)` first ensures the targeted constructor initializes the object hierarchy before any subsequent code executes.

2. **Q: What is the difference between a reference variable and an object?**  
   **A:** An object is the actual block of memory allocated in the Heap containing data and behavior. A reference variable resides in the Stack and stores the memory address used to access that object in the Heap.
