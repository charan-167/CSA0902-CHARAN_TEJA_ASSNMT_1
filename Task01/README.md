# Task 01: Understand the Problem and Identify the Objects

## 1. Problem Overview
The **Campus Smart-Parking System** is designed for educational institutions to automate parking space management across multi-level facilities. The system manages vehicular traffic, allocates parking slots efficiently, generates time-stamped digital tickets, calculates parking charges based on vehicle category and duration, accommodates user privileges (students, faculty, visitors), and ensures seamless exit processing.

---

## 2. System Inputs and Outputs

### System Inputs
- **Vehicle Registration Number** (`String`): Alphanumeric registration identifier (e.g., `"AP21AB1234"`).
- **Vehicle Type** (`String` / `Enum`): Type of vehicle (`TwoWheeler`, `Car`, `ElectricCar`).
- **User Role / Category** (`String`): Category of driver (`Student`, `Faculty`, `Visitor`).
- **Monthly Pass Status** (`boolean`): Indicates whether the user holds a valid campus parking pass.
- **Entry Timestamp** (`long` / `int`): Time when the vehicle entered the facility (minutes from midnight or epoch milliseconds).
- **Exit Timestamp** (`long` / `int`): Time when the vehicle departs.
- **Facility Capacity Configuration** (`int[]`): Array specifying the number of available slots per floor.

### System Outputs
- **Slot Allocation Coordinate**: Floor number and slot index (e.g., `Floor 1, Slot 2`).
- **Parking Ticket**: Unique sequential ticket number, vehicle details, assigned slot, and entry timestamp.
- **Parking Duration**: Total elapsed parking duration in minutes and billed hours.
- **Fee Assessment**: Total fee calculated according to hourly vehicle rates and discount/pass rules.
- **Facility Occupancy Status**: Current availability of slots per floor and overall capacity.

---

## 3. Candidate Classes and Responsibilities (Single Responsibility Principle)

| Candidate Class | Primary Responsibility | Key Attributes | Key Methods |
|---|---|---|---|
| `Vehicle` | Represents a vehicle entering the campus facility. | `regNo`, `vehicleType`, `owner` | `getRegNo()`, `getVehicleType()`, `getOwner()` |
| `User` | Represents the campus driver / permit holder. | `userId`, `name`, `userType`, `hasMonthlyPass` | `hasMonthlyPass()`, `getUserType()` |
| `ParkingSlot` | Represents a single physical parking bay. | `floorNumber`, `slotNumber`, `occupied`, `parkedVehicle` | `assignVehicle()`, `vacateSlot()`, `isOccupied()` |
| `ParkingTicket` | Encapsulates a parking transaction record. | `ticketId`, `vehicle`, `slot`, `entryTimeMinutes` | `getTicketId()`, `getVehicle()`, `getSlot()` |
| `ParkingFacility` | Manages overall slot allocation, release, and facility-wide state. | `slots[][]`, `capacity`, `activeTickets` | `allocate()`, `release()`, `displayOccupancy()` |

### Why These Classes are Needed
Each class adheres to the **Single Responsibility Principle (SRP)** from SOLID design principles:
- `ParkingSlot` manages the state of one individual bay without worrying about overall billing or ticket formatting.
- `ParkingFacility` orchestrates slot availability across floors without intruding into vehicle-specific properties.
- `ParkingTicket` links a vehicle to an allocated slot at a specific moment in time.
This modularity ensures that changes to billing rules or parking floor structures do not cause ripple effects across unrelated components.

---

## 4. Business Rules
1. **Slot Exclusivity**: A parking slot can accommodate exactly one vehicle at any given time.
2. **Sequential Uniqueness**: Every ticket issued must bear a strictly monotonically increasing, unique ticket identifier.
3. **Mandatory Registration**: No vehicle may enter without a valid, non-null registration string.
4. **Non-preemptive Allocation**: An occupied slot cannot be assigned to another vehicle until explicitly released.
5. **Immediate Slot Availability**: Upon successful checkout/release, the slot immediately transitions to available (`FREE`).
6. **Privilege & Fee Exemption**: Registered students and faculty possessing an active monthly pass are charged Rs 0; visitors and non-pass holders pay per vehicle hourly rates.
7. **Ceiling Billing Rule**: Parking duration is rounded up to the next full hour (any fractional started hour is billed as a full hour).

---

## 5. Architectural Evaluation: Object-Oriented Modeling vs. Parallel Arrays

| Evaluation Criteria | Object-Oriented Approach (`Vehicle`, `Slot`, `Ticket`) | Parallel Arrays (`String[] regNos`, `int[] floors`, `boolean[] occupied`) |
|---|---|---|
| **Data Cohesion** | **High**: Related data and behaviors are encapsulated within coherent objects. | **Poor**: Data is dispersed across multiple disconnected arrays linked only by index. |
| **Maintainability** | **High**: Adding new attributes (e.g., `batteryLevel`, `color`) requires modifying only the class definition. | **Low**: Adding an attribute requires creating, sizing, and updating a new array across all methods. |
| **Integrity & Synchronization** | **Guaranteed**: Invariants are enforced inside constructor and setters. | **Fragile**: Modifying or sorting one array without updating others causes data corruption. |
| **Search Time Complexity** | $O(N)$ for linear search across slots. | $O(N)$ for scanning an array. |
| **Memory Overhead** | Slight overhead due to object headers and reference pointers ($~16-24$ bytes per object). | Minimal contiguous primitive array storage. |
| **Extensibility** | Supports polymorphism, inheritance, and interfaces. | Cannot model hierarchies or polymorphism. |

---

## 6. Code Demonstration & Output

### Source File
- [`ProblemModelDemo.java`](file:///Task01/ProblemModelDemo.java)

### Compilation and Execution
```bash
cd Task01
javac ProblemModelDemo.java
java ProblemModelDemo
```

### Expected Output
```text
=== Task 01: Object-Oriented Domain Modeling Demo ===
Student [Charan Teja (ID: S101), Pass: true]
Visitor [Alex Kumar (ID: V202), Pass: false]
Floor 1, Slot 1 [OCCUPIED by AP21AB1234]
Floor 1, Slot 2 [OCCUPIED by TN09CD5678]
Ticket #1001 -> Vehicle: AP21AB1234 (TwoWheeler) at Floor 1 Slot 1
Ticket #1002 -> Vehicle: TN09CD5678 (Car) at Floor 1 Slot 2
After vacating slot 1: Floor 1, Slot 1 [FREE]
```

---

## 7. Viva Voce Questions & Answers
1. **Q: Why is an object-oriented model preferred over parallel arrays in commercial systems?**  
   **A:** Parallel arrays suffer from high coupling and risk index-desynchronization (if one array is updated or sorted incorrectly, all data gets scrambled). Object orientation encapsulates state and behavior into cohesive entities, enforcing data integrity and allowing easy extension through inheritance and polymorphism.

2. **Q: How does the Single Responsibility Principle apply to `ParkingSlot` and `ParkingFacility`?**  
   **A:** `ParkingSlot` is solely responsible for tracking the occupancy state of a single parking bay. `ParkingFacility` is responsible for coordinating multiple floors, locating free slots, and managing the overall facility layout.
