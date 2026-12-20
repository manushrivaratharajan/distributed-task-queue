# Distributed Task Queue and Job Processing System

A Java-based asynchronous task processing system designed to execute computationally intensive tasks using multiple worker threads, priority-based scheduling, and persistent task management.

## Overview

Applications often receive computationally expensive requests that can take considerable time to complete.

Executing these tasks synchronously can increase response times and put unnecessary pressure on application servers.

This project explores how task queues and asynchronous processing can address this problem by separating task submission from task execution.

Clients submit computational tasks through REST APIs. The application stores task information, places tasks into a processing queue, and assigns them to worker threads for asynchronous execution.

The system will initially use Java concurrency utilities and will progressively evolve towards a distributed architecture using RabbitMQ.

## Objectives

- Understand and implement asynchronous task processing.
- Develop a concurrent task queue using Java.
- Implement multiple worker threads.
- Explore priority-based task scheduling.
- Build REST APIs using Spring Boot.
- Integrate MySQL for persistent task storage.
- Implement task lifecycle and failure management.
- Explore message brokers and distributed processing.

## Planned Features

- Computational task submission.
- Unique task identification.
- FIFO and priority-based scheduling.
- Multiple concurrent workers.
- Asynchronous task execution.
- Task status tracking.
- Failure detection and retry mechanisms.
- Execution history.
- REST API integration.
- Persistent task storage.
- RabbitMQ integration.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Spring Boot | Backend and REST APIs |
| MySQL | Persistent task storage |
| Java Collections | Queue and priority queue |
| ExecutorService | Worker thread management |
| Spring Data JPA | Database integration |
| RabbitMQ | Message broker |
| JUnit | Testing |
| Mockito | Mock-based testing |
| Postman | API testing |
| Git & GitHub | Version control |

## Planned Architecture

```text
             CLIENT
                |
                v
          Spring Boot API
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

*Note: This represents the intended architecture. Components will be implemented incrementally.*

## Computational Tasks

The initial implementation will support predefined computational tasks:

- Factorial calculation.
- Fibonacci number generation.
- Prime number generation.
- Sorting large arrays.
- Matrix multiplication.

## Development Roadmap

1. Architecture and system fundamentals.
2. Core Java task queue implementation.
3. Multithreading and concurrent workers.
4. Priority-based scheduling.
5. Spring Boot REST API development.
6. MySQL integration.
7. Task lifecycle and failure handling.
8. RabbitMQ integration.
9. Testing and performance evaluation.
10. Documentation and interview preparation.

## Project Status

**Current Stage:** Initial project setup and architecture learning.

The project is currently under development. Features listed above are planned and should not be considered implemented.

## Learning Objectives

This project is also an exploration of fundamental computer science concepts:

- Data Structures and Algorithms.
- Operating Systems and concurrency.
- Database Management Systems.
- Computer Networks.
- Distributed Systems.

The goal is to understand the engineering principles behind task processing systems and implement them incrementally.

## Future Improvements

- Message persistence and recovery.
- Dead-letter queues.
- Improved fault tolerance.
- Docker-based deployment.
- Performance benchmarking.
- Horizontal scaling.

## License

This project is licensed under the MIT License.