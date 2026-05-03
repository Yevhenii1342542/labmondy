package pl.labmondy.model;

import java.time.Instant;
import java.util.List;

public class BenchmarkJob {

    private final String jobId;
    private BenchmarkJobStatus status;
    private List<BenchmarkEntry> result;
    private String errorMessage;
    private final Instant createdAt;
    private Instant finishedAt;

    public BenchmarkJob(String jobId) {
        this.jobId = jobId;
        this.status = BenchmarkJobStatus.QUEUED;
        this.createdAt = Instant.now();
    }

    public String getJobId() {
        return jobId;
    }

    public BenchmarkJobStatus getStatus() {
        return status;
    }

    public void setStatus(BenchmarkJobStatus status) {
        this.status = status;
    }

    public List<BenchmarkEntry> getResult() {
        return result;
    }

    public void setResult(List<BenchmarkEntry> result) {
        this.result = result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
}
