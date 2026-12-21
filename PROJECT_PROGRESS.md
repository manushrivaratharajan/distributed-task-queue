# PROJECT_PROGRESS.md

## Distributed Task Queue and Job Processing System

**Last updated:** 21 December 2026  
**Purpose:** This file is the source of truth for project progress when continuing work in a new conversation.

---

## 1. Project Objective

Build an educational, production-inspired Distributed Task Queue and Job Processing System using Java, Spring Boot and MySQL, with RabbitMQ as a later extension.

The system is intended to:

1. Accept computational tasks.
2. Store task information.
3. Place submitted tasks into a queue.
4. Execute tasks asynchronously using workers.
5. Support priority-based scheduling.
6. Track task lifecycle and execution status.
7. Handle task failures and retries.
8. Eventually support message-broker-based processing with RabbitMQ.

This is an educational MVP. It should not be described as production-scale infrastructure.

## 2. Technology Plan

| Area | Planned technology | Current position |
|---|---|---|
| Language | Java | In use |
| Initial queue | Java Collections / `BlockingQueue` | Basic queue and BlockingQueue version developed |
| Worker execution | Java methods, then threads / `ExecutorService` | Single-worker sequential execution |
| Backend | Spring Boot | Not started |
| Database | MySQL | Not started |
| Persistence | Spring Data JPA / Hibernate | Not started |
| Message broker | RabbitMQ | Not started |
| API testing | Postman | Not started |
| Testing | JUnit, Mockito | Not started |
| Version control | Git, GitHub | Repository cloned; progress-file push pending |
| Containerisation | Docker | Stretch goal; not started |

## 3. Current Architecture and Scope

The eventual architecture is:

`Client → REST API → Task Service → Database → Task Queue → Worker(s) → Task Execution → Status Update`

The current implementation is deliberately smaller:

`Main.java → TaskQueue → Worker → execute computational task`

At this stage:
- There is one in-memory queue.
- There is one Worker object.
- The worker is invoked sequentially from `Main`.
- There is no REST API, database, Spring Boot, or RabbitMQ.
- Multiple worker threads and concurrent execution have **not** been implemented.

## 4. Implemented Code

The current standalone Java source files are:

```text
src/
├── Task.java
├── TaskQueue.java
├── Worker.java
└── Main.java
```

### 4.1 `Task.java`

A `Task` object currently contains:

| Field | Purpose |
|---|---|
| `taskId` (`int`) | Identifies the task in the current demonstration |
| `taskType` (`String`) | Selects the computation to execute |
| `input` (`int`) | Input to the computation |
| `priority` (`int`) | Reserved for future priority scheduling; not currently used by the FIFO queue |
| `status` (`String`) | Tracks the task's current state |

Implemented:
- Constructor accepting all five fields.
- Getters for all fields.
- `setStatus()` to update task status.

Current status values used:
- `PENDING`: task is waiting in the queue.
- `PROCESSING`: worker has retrieved the task and started execution.
- `COMPLETED`: execution succeeded.
- `FAILED`: execution raised an exception or the task type was unsupported.

These status changes are currently performed in the Worker code. Status is held in memory only.

### 4.2 `TaskQueue.java`

#### Earlier version
The first queue used:

```java
Queue<Task> queue = new LinkedList<>();
```

Methods:
- `addTask(Task task)` using `offer()`.
- `getNextTask()` using `poll()`.
- `isEmpty()`.
- `getQueueSize()`.

This was a basic FIFO queue. `poll()` returned `null` when the queue was empty. This version was used for the first working sequential demonstration.

#### Current BlockingQueue version

The queue was then changed to use:

```java
BlockingQueue<Task> queue = new LinkedBlockingQueue<>();
```

Current methods:
- `addTask(Task task)` uses `offer(task)`.
- `getNextTask()` uses `take()` and declares `throws InterruptedException`.
- `isEmpty()` uses `isEmpty()`.
- `getQueueSize()` uses `size()`.

Important behaviour:
- `offer()` inserts a task.
- `take()` retrieves and removes a task.
- If the queue is empty, `take()` waits instead of returning `null`.
- `LinkedBlockingQueue` supports safe queue operations when multiple threads eventually use it.

**Verification note:** The BlockingQueue version and its corresponding Worker/Main code have been provided in the conversation. The user has not explicitly confirmed running this latest version successfully yet. Do not mark this version as tested until the user confirms it.

### 4.3 `Worker.java`

The worker receives a `TaskQueue` through its constructor:

```java
public Worker(TaskQueue taskQueue) {
    this.taskQueue = taskQueue;
}
```

This means the worker uses the queue object supplied to it. A `static` queue field is not needed to share one queue between worker objects; multiple workers can receive the same queue reference later.

The current intended version:
1. Retrieves one task from `taskQueue.getNextTask()`.
2. Handles `InterruptedException` because `BlockingQueue.take()` can throw it.
3. Changes the task status to `PROCESSING`.
4. Reads the task input and task type.
5. Uses a `switch` statement to select the computation.
6. Marks successful execution `COMPLETED`.
7. Marks exceptions / unsupported task types `FAILED`.

Supported task types:

| Task type | Behaviour | Example |
|---|---|---|
| `FACTORIAL` | Calculates `n!` | `FACTORIAL(5) → 120` |
| `FIBONACCI` | Prints the first `n` Fibonacci numbers, starting with 0, 1 | `FIBONACCI(6) → 0 1 1 2 3 5` |
| `PRIME` | Prints prime numbers from 2 through `n` | `PRIME(10) → 2 3 5 7` |
| `SUM` | Calculates `1 + 2 + ... + n` | `SUM(5) → 15` |

The Worker currently executes **one task per call**. Continuous execution with `while (true)` was discussed but intentionally not adopted yet because the project has not reached the threads/concurrency learning stage.

### 4.4 `Main.java`

The demonstration creates four tasks:

```java
Task t1 = new Task(101, "FACTORIAL", 5, 3, "PENDING");
Task t2 = new Task(102, "FIBONACCI", 6, 2, "PENDING");
Task t3 = new Task(103, "PRIME", 10, 1, "PENDING");
Task t4 = new Task(104, "SUM", 5, 2, "PENDING");
```

It:
- Creates one `TaskQueue`.
- Adds all four tasks to the queue.
- Creates one Worker using that queue.
- Calls `executeTask()` four times.
- Prints the final status of each task and the remaining queue size.

For the current `BlockingQueue` implementation, all four tasks are added before the worker is called. Therefore, `take()` can retrieve each task immediately; it does not need to wait in this demonstration.

## 5. Concepts Covered So Far

The following concepts have been discussed:

- What problem a task queue solves.
- Synchronous versus asynchronous processing (introductory level).
- Producer-consumer architecture (introductory level).
- A task as a unit of work.
- FIFO queue behaviour.
- `Queue`, `LinkedList`, `offer()`, `poll()`, `peek()`, `size()` and `isEmpty()`.
- Why a worker receives a shared queue through constructor injection.
- Task types and dispatching with `switch`.
- Task lifecycle: `PENDING → PROCESSING → COMPLETED/FAILED`.
- Why a basic `LinkedList` queue is not appropriate for concurrent access.
- `BlockingQueue` and `LinkedBlockingQueue`.
- Difference between `poll()` and `take()`.
- Why `take()` can throw `InterruptedException`.
- The purpose of catching `InterruptedException`.
- The purpose of `Thread.currentThread().interrupt()` was introduced briefly, but thread fundamentals have not yet been taught.

## 6. Implementation and Testing Status

| Feature | Status | Notes |
|---|---|---|
| `Task` class | Implemented | Fields, constructor, getters and status setter |
| Basic FIFO queue using `LinkedList` | Implemented and used | Used in the first successful run |
| Single worker | Implemented and tested | Executes one task per method call |
| Factorial | Implemented and tested | Example input 5 produced 120 |
| Fibonacci | Code provided | Latest four-operation version not separately confirmed as run |
| Prime generation | Code provided | Latest four-operation version not separately confirmed as run |
| Sum | Code provided | Latest four-operation version not separately confirmed as run |
| Task status updates | Implemented and tested in initial run | All three initial factorial tasks reached `COMPLETED` |
| Four-task Main demonstration | Code provided | Expected outputs and statuses specified |
| BlockingQueue integration | Code provided | Latest version's successful execution is not yet confirmed |
| `InterruptedException` handling | Code provided and explained | Thread concepts intentionally deferred |
| Continuous worker loop | Discussed only | Not part of current implementation |
| Multiple workers / threads | Not started | Must study process and thread fundamentals first |
| Priority scheduling | Not started | `priority` field exists but is not used for ordering |
| Failure retries | Not started | Only basic `FAILED` status exists |
| Spring Boot / REST APIs | Not started | Later phase |
| MySQL persistence | Not started | Later phase |
| RabbitMQ | Not started | Stretch / later phase |
| Automated tests | Not started | JUnit / Mockito later |

### First successful test

The initial FIFO + single-worker factorial demonstration was run using:

```powershell
cd src
javac *.java
java Main
```

Observed output included:
- Task 101: factorial of 5 → 120.
- Task 102: factorial of 6 → 720.
- Task 103: factorial of 4 → 24.
- All three tasks ended with `COMPLETED`.

This test occurred before the BlockingQueue upgrade and before adding the other task types.

## 7. Known Limitations and Items to Revisit

1. **Priority is not implemented.** The current `LinkedBlockingQueue` preserves FIFO order; the `priority` field does not affect scheduling.
2. **In-memory only.** Tasks disappear when the program exits.
3. **Results are printed, not stored.** The `Task` class does not yet have a result field.
4. **Integer overflow.** Factorial and Fibonacci calculations use `int`; large inputs can overflow.
5. **Input validation is basic.** Negative and excessively large inputs have not been fully handled.
6. **Basic failure handling only.** No retry policy, retry count, or execution history exists.
7. **Blocking behaviour.** `take()` waits if the queue is empty. The current Main demonstration adds all tasks before processing.
8. **No concurrent worker execution yet.** Do not introduce multiple threads until process/thread/concurrency concepts have been taught.
9. **No graceful worker lifecycle yet.** Worker shutdown and interruption will be revisited when the relevant thread concepts are covered.

## 8. Next Learning and Development Steps

Continue in this order, without skipping fundamentals:

1. Confirm that the current BlockingQueue version compiles and runs.
2. Understand the current single-worker, one-task-per-call implementation.
3. Study process fundamentals.
4. Study threads and the difference between processes and threads.
5. Study concurrency versus parallelism.
6. Learn how Java creates and runs threads.
7. Then implement multiple workers sharing one queue.
8. Study race conditions and synchronization before introducing unsafe shared state.
9. Implement priority scheduling and understand the appropriate queue/comparator behaviour.
10. Continue with task lifecycle improvements, failures and retries.
11. Move to Spring Boot, REST APIs and MySQL only after the core Java queue/worker concepts are understood.
12. Introduce RabbitMQ later, after understanding the in-memory producer-consumer design.

## 9. GitHub Repository

Repository previously cloned:

`https://github.com/manushrivaratharajan/distributed-task-queue`

The local repository path previously used on the user's Windows machine:

```text
C:\Users\manus\OneDrive\Desktop\Distributed task queue\distributed-task-queue
```

The source files are under `src/`.

**Git status:** The user has not confirmed that the latest code or this progress document has been committed and pushed. After placing this file at the repository root, review the changes and push them.

Suggested commands from the repository root:

```powershell
git status
git add PROJECT_PROGRESS.md src/
git commit -m "docs: update project progress through BlockingQueue"
git push origin main
```

If the source files have not changed since the last commit, Git will only commit the progress document. Check `git status` before committing.

---

## 10. Instructions for Continuing in a New Chat

Use this file as the primary progress reference.

- First read `PROJECT_PROGRESS.md`.
- Do not assume a feature is implemented or tested unless its status above says so or the user confirms it.
- Continue from the next pending learning step.
- Teach one concept at a time, with fundamentals and examples before code.
- Do not jump into threads, continuous worker loops, Spring Boot, MySQL or RabbitMQ prematurely.
- The user prefers detailed, patient explanations but also wants steady progress.
- Ask one useful understanding question at a time; do not turn every small step into a long quiz.
- Let the user attempt core logic where appropriate, but provide complete code when explicitly requested.
