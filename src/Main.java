public class Main {

    public static void main(String[] args) {

        TaskQueue queue = new TaskQueue();

        Task t1 = new Task(101, "FACTORIAL", 5, 3, "PENDING");
        Task t2 = new Task(102, "FIBONACCI", 6, 2, "PENDING");
        Task t3 = new Task(103, "PRIME", 10, 1, "PENDING");
        Task t4 = new Task(104, "SUM", 5, 2, "PENDING");

        queue.addTask(t1);
        queue.addTask(t2);
        queue.addTask(t3);
        queue.addTask(t4);

        System.out.println("Tasks in queue: " + queue.getQueueSize());

        Worker worker1 = new Worker(queue);

        worker1.executeTask();
        worker1.executeTask();
        worker1.executeTask();
        worker1.executeTask();

        System.out.println("\n----- FINAL TASK STATUSES -----");

        System.out.println(t1.getTaskId() + ": " + t1.getStatus());
        System.out.println(t2.getTaskId() + ": " + t2.getStatus());
        System.out.println(t3.getTaskId() + ": " + t3.getStatus());
        System.out.println(t4.getTaskId() + ": " + t4.getStatus());

        System.out.println("\nRemaining tasks: " + queue.getQueueSize());
    }
}