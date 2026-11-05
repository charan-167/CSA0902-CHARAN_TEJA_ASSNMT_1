# Task 07: Override and Specialise Behaviour

## 1. Objective
Analyze and implement method specialization and polymorphism foundations:
- Implementing method overriding using the `@Override` annotation.
- Specializing vehicle behavior via `ratePerHour()`.
- Understanding rules governing method overriding (access modifiers, return types, signatures).
- Utilizing the `final` keyword (final fields, final methods, final classes).
- Correctly overriding fundamental `java.lang.Object` methods: `equals()`, `hashCode()`, and `toString()`.
- Evaluating Method Overriding vs. Procedural `switch-case` statements.

---

## 2. Rules Governing Method Overriding in Java

When a subclass overrides a method declared in a superclass:
1. **Identical Signature**: The method name, argument count, and parameter types must be identical.
2. **Access Visibility**: The overriding subclass method **cannot reduce visibility** (e.g., if a superclass method is `public`, the subclass method cannot be declared `protected` or `private`).
3. **Return Type Covariance**: The return type must be either identical or a subtype of the superclass method's return type.
4. **Exception Handling**: The overriding method cannot throw new or broader checked exceptions.
5. **Private / Static Methods**: `private` and `static` methods cannot be overridden (static methods undergo method hiding, not overriding).

### The `@Override` Annotation
While not strictly syntactically required for bytecode execution, `@Override` instructs the compiler to verify that the method actually overrides a superclass method. If a programmer misspells a method name (e.g., `rateperhour()` instead of `ratePerHour()`), the compiler emits a compile-time error immediately rather than quietly treating it as a new method.

---

## 3. The `final` Keyword

The `final` keyword enforces immutability and architectural constraints across three levels:

| Application | Syntax | Behavioral Impact in Smart Parking System |
|---|---|---|
| **`final` Field** | `private final String regNo;` | Makes the field immutable. Once initialized in the constructor, the vehicle's registration cannot be reassigned. |
| **`final` Method** | `public final String getRegNo()` | Prohibits subclasses from overriding this method, guaranteeing that getter logic cannot be tampered with. |
| **`final` Class** | `static final class ParkingReceipt` | Prevents the class from being extended by any other class, preserving its secure, sealed audit structure. |

---

## 4. Overriding Core `java.lang.Object` Methods

By default, every class in Java inherits from `java.lang.Object`. Its default implementations are:
- `equals(Object o)`: Checks **reference identity** (`this == o`), returning `true` only if both variables point to the exact same memory address in the Heap.
- `hashCode()`: Returns an integer based on the internal memory address.
- `toString()`: Returns `ClassName@HexHashCode`.

### 4.1 Custom `equals()` Implementation
Vehicles in the campus smart-parking facility are physically identified by their registration plate:
```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true; // 1. Reflexive identity check
    if (obj == null || !(obj instanceof BaseVehicle)) return false; // 2. Non-nullity & type check
    BaseVehicle other = (BaseVehicle) obj;
    return this.regNo.equalsIgnoreCase(other.regNo); // 3. Logical equivalence on regNo
}
```

### 4.2 The `equals()` and `hashCode()` Contract
Java strictly mandates:
$$\text{If } a.\text{equals}(b) == \text{true}, \text{ then } a.\text{hashCode}() == b.\text{hashCode}()$$
If this contract is broken, objects cannot function properly inside hash-based collections such as `HashSet` or `HashMap`.
```java
@Override
public int hashCode() {
    return regNo.toUpperCase().hashCode();
}
```

---

## 5. Architectural Comparison: Polymorphic Overriding vs. `switch-case` Type Codes

### The `switch-case` Procedural Anti-Pattern
```java
// PROCEDURAL APPROACH:
public double getRate(String vehicleType) {
    switch (vehicleType) {
        case "BIKE": return 10.0;
        case "CAR":  return 30.0;
        default:     return 20.0;
    }
}
```

### Evaluation:
- **Violation of Open-Closed Principle (OCP)**: Every time a new vehicle category is introduced (e.g., `ElectricCar`, `DeliveryVan`), the centralized `switch` method in the core billing engine must be modified and recompiled.
- **Error Prone**: Missed cases or typo strings cause runtime errors.
- **Object-Oriented Overriding**: Each subclass encapsulates its own `ratePerHour()`. Adding a new vehicle requires creating a new subclass without altering or touching existing billing code.

---

## 6. Code Demonstration & Output

### Source File
- [`OverridingDemo.java`](file:///Task07/OverridingDemo.java)

### Compilation and Execution
```bash
cd Task07
javac OverridingDemo.java
java OverridingDemo
```

### Expected Output
```text
=== Task 07: Method Overriding and Object Methods Demo ===

1. Method Overriding in Action (Dynamic dispatch):
   v1 (Bike) toString():   Bike [RegNo: TN01AA1111, Rate: Rs 10.0/hr]
   v2 (Sedan) toString():  Sedan [RegNo: TN02BB2222, Rate: Rs 30.0/hr]
   v1 120-min fee: Rs 20.0
   v2 120-min fee: Rs 60.0

2. Object Equality: equals() vs ==
   v1 == v3:       false (Different heap memory references)
   v1.equals(v3):  true (Logical equality on regNo)
   v1.equals(v2):  false (Different regNos)

3. hashCode() Consistency Contract:
   v1 hashCode(): 1641197083
   v3 hashCode(): 1641197083
   v1.hashCode() == v3.hashCode(): true

4. Final Class Demonstration:
   RECEIPT#RCP-9901 - Total Paid: Rs 60.0
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Why does Java require overriding `hashCode()` whenever `equals()` is overridden?**  
   **A:** Hash collections like `HashSet` and `HashMap` use `hashCode()` to distribute objects into buckets. If two objects are equal according to `equals()` but produce different hash codes, the collection will store them in different buckets, leading to duplicate entries and failed lookups.

2. **Q: Can a method in a subclass have a higher access level than the superclass method it overrides?**  
   **A:** Yes. An overriding method can broaden visibility (e.g., a `protected` method in superclass can be overridden as `public` in subclass), but it can never narrow visibility (e.g., a `public` method cannot be overridden as `protected` or `private`).
