import java.util.Comparator;

public class Task {

    public enum TaskStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        RETRY_PENDING
    }

    private int taskId;
    private String taskType;
    private int input;
    private int priority;
    private TaskStatus status;

    private long sequenceNumber;

    private boolean poisonPill = false;

    private int attemptCount = 0;
    private final int maxAttempts = 3;

    // Poison Pill constructor
    public Task() {
        this.poisonPill = true;
    }

    // Normal task constructor
    public Task(int taskId, String taskType, int input,
                int priority, TaskStatus status) {

        this.taskId = taskId;
        this.taskType = taskType;
        this.input = input;
        this.priority = priority;
        this.status = status;
    }

    public boolean isPoisonPill() {
        return poisonPill;
    }

    public int getTaskId() {
        return taskId;
    }

    public String getTaskType() {
        return taskType;
    }

    public int getInput() {
        return input;
    }

    public int getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setSequenceNumber(long sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public void incrementAttemptCount() {
        attemptCount++;
    }

    // Priority comparator
    public static Comparator<Task> priorityComparator = (t1, t2) -> {

        // Poison Pills should always come after normal tasks
        if (t1.isPoisonPill() && !t2.isPoisonPill()) {
            return 1;
        }

        if (!t1.isPoisonPill() && t2.isPoisonPill()) {
            return -1;
        }

        // Higher priority first
        int priorityComparison =
                Integer.compare(t2.getPriority(), t1.getPriority());

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        // Earlier arrival first when priorities are equal
        return Long.compare(
                t1.getSequenceNumber(),
                t2.getSequenceNumber()
        );
    };
}