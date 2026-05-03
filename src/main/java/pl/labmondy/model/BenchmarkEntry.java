package pl.labmondy.model;

import java.util.List;

public class BenchmarkEntry {

    private final String mode;
    private final int workers;
    private final List<Long> times;
    private final double averageMillis;
    private final double speedup;
    private final double efficiency;

    public BenchmarkEntry(String mode, int workers, List<Long> times, double averageMillis, double speedup, double efficiency) {
        this.mode = mode;
        this.workers = workers;
        this.times = times;
        this.averageMillis = averageMillis;
        this.speedup = speedup;
        this.efficiency = efficiency;
    }

    public String getMode() {
        return mode;
    }

    public int getWorkers() {
        return workers;
    }

    public List<Long> getTimes() {
        return times;
    }

    public double getAverageMillis() {
        return averageMillis;
    }

    public double getSpeedup() {
        return speedup;
    }

    public double getEfficiency() {
        return efficiency;
    }
}
