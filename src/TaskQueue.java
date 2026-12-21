import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TaskQueue {

    private BlockingQueue<Task> queue = new LinkedBlockingQueue<>();

    // Add task
    public void addTask(Task task) {
        queue.offer(task);
    }

    // Retrieve and remove task
    public Task getNextTask() throws InterruptedException {
        return queue.take();
    }

    // Check if queue is empty
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    // Get queue size
    public int getQueueSize() {
        return queue.size();
    }
}