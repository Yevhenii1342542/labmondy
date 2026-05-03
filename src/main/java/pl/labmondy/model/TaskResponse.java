package pl.labmondy.model;

public class TaskResponse {

    private final String taskId;
    private final TaskStatus status;

    public TaskResponse(String taskId, TaskStatus status) {
        this.taskId = taskId;
        this.status = status;
    }

    public String getTaskId() {
        return taskId;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
