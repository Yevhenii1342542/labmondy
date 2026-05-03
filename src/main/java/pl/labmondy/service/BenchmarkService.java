package pl.labmondy.service;

import org.springframework.stereotype.Service;
import pl.labmondy.math.IntegratorFactory;
import pl.labmondy.model.BenchmarkEntry;
import pl.labmondy.model.BenchmarkJob;
import pl.labmondy.model.BenchmarkJobStatus;
import pl.labmondy.model.ConcurrencyMode;
import pl.labmondy.model.FunctionType;
import pl.labmondy.model.IntegrationMethod;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class BenchmarkService {

    private static final double START = 0.0;
    private static final double END = Math.PI;
    private static final long STEPS = 10_000_000L;
    private static final int ITERATIONS = 5;

    private final Map<String, BenchmarkJob> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public String submitBenchmark(String modeName, String methodName, String functionName) {
        String jobId = UUID.randomUUID().toString();
        BenchmarkJob job = new BenchmarkJob(jobId);
        jobs.put(jobId, job);
        executor.submit(() -> runBenchmarkJob(job, modeName, methodName, functionName));
        return jobId;
    }

    public Optional<BenchmarkJob> getBenchmarkJob(String jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }

    private void runBenchmarkJob(BenchmarkJob job, String modeName, String methodName, String functionName) {
        job.setStatus(BenchmarkJobStatus.RUNNING);
        try {
            List<BenchmarkEntry> result = computeBenchmark(modeName, methodName, functionName);
            job.setResult(result);
            job.setStatus(BenchmarkJobStatus.DONE);
        } catch (Exception ex) {
            job.setStatus(BenchmarkJobStatus.FAILED);
            job.setErrorMessage(ex.getMessage());
        } finally {
            job.setFinishedAt(Instant.now());
        }
    }

    private List<BenchmarkEntry> computeBenchmark(String modeName, String methodName, String functionName) throws Exception {
        ConcurrencyMode mode = ConcurrencyMode.valueOf(modeName);
        IntegrationMethod method = IntegrationMethod.valueOf(methodName);
        FunctionType function = FunctionType.valueOf(functionName);
        List<BenchmarkEntry> entries = new ArrayList<>();

        List<Integer> workerCounts = List.of(1, 2, 4, 8);
        double baselineAverage = 0.0;

        for (int workers : workerCounts) {
            warmUp(mode, workers, method, function);
            List<Long> times = new ArrayList<>();
            for (int iteration = 0; iteration < ITERATIONS; iteration++) {
                long duration = runIteration(mode, workers, method, function);
                times.add(duration);
            }
            double average = times.stream().mapToLong(Long::longValue).average().orElse(0.0);
            if (workers == 1) {
                baselineAverage = average;
            }
            double speedup = baselineAverage > 0 ? baselineAverage / average : 1.0;
            double efficiency = speedup / workers;
            entries.add(new BenchmarkEntry(
                    mode.name(),
                    workers,
                    times,
                    average,
                    speedup,
                    efficiency));
        }
        return entries;
    }

    private void warmUp(ConcurrencyMode mode, int workers, IntegrationMethod method, FunctionType function) throws Exception {
        IntegratorFactory.create(mode, workers)
                .integrate(START, END, STEPS / 10, method, function, workers);
    }

    private long runIteration(ConcurrencyMode mode, int workers, IntegrationMethod method, FunctionType function) throws Exception {
        long startTime = System.nanoTime();
        IntegratorFactory.create(mode, workers)
                .integrate(START, END, STEPS, method, function, workers);
        return (System.nanoTime() - startTime) / 1_000_000;
    }
}
