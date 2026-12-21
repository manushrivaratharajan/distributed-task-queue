public class Task {

    private int taskId;
    private String taskType;
    private int input;
    private int priority;
    private String status;

    public Task(int taskId, String taskType, int input, int priority, String status) {
        this.taskId = taskId;
        this.taskType = taskType;
        this.input = input;
        this.priority = priority;
        this.status = status;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}