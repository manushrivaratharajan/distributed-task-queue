# PROJECT_PROGRESS.md

## Distributed Task Queue and Job Processing System

**Last updated:** 24 December 2026  
**Purpose:** Primary source of truth for project progress when continuing work in another conversation.

---

## 1. Project Objective

Build an educational, production-inspired task queue and job-processing backend using Java, Spring Boot and MySQL, with RabbitMQ as a later extension.

The intended system will accept computational tasks, store task information, queue work, execute tasks asynchronously using workers, support priority scheduling, track task status, and handle failures and retries.

This is an educational MVP. It is not yet a production-scale or genuinely distributed deployment. The current implementation is a single-process, in-memory Java prototype.

## 2. Technology Plan and Current Position

| Area | Planned technology | Current position |
|---|---|---|
| Language | Java | Used in the core implementation |
| Queue | `BlockingQueue`, `PriorityBlockingQueue` | Implemented and tested |
| Worker execution | `Runnable`, `ExecutorService` | Implemented and tested with three worker threads |
| Scheduling | Priority comparator and sequence numbers | Implemented and tested |
| Retry coordination | Attempt counter, re-enqueue, `CountDownLatch` | Implemented and tested in the console demonstration |
| Backend | Spring Boot | Not started |
| REST APIs | Spring Web | Not started |
| Database | MySQL | Not started |
| Persistence | Spring Data JPA / Hibernate | Not started |
| Message broker | RabbitMQ | Not started |
| API testing | Postman | Not started |
| Automated testing | JUnit, Mockito | Not started |
| Version control | Git, GitHub | Repository is on `main`; latest progress update needs committing/pushing |
| Containerisation | Docker | Stretch goal; not started |

## 3. Current Architecture and Data Flow

### Current implemented prototype

```text
Main (task producer / coordinator)
        |
        v
PriorityBlockingQueue<Task>
        |
        +------ Worker 1 (ExecutorService thread)
        +------ Worker 2 (ExecutorService thread)
        +------ Worker 3 (ExecutorService thread)
                    |
                    v
              Task execution
                    |
          Update in-memory task status
                    |
          Retry failed task if eligible
```

`Main` creates tasks and inserts them into one shared `TaskQueue`. Three `Worker` runnables are submitted to a fixed-size `ExecutorService`. Each worker repeatedly takes a task, executes it, and continues until it receives a Poison Pill.

### Intended future architecture

`Client → Spring Boot REST API → Task Service → MySQL → Task Queue / Broker → Workers → Task execution → Status update`

The REST API, database, persistence layer and RabbitMQ are not implemented yet.

## 4. Implemented Source Files

Current source layout:

```text
src/
├── Task.java
├── TaskQueue.java
├── Worker.java
└── Main.java
```

### 4.1 `Task.java`

The `Task` class represents a unit of work.

Implemented task data and behaviour:
- Task ID, task type, integer input and priority.
- `TaskStatus` enum with `PENDING`, `PROCESSING`, `COMPLETED`, `FAILED` and `RETRY_PENDING`.
- Sequence number used to preserve insertion order among tasks with equal priority.
- Attempt counter, initially zero.
- Maximum attempts set to three.
- A Poison Pill marker, used as a worker-shutdown signal.
- Priority comparator: higher numeric priority is ordered first; equal-priority tasks are ordered by lower/earlier sequence number. Poison Pills are ordered after normal tasks.

The attempt counter is incremented when a worker starts an attempt. Therefore, `maxAttempts = 3` means three total attempts (the initial attempt plus up to two retries), not three retries in addition to the initial attempt.

### 4.2 `TaskQueue.java`

The queue uses a `PriorityBlockingQueue<Task>` with `Task.priorityComparator`.

Implemented methods:
- `addTask(Task task)`: assigns a new sequence number to normal tasks and inserts them into the queue. Re-enqueued retries receive a new sequence number.
- `getNextTask()`: calls `take()`, which blocks while the queue is empty and responds to thread interruption.
- `isEmpty()` and `getQueueSize()`.
- `displayQueue()` for displaying queued normal tasks.

`PriorityBlockingQueue` is thread-safe for its queue operations. Its iterator/display order is not guaranteed to be sorted; the comparator determines which element is returned by retrieval operations such as `take()`.

### 4.3 `Worker.java`

`Worker` implements `Runnable` and receives the shared `TaskQueue` and a `CountDownLatch` through its constructor.

Its run loop:
1. Waits for the next task using `taskQueue.getNextTask()`.
2. If interrupted while waiting, restores the interrupt flag with `Thread.currentThread().interrupt()` and exits the run method.
3. If it receives a Poison Pill, prints a termination message and exits.
4. Otherwise, executes the task and returns to the queue for more work.

Task execution:
- Sets status to `PROCESSING` and increments the attempt counter.
- Supports `FACTORIAL`, `FIBONACCI`, `PRIME` and `SUM` task types.
- On success, sets status to `COMPLETED` and decrements the completion latch.
- On exception, re-enqueues the task with `RETRY_PENDING` while attempts remain.
- When the maximum number of attempts has been reached, sets status to `FAILED` and decrements the completion latch.

**Current retry limitation:** all caught exceptions are retried, including permanent errors such as an unsupported task type. A later reliability improvement should distinguish retryable/transient failures from permanent failures.

### 4.4 `Main.java`

The console demonstration:
- Creates five tasks (IDs 101–105).
- Adds them to the shared priority queue.
- Creates a `CountDownLatch` with an initial count of five, representing the five original tasks reaching final states.
- Starts three worker runnables using `Executors.newFixedThreadPool(3)`.
- Waits with `completionLatch.await()` until each original task is either `COMPLETED` or permanently `FAILED`.
- Adds three Poison Pills, one for each worker.
- Shuts down the executor and waits for worker termination.
- Prints final task statuses, attempt counts and remaining queue size.

The latch is appropriate for this fixed-size demonstration. If tasks can be submitted dynamically after processing begins, this fixed initial count is not sufficient; completion coordination will need a different design.

## 5. Concepts Covered

### Queue and producer-consumer fundamentals
- Task queues separate task submission from task execution.
- Producer-consumer architecture.
- FIFO queues and priority queues.
- `BlockingQueue`, `LinkedBlockingQueue`, `PriorityBlockingQueue`, `offer()` and `take()`.
- `take()` blocks on an empty queue and can throw `InterruptedException`.

### Threads and concurrency
- Process versus thread.
- Threads share process resources while maintaining their own execution stacks/state.
- Concurrency versus parallelism.
- `Runnable` and `ExecutorService`.
- Fixed thread pools and multiple workers sharing one queue.
- Thread-safe queue operations.
- Interruption and restoring the interrupted status.
- Poison Pill shutdown.
- `shutdown()` versus `shutdownNow()`.
- `CountDownLatch`, `countDown()` and `await()`.
- Concurrent console output can interleave; print order is not a reliable representation of exact task retrieval or completion order.

### Scheduling and reliability
- Priority ordering using a comparator.
- Sequence numbers to break equal-priority ties.
- Non-preemptive scheduling: a higher-priority task arriving later does not interrupt a task already executing.
- Task lifecycle and retry state transitions.
- Maximum attempts and terminal failure.
- Why retries do not guarantee success.

## 6. Implementation and Testing Status

| Feature | Status | Evidence / notes |
|---|---|---|
| `Task` class | Implemented and tested | Task data, status enum, priority, sequence, attempts and Poison Pill marker |
| Basic FIFO queue | Implemented earlier | Initial `LinkedList` demonstration |
| Blocking queue | Implemented and tested | `take()`-based blocking retrieval |
| Computational task types | Implemented and tested | Factorial, Fibonacci, prime generation and sum |
| Continuous worker loop | Implemented and tested | Workers repeatedly retrieve tasks until Poison Pill |
| Multiple worker threads | Implemented and tested | Three workers submitted to a fixed thread pool of size three |
| Concurrent execution | Implemented and tested | Console output showed overlapping worker activity |
| Priority scheduling | Implemented and tested | `PriorityBlockingQueue` with descending priority comparator |
| Equal-priority ordering | Implemented | Sequence number breaks ties; retry gets a new sequence number |
| Task lifecycle | Implemented and tested | Tasks reached `COMPLETED` or `FAILED`; retries use `RETRY_PENDING` |
| Failure handling | Implemented and tested | Unsupported task type did not terminate the worker |
| Automatic retries | Implemented and tested | Failed task was re-enqueued until max attempts |
| Maximum attempt limit | Implemented and tested | Invalid task 105 reached `FAILED` after three attempts |
| Poison Pill shutdown | Implemented and tested | Three workers terminated; queue ended empty |
| Interruption handling | Implemented in code and explained | Worker restores interrupt status and exits when interrupted during `take()` |
| Spring Boot / REST APIs | Not started | Phase 3 |
| MySQL persistence / JPA | Not started | Phase 4 |
| Persistent execution history | Not started | Not available; task data is in memory only |
| Retry classification / backoff | Not started | Current implementation retries all caught exceptions immediately |
| RabbitMQ | Not started | Later extension |
| JUnit / Mockito tests | Not started | Current verification is a manual console run |
| Docker | Not started | Optional stretch goal |

### Latest successful manual run — 24 December 2026

The user ran:

```powershell
javac *.java
java Main
```

from the `src` directory. Compilation succeeded and the program completed.

Observed final results:

```text
101: COMPLETED | Attempts: 1
102: COMPLETED | Attempts: 1
103: COMPLETED | Attempts: 1
104: COMPLETED | Attempts: 1
105: FAILED | Attempts: 3

Remaining tasks: 0
```

The tasks were:
- 101: `FACTORIAL(5)` → 120, completed in one attempt.
- 102: `FIBONACCI(6)` → first six values printed, completed in one attempt.
- 103: `PRIME(10)` → 2, 3, 5, 7, completed in one attempt.
- 104: `SUM(5)` → 15, completed in one attempt.
- 105: `INVALID` → unsupported task type; retried and permanently failed after three attempts.

All three workers printed their termination message and the remaining queue size was zero.

**Testing scope:** This is a successful manual console demonstration, not yet an automated unit/integration or stress test. The output also showed interleaved console lines because workers execute concurrently.

## 7. Known Limitations and Engineering Notes

1. **Not yet distributed:** All workers and the queue run inside one Java process on one machine.
2. **In-memory only:** Tasks and attempt counts are lost when the application exits or crashes.
3. **No database durability:** No MySQL persistence, transaction handling or recovery after restart.
4. **No REST API:** Tasks are currently created in `Main`, not submitted by external clients.
5. **Retry policy is basic:** Every caught exception is retried immediately, even when the error is permanent. No backoff or retry classification exists.
6. **Fixed completion latch:** `CountDownLatch(5)` matches the five tasks in the demo. It does not support arbitrary dynamic task submission without redesign.
7. **Integer overflow:** Factorial and Fibonacci use `int`, so sufficiently large values overflow.
8. **No result persistence:** Results are printed rather than stored as task data.
9. **Priority scheduling is non-preemptive:** A running task is not interrupted when a higher-priority task arrives.
10. **Priority queue display:** Iterating over `PriorityBlockingQueue` does not promise sorted display order; retrieval order is comparator-based.
11. **Manual testing only:** No JUnit/Mockito test suite or concurrent stress testing has been added yet.

## 8. Current Milestone and Next Steps

**Current milestone:** Phase 2 — Core Java queue and worker implementation is substantially complete and has passed the latest manual console demonstration.

Next steps:
1. Commit and push this updated progress document and any pending source changes to the GitHub repository.
2. Review the final Java implementation and document any remaining design issues.
3. Begin Phase 3: Spring Boot fundamentals.
4. Learn the purpose of Spring Boot, IoC and dependency injection before implementing controllers and services.
5. Build REST endpoints for task submission and task status retrieval.
6. Integrate the existing task-processing logic with the Spring Boot application without prematurely introducing RabbitMQ.
7. Proceed to MySQL/JPA persistence in Phase 4.

Do not mark Spring Boot, REST APIs, MySQL, RabbitMQ or automated testing as implemented until they are actually built and verified.

## 9. GitHub Repository

Repository: `https://github.com/manushrivaratharajan/distributed-task-queue`  
Branch: `main`  
Remote: `origin` (HTTPS)  
Local Windows repository path previously used:

```text
C:\Users\manus\OneDrive\Desktop\Distributed task queue\distributed-task-queue
```

The updated progress file belongs at the repository root, alongside `README.md`.

Suggested commit message:

```text
docs: update progress through core Java retries
```

From the repository root, inspect and commit the changes:

```powershell
git status
git add PROJECT_PROGRESS.md src/
git status
git commit -m "docs: update progress through core Java retries"
git push origin main
```

Review the second `git status` output before committing. If it lists unexpected files, do not include them. If `src/` has no changes, Git will stage only the progress document. After pushing, verify with:

```powershell
git status
git log -1 --oneline
```

The latest commit should appear and the working tree should be clean (unless there are intentionally uncommitted files).

## 10. Instructions for Continuing in a New Chat

- Read this file first and treat it as the current progress reference.
- Distinguish clearly between discussed, implemented, and tested features.
- The Core Java console implementation has been manually compiled and run successfully as described above.
- Spring Boot, REST APIs, MySQL, JPA, RabbitMQ and automated tests are still pending.
- Continue with Spring Boot fundamentals, one concept at a time, before writing the backend code.
- The user prefers efficient progress, but explain unfamiliar concepts and important design decisions clearly.
- Ask one useful understanding question at a time; do not turn every small step into a long quiz.
- Provide complete code when explicitly requested, and explain important changes.

**Primary objective:** Help the student independently understand, design, implement, debug and explain the system—not merely assemble code.
