# System Architecture

## 1. Overview

The Distributed Task Queue and Job Processing System separates task submission from task execution.

Clients submit computational tasks, which are stored and processed asynchronously by worker threads.

## 2. Initial Architecture

```text
              CLIENT
                 |
                 v
          REST API Layer
                 |
                 v
            Task Service
                 |
                 v
          MySQL Database
                 |
                 v
             Task Queue
                 |
          +------+------+
          |      |      |
          v      v      v
        Worker Worker Worker
          1      2      3
          |      |      |
          +------+------+
                 |
                 v
          Task Execution
                 |
                 v
        Update Task Status
```

*This is the proposed architecture, not the currently implemented system.*

## 3. Component Responsibilities

### Client
- Submits computational tasks.
- Receives task identifiers.
- Checks execution status.

### REST API
- Accepts HTTP requests.
- Validates task information.
- Returns appropriate responses.

### Task Service
- Coordinates task submission.
- Manages task information.
- Communicates with the queue and database.

### Database
- Stores task information.
- Maintains execution status.
- Records retry information.

### Task Queue
- Holds tasks waiting for execution.
- Supports priority-based scheduling.

### Workers
- Retrieve tasks.
- Execute computational operations.
- Update execution status.
- Handle failures.

## 4. Task Lifecycle

```text
PENDING
   |
   v
PROCESSING
   |
   +----------> COMPLETED
   |
   +----------> FAILED
                  |
                  v
             RETRY_PENDING
                  |
                  v
              PROCESSING
```

## 5. Computational Task Types

Initial task types:

- Factorial calculation.
- Fibonacci generation.
- Prime number generation.
- Array sorting.
- Matrix multiplication.

## 6. Architectural Evolution

The system will evolve through three major stages:

**Stage 1: Standalone Java Application**

In-memory queue and multiple Java worker threads.

**Stage 2: Spring Boot Backend**

REST APIs, MySQL persistence and task lifecycle management.

**Stage 3: Distributed Processing**

RabbitMQ integration and exploration of multiple worker instances.

## 7. Important Design Considerations

- Thread safety.
- Priority scheduling.
- Database consistency.
- Task failure recovery.
- Duplicate task execution.
- Worker scalability.
- Message delivery guarantees.  