# Task 02: Choose the Data Representation

## 1. Objective
Identify, evaluate, and justify appropriate Java primitive and reference data types for each component of the Campus Smart-Parking System. Address multi-floor representation using jagged arrays and resolve integer division precision errors in parking duration calculation.

---

## 2. Data Types Justification Table

| Variable Name | Java Type | Category | Precision / Range | Justification |
|---|---|---|---|---|
| `floorNumber` | `int` | Primitive (32-bit signed) | $-2^{31}$ to $2^{31}-1$ | Floors are discrete, countable integers. |
| `slotNumber` | `int` | Primitive (32-bit signed) | $-2^{31}$ to $2^{31}-1$ | Slots are discrete indices within a floor. |
| `regNo` | `String` | Reference (Immutable Object) | Arbitrary string length | Alphanumeric representation containing state codes, letters, and numbers. |
| `entryTime` | `long` | Primitive (64-bit signed) | Milliseconds since Unix epoch | Storing exact epoch timestamps requires 64-bit precision to prevent overflow. |
| `durationMinutes` | `int` | Primitive (32-bit signed) | Discrete minutes | Daily parking durations rarely exceed a few thousand minutes, fitting well within `int`. |
| `ratePerHour` | `double` | Primitive (64-bit IEEE 754) | $\approx \pm 1.7 \times 10^{308}$ | Currency rates may have fractional denominations (e.g., Rs 10.50). |
| `isOccupied` | `boolean` | Primitive (1-bit logical) | `true` / `false` | Binary state indicating availability. |

---

## 3. Rectangular Array vs. Jagged Array (`String[][]`)

In physical parking structures, floors rarely have identical layouts:
- Ground floor often reserves space for administration, EV chargers, and disabled access (e.g., 3 slots).
- Floor 1 might be an open deck (e.g., 5 slots).
- Floor 2 might house mechanical equipment and have fewer bays (e.g., 2 slots).

### Rectangular 2D Array: `String[F][S_max]`
- Forces every floor to allocate memory for the maximum possible slot count $S_{max}$.
- Memory allocated: $F \times S_{max}$ references.
- **Problem**: For uneven layouts, wasted unused memory space:
  $$\text{Wasted Elements} = (F \times S_{max}) - \sum_{f=0}^{F-1} S_f$$

### Jagged 2D Array: `String[F][]`
- Dynamically allocates each 1D array row to the exact capacity needed:
  ```java
  int[] slotsPerFloor = { 3, 5, 2 };
  String[][] parkingGrid = new String[slotsPerFloor.length][];
  for (int f = 0; f < slotsPerFloor.length; f++) {
      parkingGrid[f] = new String[slotsPerFloor[f]];
  }
  ```
- Memory allocated: exactly $O(\sum S_f)$ references.
- Eliminates out-of-bounds phantom slots and accurately reflects physical facility geography.

---

## 4. Casting, Precision, and Integer Division Pitfalls

### The Integer Truncation Problem
In Java, dividing two integers performs **truncation toward zero**:
```java
int durationMinutes = 130;
int hours = durationMinutes / 60; // Result: 2 (10 minutes truncated and lost!)
```
Under campus business rules, **any started hour must be charged as a full hour**. Truncating 130 minutes to 2 hours causes revenue loss.

### Solution 1: Safe Integer Ceiling Formula
$$\text{hours} = \frac{\text{minutes} + 59}{60}$$
- If `minutes = 130`: $(130 + 59) / 60 = 189 / 60 = 3$ hours (Correct).
- If `minutes = 60`: $(60 + 59) / 60 = 119 / 60 = 1$ hour (Correct).
- If `minutes = 61`: $(61 + 59) / 60 = 120 / 60 = 2$ hours (Correct).
- **Advantage**: Fast, pure integer arithmetic; avoids floating-point roundoff issues.

### Solution 2: Explicit Cast with `Math.ceil()`
```java
int hours = (int) Math.ceil((double) durationMinutes / 60.0);
```
- Converts `durationMinutes` to `double`, computes floating-point quotient, applies `Math.ceil()`, and casts back to `int`.

---

## 5. Alternative Data Representations & Complexity Analysis

1. **Flattened 1D Array**:
   - Single array of size $N = \sum S_f$.
   - Requires offset tracking: `index = offset[floor] + slot`.
   - Complex index calculations, prone to off-by-one errors.
2. **`ArrayList<ArrayList<String>>`**:
   - Highly flexible dynamic sizing, but incurs object boxing overhead and indirection.
   - For a fixed physical facility, a jagged array `String[][]` offers optimal cache locality, memory efficiency, and $O(1)$ index access.

| Representation | Slot Access Time | Allocation Search Time | Memory Overhead |
|---|---|---|---|
| Rectangular `String[F][S]` | $O(1)$ | $O(F \times S_{max})$ | Wasted memory for variable floor sizes |
| **Jagged `String[F][]`** | $O(1)$ | $O(N)$ where $N = \sum S_f$ | **Optimal: Exact memory allocated** |
| 1D Flattened Array | $O(1)$ with offset table | $O(N)$ | Complex index translation |

---

## 6. Code Demonstration & Output

### Source File
- [`DataRepresentationDemo.java`](file:///Task02/DataRepresentationDemo.java)

### Compilation and Execution
```bash
cd Task02
javac DataRepresentationDemo.java
java DataRepresentationDemo
```

### Expected Output
```text
=== Task 02: Data Representation and Arithmetic Demo ===

Data Types & Values:
  Floor (int): 1
  Slot (int): 3
  Entry Time (long): 1714650000000 ms
  Duration (int): 130 minutes
  Rate (double): Rs 30.0
  Vehicle RegNo (String): AP21AB1234

Jagged Array Layout (Floors with Variable Capacities):
  Floor 0 (3 slots): [ AP21AB1234 | TN09CD5678 | FREE ]
  Floor 1 (5 slots): [ KA05EF9999 | FREE | FREE | FREE | FREE ]
  Floor 2 (2 slots): [ FREE | FREE ]

Time Calculation & Truncation Pitfalls:
  Test Duration: 130 minutes
  1. Truncated integer division (testMinutes / 60): 2 hrs -> Rs 60.0 (ERROR: Undercharged!)
  2. Safe integer ceiling ((testMinutes + 59) / 60): 3 hrs -> Rs 90.0 (CORRECT)
  3. Math.ceil((double) testMinutes / 60.0): 3 hrs -> Rs 90.0 (CORRECT)
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Why is a jagged array preferred over a standard 2D rectangular array for parking floors?**  
   **A:** A standard 2D rectangular array requires all rows to have equal column length, forcing every floor to be sized to the maximum capacity floor. This wastes heap memory on phantom slots. A jagged array allocates each floor's array to its exact physical slot capacity.

2. **Q: How does `(minutes + 59) / 60` safely round up without using `double` casting?**  
   **A:** By adding 59 to `minutes`, any value from 1 to 60 produces an integer quotient of 1, 61 to 120 produces 2, and 121 to 180 produces 3. This performs ceiling division purely in integer arithmetic without floating-point conversion overhead or rounding errors.
