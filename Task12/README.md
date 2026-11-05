# Task 12: Re-evaluate and Adapt the Design

## 1. Objective
Re-evaluate and adapt the Smart-Parking System architecture when confronted with new campus requirements:
1. **Electric Bikes (E-Bikes)**: Charged a flat parking fee of Rs 20 regardless of stay duration.
2. **Commercial Delivery Vans**: Subject to dynamic time-of-day peak pricing (Rs 60/hr during peak hours 9:00 AM to 5:00 PM; Rs 30/hr during off-peak hours).
3. **Visitor One-Day Pass**: Visitors holding a valid one-day pass are exempt from per-hour fees (Rs 0 fee).
4. **Multi-Level Jagged Capacity**: Multi-floor structure with variable floor capacities: Floors 1 to 5 with capacities `{ 2, 3, 1, 2, 2 }`.

---

## 2. Four-Part Design Challenge Analysis

### Part A: Impact Analysis
| New Requirement | Architectural Component Impacted | Modification Required |
|---|---|---|
| **E-Bikes (Flat Fee)** | Vehicle Hierarchy | Add new subclass `EBike extends NewVehicle`. Override fee method to return a flat constant of Rs 20.0. |
| **Delivery Vans (Peak Pricing)** | Vehicle & Billing Engine | Add `DeliveryVan extends NewVehicle`. Incorporate `entryHour` parameter to check if entry falls in peak window $[9, 17)$. |
| **Visitor One-Day Pass** | Pass / User Domain | Integrate a boolean flag or pass policy evaluator returning Rs 0 if pass is active. |
| **Multi-Level Jagged Capacity** | Storage Model | Allocate multi-floor jagged array `new String[floors][]` initialized with slot counts `{ 2, 3, 1, 2, 2 }`. |

### Part B: Architectural Evaluation (Refactor vs. Redesign)
- **Verdict: Incremental Extension via Subclassing (Open-Closed Principle)**.
- A complete rewrite is **unnecessary**. The core abstractions established in Tasks 6, 8, and 9 allow extension through subclassing:
  - `NewVehicle` remains the polymorphic superclass.
  - Adding `EBike` and `DeliveryVan` requires zero modification to existing vehicle classes (`Car`, `TwoWheeler`).
  - Jagged arrays natively support variable floor dimensions without modifying the nested search loops.

### Part C: Adaptation Implementation
```java
// E-Bike: Flat rate regardless of minutes
class EBike extends NewVehicle {
    public double calculateFee(int minutes, int entryHour) {
        return 20.0;
    }
}

// Delivery Van: Time-of-day dynamic surge pricing
class DeliveryVan extends NewVehicle {
    public double calculateFee(int minutes, int entryHour) {
        int hours = (minutes + 59) / 60;
        int rate = (entryHour >= 9 && entryHour < 17) ? 60 : 30;
        return hours * rate;
    }
}
```

### Part D: Evidence-Based Defense
1. **Extensibility**:
   - The design gracefully scales to novel vehicle classifications without disturbing existing logic.
2. **Mathematical Robustness**:
   - Delivery van entered at 10:00 AM ($10 \in [9, 17)$) for 60 minutes: Charged $1 \text{ hour} \times \text{Rs } 60 = \text{Rs } 60.0$.
   - E-Bike parked for 90 minutes: Charged flat Rs 20.0.
   - Visitor with One-Day Pass: Charged Rs 0.0.
3. **Jagged Layout Flexibility**:
   - Layout `{ 2, 3, 1, 2, 2 }` accommodates exactly 10 vehicles across 5 levels without allocating unused memory.

---

## 3. Source Code & Verification

### Source File
- [`DesignChallenge.java`](file:///Task12/DesignChallenge.java)

### Compilation and Execution
```bash
cd Task12
javac DesignChallenge.java
java DesignChallenge
```

### Expected Output
```text
TN10EB1234 parked at floor 1, slot 1
TN20DV5678 parked at floor 1, slot 2
E-bike flat fee: Rs 20.0
Delivery van fee at 10 AM: Rs 60.0
Visitor one-day pass fee: Rs 0.0
```

---

## 4. Viva Voce Questions & Answers
1. **Q: How does the Open-Closed Principle (OCP) apply to the addition of `DeliveryVan`?**  
   **A:** OCP states that software entities should be open for extension but closed for modification. We extended the system by creating a new `DeliveryVan` class with its own peak-hour pricing calculation without altering or risking regression bugs in the `TwoWheeler` or `Car` classes.

2. **Q: How does the jagged array support Floor 3 having only 1 slot while Floor 2 has 3 slots?**  
   **A:** When initializing `new String[5][]`, each row `slots[f]` is instantiated as a distinct 1D array of length `slotsPerFloor[f]`. Floor 2's array has length 3, while Floor 3's array has length 1. Each row's `.length` is respected during allocation loops.
