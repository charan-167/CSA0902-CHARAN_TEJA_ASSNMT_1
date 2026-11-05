# Task 11: Implement, Test and Defend the Design

## 1. Objective
Implement, test, and defend an end-to-end working implementation of the Campus Smart-Parking System:
- Implement core parking operations: vehicle registration, slot allocation, ticket issuance, duration-based billing, slot release, and double-release guard.
- Formulate a structured verification test plan.
- Perform daily financial collection auditing.
- Defend the design architecture against Object-Oriented principles.

---

## 2. Integrated System Architecture

The implementation brings together all foundational concepts:
1. `ParkingVehicle`: Encapsulates vehicle registration number, category type, and vehicle-specific hourly billing rate.
2. `ParkingTicket`: Generates monotonic sequential ticket numbers tied to a specific parked vehicle and slot coordinate.
3. `ParkingFacilitySimple`: Coordinates slot state management, linear slot scanning, capacity enforcement, and validated slot vacating.
4. `SmartParkingSystem`: Simulates end-to-end campus traffic, tests full-capacity boundaries, calculates revenues, and attempts invalid releases.

---

## 3. Comprehensive Verification Test Plan

| Test Case ID | Test Scenario | Input Data | Expected Output | Actual Output | Status |
|---|---|---|---|---|---|
| **TC-01** | Park a two-wheeler in an empty facility | `TwoWheeler ("TN01AB1111")` | Allocated Slot 1, Ticket #1 | Allocated Slot 1, Ticket #1 | **PASS** |
| **TC-02** | Park a car when Slot 1 is taken | `Car ("TN02CD2222")` | Allocated Slot 2, Ticket #2 | Allocated Slot 2, Ticket #2 | **PASS** |
| **TC-03** | Park third vehicle when capacity is 2 | `Car ("TN03EF3333")` | Allocation returns `null` (Capacity Full) | `Third vehicle allocated: false` | **PASS** |
| **TC-04** | Duration billing for 61 minutes (Two-Wheeler) | $61 \text{ mins at Rs } 10/\text{hr}$ | Charged 2 full hours = Rs 20.0 | `Bike fee: Rs 20.0` | **PASS** |
| **TC-05** | Duration billing for 60 minutes (Car) | $60 \text{ mins at Rs } 30/\text{hr}$ | Charged 1 full hour = Rs 30.0 | `Car fee: Rs 30.0` | **PASS** |
| **TC-06** | Total Revenue Auditing | Rs 20.0 (Bike) + Rs 30.0 (Car) | Total Collection = Rs 50.0 | `Total collection: Rs 50.0` | **PASS** |
| **TC-07** | Release a valid occupied slot | Slot 1 | Slot vacated, returns `true` | `Release slot 1: true` | **PASS** |
| **TC-08** | Attempt double-release on vacant slot | Slot 1 again | Release rejected, returns `false` | `Release slot 1 again: false` | **PASS** |

---

## 4. Daily Revenue Calculation Trace
- **Vehicle 1 (Two-Wheeler `TN01AB1111`)**:
  - Duration: 61 minutes.
  - Billed Hours: $(61 + 59) / 60 = 120 / 60 = 2$ hours.
  - Rate: Rs 10.0 / hour.
  - Subtotal: $2 \times 10.0 = \text{Rs } 20.0$.
- **Vehicle 2 (Car `TN02CD2222`)**:
  - Duration: 60 minutes.
  - Billed Hours: $(60 + 59) / 60 = 119 / 60 = 1$ hour.
  - Rate: Rs 30.0 / hour.
  - Subtotal: $1 \times 30.0 = \text{Rs } 30.0$.
- **Monthly Pass Holder Exemption**:
  - Registered student/staff with valid monthly pass: Rs 0.0.
- **Total Campus Revenue**:
  $$\text{Total Collection} = \text{Rs } 20.0 + \text{Rs } 30.0 = \text{Rs } 50.0$$

---

## 5. Defense of the Design (OOP Principles)

1. **Encapsulation**:
   - Ticket numbers, vehicle attributes, and slot arrays are `private final` fields. State changes can only occur through controlled methods (`park()`, `leave()`, `calculateFee()`).
2. **Cohesion & Single Responsibility**:
   - `ParkingVehicle` knows only how to compute vehicle-specific fee amounts.
   - `ParkingTicket` represents a single transaction token.
   - `ParkingFacilitySimple` manages array indexing and occupancy flags.
3. **Robustness & Error Resilience**:
   - The facility protects against double-release and out-of-bound errors without throwing unhandled exceptions.
4. **Current Limitations & Future Enhancements**:
   - **In-Memory Storage**: Current state resides in RAM arrays and is lost if the JVM process terminates. An enterprise upgrade would integrate an RDBMS (e.g., PostgreSQL) with JDBC/JPA.
   - **Concurrency**: Concurrent gate arrivals would require thread-safe synchronization (`synchronized` blocks or `AtomicInteger`).

---

## 6. Source Code & Verification

### Source File
- [`SmartParkingSystem.java`](file:///Task11/SmartParkingSystem.java)

### Compilation and Execution
```bash
cd Task11
javac SmartParkingSystem.java
java SmartParkingSystem
```

### Expected Output
```text
Bike ticket: 1, slot: 1
Car ticket: 2, slot: 2
Third vehicle allocated: false
Bike fee for 61 minutes: Rs 20.0
Car fee for 60 minutes: Rs 30.0
Total collection: Rs 50.0
Release slot 1: true
Release slot 1 again: false
```

---

## 7. Viva Voce Questions & Answers
1. **Q: How does the system handle an attempt to park when all slots are full?**  
   **A:** The `park()` method checks all elements of the `occupied[]` boolean array. If no slot has `occupied[i] == false`, the method terminates the loop and returns `null`, indicating that the facility is full.

2. **Q: Why does the second call to `facility.leave(1)` return `false`?**  
   **A:** Because the first call sets `occupied[0] = false` and `tickets[0] = null`. When the second call checks `!occupied[index]`, it evaluates to `true` and immediately returns `false`, preventing double-vacation bugs.
