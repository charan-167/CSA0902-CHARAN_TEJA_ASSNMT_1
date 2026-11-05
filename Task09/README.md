# Task 09: Introduce Abstraction

## 1. Objective
Design and apply abstraction in the Campus Smart-Parking System:
- Implement an abstract superclass `Vehicle` with concrete state and abstract method contracts.
- Define capability-based contracts using Java `interface` (`Chargeable`, `Trackable`).
- Demonstrate Java 8+ interface capabilities: `default` methods and `static` utility methods.
- Analyze why Java permits multiple interface implementations while restricting classes to single inheritance (avoiding the Diamond Problem).

---

## 2. Abstract Class vs. Interface

| Feature | Abstract Class (`AbstractVehicle`) | Interface (`Chargeable`) |
|---|---|---|
| **Primary Intent** | Represents core identity and shared state (**"is-a"**). | Represents a peripheral capability or contract (**"can-do"**). |
| **Instance Fields** | Can maintain mutable or immutable state (`private final String regNo;`). | All fields are implicitly `public static final` constants. |
| **Constructors** | Has constructors (invoked by subclasses via `super()`). | Cannot have constructors; cannot hold instance state. |
| **Methods** | Can have `abstract`, `protected`, `public`, `final`, or `private` concrete methods. | `public abstract`, `default`, `static`, and `private` methods. |
| **Inheritance Model** | Single inheritance (`extends BaseClass` only). | Multiple inheritance of type (`implements A, B, C`). |
| **Speed** | Direct single dispatch via vtable index. | Method invocation via Interface Method Table (itable), slightly more indirect. |

---

## 3. Why `Vehicle` is Abstract and `Chargeable` is an Interface

1. **`Vehicle` as an Abstract Class**:
   - A generic "Vehicle" does not exist in the real world—only specific vehicles like cars, bikes, and vans exist.
   - We must prevent instantiating `new Vehicle()` directly.
   - However, all vehicles share concrete state (registration number, entry timestamp) and template logic (`calculateParkingFee()`), which belongs in an abstract class.
2. **`Chargeable` as an Interface**:
   - Charging is a capability possessed only by electric vehicles (`ElectricCar`, `EBike`), but not by conventional gasoline cars or bicycles.
   - If `chargingFee()` were placed in `Vehicle`, non-electric vehicles would inherit an invalid or meaningless method.
   - Creating `Chargeable` as an interface allows classes from different branches of the hierarchy to opt into electric charging capabilities.

---

## 4. Modern Interface Features (Java 8+)

### 4.1 Default Methods
Default methods provide a fallback implementation directly within the interface using the `default` modifier:
```java
default void logChargingSession(String regNo, int kWh) {
    System.out.println("  [Chargeable Log] Vehicle " + regNo + " consumed " + kWh + " kWh...");
}
```
- **Key Benefit**: Enables adding new methods to interfaces without breaking existing implementing classes (backward compatibility).

### 4.2 Static Methods
Static methods belong to the interface namespace itself and can be called without an instance:
```java
static double calculateEstimatedCost(int kWh) {
    return kWh * BASE_RATE_PER_KWH;
}
```
- Call syntax: `Chargeable.calculateEstimatedCost(15);`

---

## 5. Multiple Inheritance of Type & The Diamond Problem

Java disallows multiple class inheritance (`class C extends A, B` is illegal) to eliminate the **Deadly Diamond of Death**:
- If class $A$ defines instance variable `int x` and classes $B$ and $C$ inherit and modify $x$, class $D$ inheriting from both would receive conflicting internal state.
- **Interfaces avoid state conflicts**: Interfaces declare behavior, not instance fields. If an ambiguity arises with identical `default` method signatures from two interfaces, the compiler forces class $D$ to explicitly override the conflicting method, maintaining complete determinism.

---

## 6. Code Demonstration & Output

### Source File
- [`AbstractionDemo.java`](file:///Task09/AbstractionDemo.java)

### Compilation and Execution
```bash
cd Task09
javac AbstractionDemo.java
java AbstractionDemo
```

### Expected Output
```text
=== Task 09: Abstraction (Abstract Classes & Interfaces) Demo ===

1. Static Interface Method Call (without any instance):
   Estimated cost for 15 kWh: Rs 180.0

2. Concrete Subclass of Abstract Class (GasolineCar):
   Car RegNo: TN01AA5555
   Parking Fee for 90 mins: Rs 60.0

3. Subclass with Multiple Interface Implementations (ElectricSedan):
   EV RegNo: TN02EV9999
   Parking Fee for 90 mins: Rs 60.0
   Charging Fee for 20 kWh: Rs 240.0
  [Chargeable Log] Vehicle TN02EV9999 consumed 20 kWh at Rs 12.0/kWh.
  [Trackable Log] Vehicle TN02EV9999 RFID sensor pinged at Campus Gate 1.

4. Polymorphic Interface Reference:
   Through Chargeable reference: Fee for 10 kWh = Rs 120.0
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Can an abstract class have a constructor if it cannot be instantiated with `new`?**  
   **A:** Yes. An abstract class constructor is invoked by subclass constructors via `super(...)` to initialize state inherited by the subclass.

2. **Q: When would you choose an abstract class over an interface?**  
   **A:** Choose an abstract class when classes share common non-static state (instance variables) or internal constructor logic. Choose an interface when defining a capability contract that unrelated classes can implement.
