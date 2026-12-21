public class Worker {

    private TaskQueue taskQueue;

    public Worker(TaskQueue taskQueue) {
        this.taskQueue = taskQueue;
    }

    public void executeTask() {

        Task task = taskQueue.getNextTask();

        if (task == null) {
            System.out.println("No tasks available.");
            return;
        }

        task.setStatus("PROCESSING");

        System.out.println("Executing Task: " + task.getTaskId());

        try {

            if (task.getTaskType().equals("FACTORIAL")) {

                int result = 1;

                for (int i = 1; i <= task.getInput(); i++) {
                    result *= i;
                }

                System.out.println("Result: " + result);

            }

            task.setStatus("COMPLETED");

        } catch (Exception e) {

            task.setStatus("FAILED");
            System.out.println("Task failed: " + e.getMessage());

        }
    }
}
