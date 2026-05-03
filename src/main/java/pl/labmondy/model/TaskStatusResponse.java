package pl.labmondy.model;

public class TaskStatusResponse {

    private final String taskId;
    private final TaskStatus status;
    private final TaskResult result;
    private final String errorMessage;
    private final String startedAt;
    private final String finishedAt;

    public TaskStatusResponse(String taskId, TaskStatus status, TaskResult result, String errorMessage, String startedAt, String finishedAt) {
        this.taskId = taskId;
        this.status = status;
        this.result = result;
        this.errorMessage = errorMessage;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public String getTaskId() {
        return taskId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskResult getResult() {
        return result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getStartedAt() {
        return startedAt;
    }

    public String getFinishedAt() {
        return finishedAt;
    }
}
