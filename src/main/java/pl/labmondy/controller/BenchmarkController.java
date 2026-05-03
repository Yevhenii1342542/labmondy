package pl.labmondy.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.labmondy.model.BenchmarkJob;
import pl.labmondy.model.BenchmarkJobStatus;
import pl.labmondy.service.BenchmarkService;

import java.util.Map;

@RestController
@RequestMapping("/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startBenchmark(
            @RequestParam(value = "mode", defaultValue = "EXECUTOR") String mode,
            @RequestParam(value = "method", defaultValue = "TRAPEZOID") String method,
            @RequestParam(value = "function", defaultValue = "SIN") String function) {
        String jobId = benchmarkService.submitBenchmark(mode, method, function);
        return ResponseEntity.accepted().body(Map.of("jobId", jobId, "status", BenchmarkJobStatus.QUEUED.name()));
    }

    @GetMapping("/status/{jobId}")
    public ResponseEntity<BenchmarkJob> getBenchmarkStatus(@PathVariable("jobId") String jobId) {
        return benchmarkService.getBenchmarkJob(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
