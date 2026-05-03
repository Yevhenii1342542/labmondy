package pl.labmondy.model;

public class TaskResult {

    private final double value;
    private final IntegrationMethod method;
    private final ConcurrencyMode mode;

    public TaskResult(double value, IntegrationMethod method, ConcurrencyMode mode) {
        this.value = value;
        this.method = method;
        this.mode = mode;
    }

    public double getValue() {
        return value;
    }

    public IntegrationMethod getMethod() {
        return method;
    }

    public ConcurrencyMode getMode() {
        return mode;
    }
}
