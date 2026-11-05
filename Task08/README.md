# Task 08: Apply Polymorphism

## 1. Objective
Demonstrate Compile-Time (Static) and Runtime (Dynamic) Polymorphism in the Campus Smart-Parking System:
- Contrast method overloading with dynamic method dispatch.
- Utilize a heterogeneous `Vehicle[]` array to manage varied vehicle types uniformly.
- Trace dynamic method dispatch via the JVM Virtual Method Table (vtable).
- Evaluate polymorphism vs. procedural `instanceof` conditional checking.

---

## 2. Compile-Time vs. Runtime Polymorphism

| Dimension | Compile-Time Polymorphism (Static Binding) | Runtime Polymorphism (Dynamic Binding) |
|---|---|---|
| **Mechanism** | Method Overloading | Method Overriding (Dynamic Method Dispatch) |
| **Resolution Time** | Resolved at **compile time** by the compiler based on method signature and static parameter types. | Resolved at **runtime** by the JVM based on the actual object instance type in Heap memory. |
| **Performance** | Early binding; no runtime lookup overhead. | Minor indirect lookup via Virtual Method Table (vtable). |
| **Example in System** | `calculateFee(int minutes)` vs `calculateFee(int minutes, double discountPercent)` | Calling `v.calculateFee(130)` where `v` can be `TwoWheeler`, `Car`, or `ElectricCar`. |

---

## 3. Heterogeneous Collections & Dynamic Dispatch Trace

### The Polymorphic Array
A single array declared with the base superclass reference type:
```java
Vehicle[] parked = {
    new TwoWheeler("TN01A1"),
    new Car("TN02B2"),
    new ElectricCar("TN03C3")
};
```
Can hold instances of any class that *is-a* `Vehicle`.

### Step-by-Step Dynamic Dispatch Trace:
When the loop executes:
```java
for (Vehicle v : parked) {
    double fee = v.calculateFee(130);
    ...
}
```

1. **Iteration 1**:
   - Declared (Static) Type: `Vehicle`
   - Actual (Runtime) Object: `TwoWheeler`
   - Invocation: `v.calculateFee(130)` runs the inherited method in `Vehicle`, which calls `ratePerHour()`.
   - Dispatch: JVM inspects the vtable of the heap object (`TwoWheeler`) and invokes `TwoWheeler.ratePerHour()`, returning `10.0`.
   - Calculation: $(130 + 59) / 60 = 3$ hours $\times 10.0 = \text{Rs } 30.0$.

2. **Iteration 2**:
   - Declared (Static) Type: `Vehicle`
   - Actual (Runtime) Object: `Car`
   - Dispatch: JVM resolves `ratePerHour()` to `Car.ratePerHour()`, returning `30.0`.
   - Calculation: $3 \text{ hours} \times 30.0 = \text{Rs } 90.0$.

3. **Iteration 3**:
   - Declared (Static) Type: `Vehicle`
   - Actual (Runtime) Object: `ElectricCar`
   - Dispatch: JVM resolves `ratePerHour()` to `ElectricCar.ratePerHour()`, returning `30.0`.
   - Parking Fee: $3 \times 30.0 = \text{Rs } 90.0$.
   - Interface Capability: `v instanceof Chargeable` is `true`. Downcast to `Chargeable` and add $10 \text{ kWh} \times 12.0 = \text{Rs } 120.0$.
   - Total Fee: $90.0 + 120.0 = \text{Rs } 210.0$.

---

## 4. Architectural Comparison: Dynamic Dispatch vs. `instanceof` Chains

### Procedural Checking Anti-Pattern:
```java
// PROCEDURAL CHECKING WITHOUT POLYMORPHISM:
for (Vehicle v : parked) {
    double rate;
    if (v instanceof TwoWheeler) {
        rate = 10.0;
    } else if (v instanceof ElectricCar) {
        rate = 30.0; // Plus charging...
    } else if (v instanceof Car) {
        rate = 30.0;
    }
}
```

### Analysis:
- For $K$ vehicle types, an `if-else` chain performs up to $O(K)$ conditional tests on every iteration.
- With **Dynamic Method Dispatch**, the JVM resolves the exact target method in constant $O(1)$ time via the vtable index.
- New vehicle subclasses (such as `Bus` or `Truck`) can be introduced into the campus without editing or testing the central billing loop.

---

## 5. Source Code & Verification

### Source File
- [`FeeDemo.java`](file:///Task08/FeeDemo.java)

### Compilation and Execution
```bash
cd Task08
javac FeeDemo.java
java FeeDemo
```

### Program Output
```text
TwoWheeler TN01A1 -> Rs 30.0
Car TN02B2 -> Rs 90.0
ElectricCar TN03C3 -> Rs 210.0
true
```

### Explanation of `true` at the end:
The expression `new Car("TN02B2").equals(new ElectricCar("TN02B2"))` evaluates to `true` because `Vehicle.equals()` checks logical equality of the `regNo` attribute. Even though one object is a `Car` and the other is an `ElectricCar`, both represent the vehicle with registration number `"TN02B2"`.

---

## 6. Viva Voce Questions & Answers
1. **Q: What is a Virtual Method Table (vtable) and how does JVM use it?**  
   **A:** The vtable is an internal lookup table maintained by the JVM for each class containing pointers to the executable bytecode of its methods. At runtime, the JVM uses the object's class pointer to index into the vtable and directly jump to the correct overridden method.

2. **Q: What is the purpose of downcasting `(Chargeable) v` after checking with `instanceof`?**  
   **A:** The `Vehicle` reference type does not declare the `chargingFee()` method because non-electric vehicles cannot be charged. By verifying `v instanceof Chargeable` and downcasting, the program safely invokes interface-specific behavior without polluting the base `Vehicle` class.
