# Task 03: Design the Control Logic

## 1. Objective
Design and implement the algorithmic control flow for:
1. First-fit parking slot allocation across multi-floor jagged facilities.
2. Boundary-safe slot release with validation.
3. Parking fee calculation with ceiling hour logic.

---

## 2. Algorithms and Pseudocode

### 2.1 First-Fit Slot Allocation Algorithm
The allocation algorithm searches linearly across floors and slots until the first unreserved (`null`) bay is encountered.

```text
ALGORITHM AllocateSlot(vehicleNo)
INPUT: vehicleNo (non-empty String)
OUTPUT: int[] array [floorIndex, slotIndex] or null if facility is full

BEGIN
    FOR floor <- 0 TO (slots.length - 1) DO
        FOR slot <- 0 TO (slots[floor].length - 1) DO
            IF slots[floor][slot] IS NULL THEN
                slots[floor][slot] <- vehicleNo
                RETURN [floor, slot]  // Immediate return stops search
            END IF
        END FOR
    END FOR
    RETURN NULL  // No free slot found across all floors
END
```

### 2.2 Boundary-Safe Slot Release Algorithm
Releasing a slot requires guarding against three invalid boundary conditions:
1. Floor index out of bounds ($floor < 0$ or $floor \ge \text{slots.length}$).
2. Slot index out of bounds ($slot < 0$ or $slot \ge \text{slots}[floor].\text{length}$).
3. Double-release / Vacant release ($\text{slots}[floor][slot] == \text{null}$).

```text
ALGORITHM ReleaseSlot(floor, slot)
INPUT: floor (int), slot (int)
OUTPUT: boolean (true if successfully released, false otherwise)

BEGIN
    IF floor < 0 OR floor >= slots.length THEN
        RETURN FALSE
    END IF
    
    IF slot < 0 OR slot >= slots[floor].length THEN
        RETURN FALSE
    END IF
    
    IF slots[floor][slot] IS NULL THEN
        RETURN FALSE  // Slot was not occupied; prevent double-release
    END IF
    
    slots[floor][slot] <- NULL  // Mark slot as available
    RETURN TRUE
END
```

### 2.3 Fee Calculation Logic
```text
ALGORITHM CalculateFee(minutes, ratePerHour)
INPUT: minutes (int), ratePerHour (double)
OUTPUT: fee (double)

BEGIN
    IF minutes <= 0 THEN
        RETURN 0.0
    END IF
    hours <- (minutes + 59) / 60
    RETURN hours * ratePerHour
END
```

---

## 3. Control Flow Mechanics: `break`, `continue`, and `return`

- **`return` in Allocation**: When a vacant slot is found, `return new int[]{f, s}` immediately exits both nested loops and transfers control back to the caller with the allocated coordinates. This eliminates the need for boolean flags or complex outer loop break labels.
- **`return` in Validation**: Guard clauses return early (`return false`) whenever an invalid index or vacant slot is encountered, keeping the method flat and avoiding nested `if-else` blocks.
- **Edge Conditions Handled**:
  - Facility Full: If nested loops complete without hitting an empty slot, `return null` safely signals capacity exhaustion.
  - Double Release: If `release(0, 1)` is called twice in succession, the second call detects `slots[floor][slot] == null` and returns `false`.
  - Out of Bounds: Negative indices and non-existent floor numbers (e.g., `release(5, 0)`) are intercepted before array indexing occurs, preventing `ArrayIndexOutOfBoundsException`.

---

## 4. Alternative Architectural Approaches & Complexity

### Approach A: Linear Scan (Implemented)
- **Time Complexity**: Worst-case $O(N)$ where $N = \sum S_f$ total slots (when facility is nearly full or full).
- **Space Complexity**: $O(1)$ auxiliary memory.
- **Evaluation**: Extremely lightweight, no secondary data structure to keep in sync. Ideal for small to medium campus parking lots.

### Approach B: Free-Slot Stack / Queue
- Pre-populate a `Stack<int[]>` with all available slot coordinates at startup.
- Allocation: Pop from stack $\rightarrow O(1)$.
- Release: Push back to stack $\rightarrow O(1)$.
- **Trade-off**: Requires $O(N)$ extra memory to store coordinate pairs, and extra logic to prevent duplicate pushes if release is mismanaged.

---

## 5. Source Code & Verification

### Source File
- [`ParkingFacility.java`](file:///Task03/ParkingFacility.java)

### Compilation and Execution
```bash
cd Task03
javac ParkingFacility.java
java ParkingFacility
```

### Program Output
```text
[0, 0]
[0, 1]
[1, 0]
null
true false false
[0, 1]
```

### Output Explanation
1. `TN01AB1111` allocated at `[0, 0]` (Floor 0, Slot 0).
2. `TN02CD2222` allocated at `[0, 1]` (Floor 0, Slot 1).
3. `TN03EF3333` allocated at `[1, 0]` (Floor 1, Slot 0).
4. `TN04GH4444` attempt returns `null` because all 3 slots are occupied.
5. `release(0, 1)` returns `true` (slot vacated).
6. Second `release(0, 1)` returns `false` (slot already free).
7. `release(5, 0)` returns `false` (floor 5 does not exist).
8. `TN04GH4444` re-attempt succeeds at `[0, 1]`.

---

## 6. Viva Voce Questions & Answers
1. **Q: How does the `allocate()` method avoid searching remaining floors once a slot is found?**  
   **A:** By using an immediate `return new int[] { f, s };`, the method exits immediately, terminating all nested loops without executing unnecessary iterations.

2. **Q: Why does `release()` check boundary conditions in a specific order?**  
   **A:** If `floor` is out of bounds, accessing `slots[floor].length` would throw an `ArrayIndexOutOfBoundsException`. Checking `floor` first guarantees safe short-circuit evaluation.
