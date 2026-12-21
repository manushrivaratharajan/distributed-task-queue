import java.util.Queue;
import java.util.LinkedList;

public class TaskQueue {

    private Queue<Task> queue = new LinkedList<>();

    // Add a task to the queue
    public void addTask(Task task) {
        queue.offer(task);
    }

    // Retrieve and remove the next task
    public Task getNextTask() {
        return queue.poll();
    }

    // Check whether the queue is empty
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    // Get the number of waiting tasks
    public int getQueueSize() {
        return queue.size();
    }
}