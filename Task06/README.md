# Task 06: Design the Inheritance Hierarchy

## 1. Objective
Design and implement an object-oriented inheritance hierarchy for campus vehicles:
- Superclass: `Vehicle`.
- Subclasses: `TwoWheeler`, `Car`, and `ElectricCar`.
- Classify the inheritance models (Hierarchical and Multilevel).
- Trace constructor execution order using `super(...)`.
- Represent the hierarchy via UML class diagrams.
- Contrast Inheritance ("is-a") with Composition ("has-a").

---

## 2. Inheritance Models in the System

```text
               +-----------------------------+
               |           Vehicle           |
               +-----------------------------+
               | - regNo: String             |
               | - model: String             |
               +-----------------------------+
               | + ratePerHour(): double     |
               +-----------------------------+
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

1. **Hierarchical Inheritance**:
   - Both `TwoWheeler` and `Car` inherit directly from base superclass `Vehicle`.
   - Shared properties (`regNo`, `model`) are defined once in `Vehicle`, eliminating code duplication.
2. **Multilevel Inheritance**:
   - `ElectricCar` extends `Car`, which in turn extends `Vehicle` (`Vehicle` $\rightarrow$ `Car` $\rightarrow$ `ElectricCar`).
   - `ElectricCar` inherits attributes of a four-wheeler (`seatingCapacity`) while specializing for electric propulsion (`batteryCapacityKWh`).

---

## 3. Constructor Chaining Trace with `super(...)`

When instantiating `new ElectricCar("TN03C3333", "Tata Nexon EV", 5, 40)`:
1. `ElectricCar` constructor is entered.
2. The statement `super(regNo, model, seatingCapacity)` immediately suspends `ElectricCar` execution and invokes the `Car` constructor.
3. In `Car`, `super(regNo, model)` suspends `Car` execution and invokes the `Vehicle` constructor.
4. In `Vehicle`, `Object`'s default constructor executes, then `Vehicle` initializes `regNo` and `model`.
5. Control unwinds to `Car`, initializing `seatingCapacity`.
6. Control unwinds to `ElectricCar`, initializing `batteryCapacityKWh`.

### Execution Order:
$$\text{Object} \longrightarrow \text{Vehicle} \longrightarrow \text{Car} \longrightarrow \text{ElectricCar}$$

---

## 4. Architectural Comparison: Inheritance vs. Composition

| Criteria | Inheritance ("is-a") | Composition ("has-a") |
|---|---|---|
| **Relationship** | `Car` *is-a* `Vehicle`. | `Vehicle` *has-a* `VehicleType` and `Engine`. |
| **Coupling** | **Tight coupling**: Subclasses are strongly dependent on superclass internal implementation. | **Loose coupling**: Components interact through clean interface contracts. |
| **Runtime Flexibility** | **Static**: An object's class cannot be changed after instantiation. | **Dynamic**: Behaviors can be swapped at runtime (Strategy Pattern). |
| **Suitability for this Task** | **Highly suitable**: Fixed domain categories (`TwoWheeler`, `Car`) with clear taxonomy and shared identity. | Preferable if vehicle properties change dynamically while parked. |

---

## 5. Code Demonstration & Output

### Source File
- [`InheritanceDemo.java`](file:///Task06/InheritanceDemo.java)

### Compilation and Execution
```bash
cd Task06
javac InheritanceDemo.java
java InheritanceDemo
```

### Expected Output
```text
=== Task 06: Inheritance Hierarchy and Constructor Chaining Demo ===

1. Instantiating TwoWheeler (Hierarchical Inheritance):
  [Step 1 - Vehicle Constructor] Initializing Vehicle: TN01A1111, model: Honda Activa
  [Step 2 - TwoWheeler Constructor] Initializing TwoWheeler: helmetStorage=true
   Result: Vehicle [TN01A1111, Model: Honda Activa, Rate: Rs 10.0/hr]

2. Instantiating Car (Hierarchical Inheritance):
  [Step 1 - Vehicle Constructor] Initializing Vehicle: TN02B2222, model: Honda City
  [Step 2 - Car Constructor] Initializing Car: seatingCapacity=5
   Result: Vehicle [TN02B2222, Model: Honda City, Rate: Rs 30.0/hr]

3. Instantiating ElectricCar (Multilevel Inheritance: Vehicle -> Car -> ElectricCar):
  [Step 1 - Vehicle Constructor] Initializing Vehicle: TN03C3333, model: Tata Nexon EV
  [Step 2 - Car Constructor] Initializing Car: seatingCapacity=5
  [Step 3 - ElectricCar Constructor] Initializing ElectricCar: battery=40 kWh
   Result: Vehicle [TN03C3333, Model: Tata Nexon EV, Rate: Rs 30.0/hr]

4. Verifying Subclass Relationships with instanceof:
   ev instanceof ElectricCar: true
   ev instanceof Car:         true
   ev instanceof Vehicle:     true
   ev instanceof Object:      true
```

---

## 6. Viva Voce Questions & Answers
1. **Q: Why must `super()` be the first statement in a subclass constructor?**  
   **A:** A subclass object contains within it an instance of its parent superclass. Java mandates that the superclass constructor must finish initializing its fields before the subclass constructor executes to prevent using uninitialized inherited state.

2. **Q: What happens if a subclass constructor does not explicitly call `super()`?**  
   **A:** If no explicit call to `super(...)` or `this(...)` is written, the Java compiler automatically inserts a no-argument `super()` call as the first line. If the superclass does not define a no-argument constructor, a compilation error occurs.
