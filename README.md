Synchronization & Semaphores

A multi-threaded banking simulation in Java that demonstrates thread synchronization using `synchronized` blocks and semaphores (`java.util.concurrent.Semaphore`). The program simulates clients sending financial transactions across a network to servers, which process them against bank accounts.

---

## Project Structure

```
SyncronizationSemaphore/
├── Driver.java          # Entry point — spawns and joins all threads
├── Network.java         # Shared network buffer managed with semaphores
├── Client.java          # Sending/receiving client threads
├── Server.java          # Server threads that process transactions
├── Accounts.java        # Bank account data model (account number, type, balance)
├── Transactions.java    # Transaction data model (operation type, amount, status)
├── Config.java          # Toggle between Thread.yield() and pure busy-waiting
├── account.txt          # Input file: initial account data
├── transaction2.txt     # Input file: list of transactions to process
├── Test1_semaphore.txt       # Sample output: semaphore-based run
├── Test1_synchronized.txt    # Sample output: synchronized-based run
└── Test1_unsynchronized.txt  # Sample output: unsynchronized run
```

---

## How It Works

### Thread Roles

| Thread               | Description                                                                             |
| -------------------- | --------------------------------------------------------------------------------------- |
| `Network`            | Manages two circular buffers (incoming & outgoing) between clients and servers          |
| `Client (sending)`   | Reads transactions from file and calls `Network.send()`                                 |
| `Client (receiving)` | Calls `Network.receive()` to read processed results                                     |
| `Server 1 & 2`       | Call `Network.transferIn()`, process the transaction, then call `Network.transferOut()` |

### Synchronization Mechanisms

#### Semaphores (in `Network.java`)
Four semaphores control access to the two circular buffers:

| Semaphore  | Purpose                                                                     |
| ---------- | --------------------------------------------------------------------------- |
| `inEmpty`  | Tracks empty slots in the **incoming** buffer — acquired by `send()`        |
| `inFull`   | Tracks filled slots in the **incoming** buffer — acquired by `transferIn()` |
| `outEmpty` | Tracks empty slots in the **outgoing** buffer — acquired by `transferOut()` |
| `outFull`  | Tracks filled slots in the **outgoing** buffer — acquired by `receive()`    |

Semaphores replace busy-waiting loops; a thread blocks instead of spinning, which is correct, efficient, and race-condition-free.

#### `synchronized` (in `Server.java` / `Accounts.java`)
Account objects are locked individually during a transfer so that only the accounts **actually involved** are locked, allowing multiple independent transfers to proceed concurrently. Synchronizing the entire method would serialize all transfers unnecessarily.

---

## Configuration

`Config.java` has a single flag:

```java
public static final boolean ENABLE_YIELD = true;
```

| Value   | Behaviour                                                        |
| ------- | ---------------------------------------------------------------- |
| `true`  | Uses `Thread.yield()` to hint the scheduler during waiting loops |
| `false` | Pure busy-waiting (continuous loop with no yield)                |

---

## Input Files

### `account.txt`
Contains the initial state of all bank accounts loaded by the `Server` at startup.  
Format per line: `accountNumber accountType firstName lastName balance`

### `transaction2.txt`
Contains the list of transactions to be processed.  
Format per line: `accountNumber operationType amount`

---

## How to Run

### Prerequisites
- Java JDK 8 or later
- An IDE (e.g., IntelliJ IDEA) **or** command-line `javac`/`java`

### Compile & Run (Command Line)

```bash
# From the project root directory
javac *.java
java Driver
```

Output is redirected to `Test1_semaphore.txt` (as configured in `Driver.java`).  
To see output in the console, comment out the `PrintStream` redirection in `Driver.java`.

### Run in IntelliJ
1. Open the project folder in IntelliJ IDEA.
2. Set `Driver` as the main class.
3. Ensure `account.txt` and `transaction2.txt` are in the **working directory** (project root).
4. Run the project.

---

## Sample Output Files

| File                       | Description                                                   |
| -------------------------- | ------------------------------------------------------------- |
| `Test1_semaphore.txt`      | Output when semaphores are used (correct, no race conditions) |
| `Test1_synchronized.txt`   | Output when `synchronized` methods are used                   |
| `Test1_unsynchronized.txt` | Output without any synchronization (may show race conditions) |

---

## Key Concepts Demonstrated

- **Producer-Consumer problem** — solved using semaphores on circular buffers
- **Mutual exclusion** — fine-grained locking on individual account objects
- **Thread lifecycle** — `start()`, `join()`, and `run()` across multiple threads
- **Deadlock avoidance** — consistent lock ordering and semaphore pairing

---


