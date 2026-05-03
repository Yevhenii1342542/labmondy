package pl.labmondy.model;

import java.time.Instant;

public class TaskInfo {

    private final String taskId;
    private TaskStatus status;
    private final TaskRequest request;
    private TaskResult result;
    private String errorMessage;
    private Instant startedAt;
    private Instant finishedAt;

    public TaskInfo(String taskId, TaskStatus status, TaskRequest request, TaskResult result, String errorMessage, Instant startedAt, Instant finishedAt) {
        this.taskId = taskId;
        this.status = status;
        this.request = request;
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

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskRequest getRequest() {
        return request;
    }

    public TaskResult getResult() {
        return result;
    }

    public void setResult(TaskResult result) {
        this.result = result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
}
