import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public class TaskQueue {

    private BlockingQueue<Task> queue =
            new PriorityBlockingQueue<>(11, Task.priorityComparator);

    private AtomicLong sequenceCounter = new AtomicLong(0);

    // Add task
    public void addTask(Task task) {

        if (!task.isPoisonPill()) {
            task.setSequenceNumber(
                    sequenceCounter.getAndIncrement()
            );
        }

        queue.offer(task);
    }

    // Retrieve next task
    public Task getNextTask() throws InterruptedException {
        return queue.take();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int getQueueSize() {
        return queue.size();
    }

    public void displayQueue() {

        System.out.println("\nTasks currently in queue:");

        for (Task task : queue) {

            if (!task.isPoisonPill()) {
                System.out.println(
                        "Task: " + task.getTaskId()
                        + " Priority: " + task.getPriority()
                        + " Sequence: " + task.getSequenceNumber()
                );
            }
        }
    }
}