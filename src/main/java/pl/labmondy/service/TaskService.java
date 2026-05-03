package pl.labmondy.service;

import org.springframework.stereotype.Service;
import pl.labmondy.math.IntegratorFactory;
import pl.labmondy.model.*;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;

@Service
public class TaskService {

    private final Map<String, TaskInfo> tasks = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public TaskResponse submitTask(TaskRequest request) {
        String taskId = UUID.randomUUID().toString();
        TaskInfo task = new TaskInfo(taskId, TaskStatus.QUEUED, request, null, null, Instant.now(), null);
        tasks.put(taskId, task);
        executor.submit(() -> executeTask(taskId));
        return new TaskResponse(taskId, TaskStatus.QUEUED);
    }

    public Optional<TaskStatusResponse> getTaskStatus(String taskId) {
        TaskInfo info = tasks.get(taskId);
        if (info == null) {
            return Optional.empty();
        }
        return Optional.of(new TaskStatusResponse(
                info.getTaskId(),
                info.getStatus(),
                info.getResult(),
                info.getErrorMessage(),
                info.getStartedAt() != null ? info.getStartedAt().toString() : null,
                info.getFinishedAt() != null ? info.getFinishedAt().toString() : null));
    }

    private void executeTask(String taskId) {
        TaskInfo task = tasks.get(taskId);
        if (task == null) {
            return;
        }
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(Instant.now());
        try {
            int workers = task.getRequest().getMode() == ConcurrencyMode.SEQUENTIAL ? 1 : Runtime.getRuntime().availableProcessors();
            double result = IntegratorFactory.create(task.getRequest().getMode(), workers)
                    .integrate(
                            task.getRequest().getStart(),
                            task.getRequest().getEnd(),
                            task.getRequest().getSteps(),
                            task.getRequest().getMethod(),
                            task.getRequest().getFunction(),
                            workers);
            task.setResult(new TaskResult(result, task.getRequest().getMethod(), task.getRequest().getMode()));
            task.setStatus(TaskStatus.DONE);
        } catch (Exception ex) {
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(ex.getMessage());
        } finally {
            task.setFinishedAt(Instant.now());
        }
    }
}
