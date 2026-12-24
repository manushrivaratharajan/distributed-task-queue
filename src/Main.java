import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        TaskQueue queue = new TaskQueue();

        // Create tasks
        Task t1 = new Task(
                101, "FACTORIAL", 5, 3, Task.TaskStatus.PENDING
        );

        Task t2 = new Task(
                102, "FIBONACCI", 6, 2, Task.TaskStatus.PENDING
        );

        Task t3 = new Task(
                103, "PRIME", 10, 1, Task.TaskStatus.PENDING
        );

        Task t4 = new Task(
                104, "SUM", 5, 2, Task.TaskStatus.PENDING
        );

        // Deliberately invalid task to test retries
        Task t5 = new Task(
                105, "INVALID", 5, 5, Task.TaskStatus.PENDING
        );

        // Add tasks to queue
        queue.addTask(t1);
        queue.addTask(t2);
        queue.addTask(t3);
        queue.addTask(t4);
        queue.addTask(t5);

        queue.displayQueue();

        // Number of tasks that must reach a final state
        CountDownLatch completionLatch = new CountDownLatch(5);

        // Create three workers
        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        // Start workers
        for (int i = 0; i < 3; i++) {
            executor.submit(new Worker(queue, completionLatch));
        }

        System.out.println("\nAll tasks submitted.");

        try {

            // Wait until all tasks reach COMPLETED or FAILED
            completionLatch.await();

            System.out.println("\nAll tasks have reached final states.");

            // Only now send Poison Pills
            for (int i = 0; i < 3; i++) {
                queue.addTask(new Task());
            }

            executor.shutdown();

            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {

                System.out.println("Workers did not terminate in time.");
                executor.shutdownNow();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }

        // Display final statuses
        System.out.println("\n----- FINAL TASK STATUSES -----");

        printTask(t1);
        printTask(t2);
        printTask(t3);
        printTask(t4);
        printTask(t5);

        System.out.println(
                "\nRemaining tasks: " + queue.getQueueSize()
        );
    }

    public static void printTask(Task task) {

        System.out.println(
                task.getTaskId()
                + ": " + task.getStatus()
                + " | Attempts: " + task.getAttemptCount()
        );
    }
}