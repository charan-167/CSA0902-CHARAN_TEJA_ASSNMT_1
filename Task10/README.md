# Task 10: Enforce Encapsulation through Packages and Access Modifiers

## 1. Objective
Establish data hiding, package boundaries, access controls, and object encapsulation:
- Implement private fields with defensive validation inside public setters.
- Understand the scope of Java access modifiers (`private`, default/package-private, `protected`, `public`).
- Model modular enterprise package architecture (`parking.model`, `parking.service`, `parking.app`).
- Analyze Wrapper classes (`Integer`, `Double`), Autoboxing, Auto-unboxing, and the dangerous Integer Cache `==` vs `.equals()` trap.

---

## 2. Java Access Modifiers Matrix

| Access Modifier | Same Class | Same Package | Subclass (Different Package) | World (Different Package) |
|---|---|---|---|---|
| `private` | **Yes** | No | No | No |
| *(default / package-private)* | **Yes** | **Yes** | No | No |
| `protected` | **Yes** | **Yes** | **Yes** | No |
| `public` | **Yes** | **Yes** | **Yes** | **Yes** |

### Application in Campus Smart-Parking:
- `private`: Applied to internal fields (`regNo`, `slotNumber`, `feePaid`) to prevent uncontrolled tampering.
- `protected`: Applied to `ratePerHour()` in `Vehicle` so that vehicle subclasses (`Car`, `TwoWheeler`) can override it, while external clients cannot call it directly.
- `public`: Applied to the public service API (`park()`, `leave()`, `calculateFee()`).

---

## 3. Modular Package Architecture

In commercial applications, classes are structured across layered packages to enforce separation of concerns:

```text
parking/
  ├── model/            <-- Domain Entities (Data & Business Rules)
  │     ├── Vehicle.java
  │     ├── TwoWheeler.java
  │     ├── Car.java
  │     ├── ElectricCar.java
  │     ├── ParkingSlot.java
  │     └── ParkingTicket.java
  ├── service/          <-- Business Logic & Facility Management
  │     ├── ParkingFacility.java
  │     └── FeeCalculator.java
  └── app/              <-- Presentation / Console Application
        └── MainApp.java
```

---

## 4. Defensive Encapsulation & Setter Validation

If fields are left `public`:
```java
// DANGEROUS:
record.durationMinutes = -500;
record.feePaid = -1000.0;
```
Any external rogue caller can corrupt internal state, creating negative duration and negative revenue.

### Defensive Guarding:
```java
public void setDurationMinutes(int durationMinutes) {
    if (durationMinutes < 0) {
        System.out.println("  [Validation Error] Negative duration rejected!");
        return;
    }
    this.durationMinutes = durationMinutes;
}
```
Validation occurs in constant time $O(1)$ and guarantees that the object never enters an invalid state.

---

## 5. Wrapper Classes, Autoboxing, and the Integer Cache Trap

### Autoboxing & Unboxing
- **Autoboxing**: Automatic primitive $\rightarrow$ Wrapper conversion: `Integer boxed = 90;`
- **Auto-unboxing**: Automatic Wrapper $\rightarrow$ primitive conversion: `int unboxed = boxed;`

### The Integer Cache Pool Trap:
Java maintains an internal cache for `Integer` objects between **-128 and 127**:
- When `Integer a1 = 100; Integer a2 = 100;` are compared with `==`:
  - Returns `true` because both point to the exact same cached object in memory.
- When `Integer b1 = 200; Integer b2 = 200;` are compared with `==`:
  - Returns `false`! Because 200 exceeds 127, two distinct `Integer` objects are created in Heap memory with different reference addresses.
- **Golden Rule**: Always compare wrapper objects using `.equals()`: `b1.equals(b2)` evaluates to `true`.

---

## 6. Code Demonstration & Output

### Source File
- [`EncapsulationDemo.java`](file:///Task10/EncapsulationDemo.java)

### Compilation and Execution
```bash
cd Task10
javac EncapsulationDemo.java
java EncapsulationDemo
```

### Expected Output
```text
=== Task 10: Encapsulation and Wrapper Classes Demo ===

1. Defensive Setter Validation in Action:
   Initial State: Record [TN01AA1234, Slot: 15, Duration: 0 min, Paid: Rs 0.0]
   Attempting to inject negative duration (-45 minutes):
  [Validation Error] Negative duration (-45 mins) rejected! Value unchanged.
   Attempting to inject negative fee (-250.0):
  [Validation Error] Negative fee payment (Rs -250.0) rejected! Value unchanged.
   State remains protected: Record [TN01AA1234, Slot: 15, Duration: 0 min, Paid: Rs 0.0]
   Updated with legal values: Record [TN01AA1234, Slot: 15, Duration: 120 min, Paid: Rs 60.0]

2. Wrapper Classes, Autoboxing & Unboxing:
   Primitive: 90, Boxed Integer: 90, Unboxed: 90

3. The Dangerous `==` vs `.equals()` Wrapper Trap:
   a1 = 100, a2 = 100
   a1 == a2:       true (Cached in Integer pool)
   a1.equals(a2):  true

   b1 = 200, b2 = 200
   b1 == b2:       false (DANGER: False! Different Heap addresses!)
   b1.equals(b2):  true (CORRECT: Always use .equals() for objects!)
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Why should instance fields always be declared `private`?**  
   **A:** Declaring fields `private` hides internal state from outside direct tampering. It forces modifications to go through public getters and setters where validation, business constraints, and data sanitization can be strictly enforced.

2. **Q: Why does `new Integer(200) == new Integer(200)` evaluate to `false` in Java?**  
   **A:** The `==` operator compares object reference addresses (identity in Heap memory). Since each `new Integer(200)` creates a distinct object in Heap memory, their memory addresses are different. Logical value comparison must be performed with `.equals()`.
