import java.util.concurrent.CountDownLatch;

public class Worker implements Runnable {

    private TaskQueue taskQueue;
    private CountDownLatch completionLatch;

    public Worker(TaskQueue taskQueue, CountDownLatch completionLatch) {

        this.taskQueue = taskQueue;
        this.completionLatch = completionLatch;
    }

    @Override
    public void run() {

        while (true) {

            Task task;

            try {
                task = taskQueue.getNextTask();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return;
            }

            // Check Poison Pill
            if (task.isPoisonPill()) {

                System.out.println("Worker terminating...");
                break;
            }

            executeTask(task);
        }
    }

    public void executeTask(Task task) {

        task.setStatus(Task.TaskStatus.PROCESSING);
        task.incrementAttemptCount();

        System.out.println(
                "\nExecuting Task: " + task.getTaskId()
        );

        System.out.println(
                "Task Type: " + task.getTaskType()
        );

        try {

            int n = task.getInput();

            switch (task.getTaskType()) {

                case "FACTORIAL":

                    if (n < 0) {
                        throw new IllegalArgumentException(
                                "Factorial cannot be negative."
                        );
                    }

                    int fact = 1;

                    for (int i = 1; i <= n; i++) {
                        fact *= i;
                    }

                    System.out.println("Result: " + fact);
                    break;

                case "FIBONACCI":

                    if (n < 0) {
                        throw new IllegalArgumentException(
                                "Fibonacci input cannot be negative."
                        );
                    }

                    int a = 0, b = 1;

                    System.out.print("Result: ");

                    for (int i = 0; i < n; i++) {

                        System.out.print(a + " ");

                        int next = a + b;
                        a = b;
                        b = next;
                    }

                    System.out.println();
                    break;

                case "PRIME":

                    if (n < 0) {
                        throw new IllegalArgumentException(
                                "Input cannot be negative."
                        );
                    }

                    System.out.print("Result: ");

                    for (int i = 2; i <= n; i++) {

                        boolean isPrime = true;

                        for (int j = 2; j * j <= i; j++) {

                            if (i % j == 0) {
                                isPrime = false;
                                break;
                            }
                        }

                        if (isPrime) {
                            System.out.print(i + " ");
                        }
                    }

                    System.out.println();
                    break;

                case "SUM":

                    if (n < 0) {
                        throw new IllegalArgumentException(
                                "Input cannot be negative."
                        );
                    }

                    int sum = 0;

                    for (int i = 1; i <= n; i++) {
                        sum += i;
                    }

                    System.out.println("Result: " + sum);
                    break;

                default:

                    throw new IllegalArgumentException(
                            "Unsupported task type: "
                                    + task.getTaskType()
                    );
            }

            // Successful execution
            task.setStatus(Task.TaskStatus.COMPLETED);

            completionLatch.countDown();

        } catch (Exception e) {

            System.out.println(
                    "Task failed: " + e.getMessage()
            );

            if (task.getAttemptCount() < task.getMaxAttempts()) {

                task.setStatus(Task.TaskStatus.RETRY_PENDING);

                System.out.println(
                        "Retrying task. Attempt: "
                                + task.getAttemptCount()
                );

                taskQueue.addTask(task);

            } else {

                task.setStatus(Task.TaskStatus.FAILED);

                System.out.println(
                        "Task permanently failed after "
                                + task.getAttemptCount()
                                + " attempts."
                );

                completionLatch.countDown();
            }
        }
    }
}