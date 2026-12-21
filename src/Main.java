public class Main {

    public static void main(String[] args) {

        // Create a queue
        TaskQueue queue = new TaskQueue();

        // Create tasks
        Task t1 = new Task(101, "FACTORIAL", 5, 3, "PENDING");
        Task t2 = new Task(102, "FACTORIAL", 6, 2, "PENDING");
        Task t3 = new Task(103, "FACTORIAL", 4, 1, "PENDING");

        // Submit tasks
        queue.addTask(t1);
        queue.addTask(t2);
        queue.addTask(t3);

        // Create a worker
        Worker worker1 = new Worker(queue);

        // Execute tasks
        worker1.executeTask();
        worker1.executeTask();
        worker1.executeTask();

        // Display final statuses
        System.out.println("\nFinal Task Statuses:");

        System.out.println(t1.getTaskId() + ": " + t1.getStatus());
        System.out.println(t2.getTaskId() + ": " + t2.getStatus());
        System.out.println(t3.getTaskId() + ": " + t3.getStatus());
    }
}