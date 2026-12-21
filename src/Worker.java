public class Worker {

    private TaskQueue taskQueue;

    public Worker(TaskQueue taskQueue) {
        this.taskQueue = taskQueue;
    }

    public void executeTask() {

        Task task;

        try {
            task = taskQueue.getNextTask();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        task.setStatus("PROCESSING");

        System.out.println("\nExecuting Task: " + task.getTaskId());
        System.out.println("Task Type: " + task.getTaskType());

        try {

            int n = task.getInput();

            switch (task.getTaskType()) {

                case "FACTORIAL":

                    int fact = 1;

                    for (int i = 1; i <= n; i++) {
                        fact *= i;
                    }

                    System.out.println("Result: " + fact);
                    break;

                case "FIBONACCI":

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

                    int sum = 0;

                    for (int i = 1; i <= n; i++) {
                        sum += i;
                    }

                    System.out.println("Result: " + sum);
                    break;

                default:

                    throw new IllegalArgumentException(
                        "Unsupported task type: " + task.getTaskType()
                    );
            }

            task.setStatus("COMPLETED");

        } catch (Exception e) {

            task.setStatus("FAILED");

            System.out.println("Task failed: " + e.getMessage());
        }
    }
}
