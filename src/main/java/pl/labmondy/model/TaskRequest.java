package pl.labmondy.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TaskRequest {

    private double start;
    private double end;

    @Min(1)
    private long steps;

    @NotNull
    private IntegrationMethod method;

    @NotNull
    private ConcurrencyMode mode;

    @NotNull
    private FunctionType function;

    public TaskRequest() {
    }

    public double getStart() {
        return start;
    }

    public void setStart(double start) {
        this.start = start;
    }

    public double getEnd() {
        return end;
    }

    public void setEnd(double end) {
        this.end = end;
    }

    public long getSteps() {
        return steps;
    }

    public void setSteps(long steps) {
        this.steps = steps;
    }

    public IntegrationMethod getMethod() {
        return method;
    }

    public void setMethod(IntegrationMethod method) {
        this.method = method;
    }

    public ConcurrencyMode getMode() {
        return mode;
    }

    public void setMode(ConcurrencyMode mode) {
        this.mode = mode;
    }

    public FunctionType getFunction() {
        return function;
    }

    public void setFunction(FunctionType function) {
        this.function = function;
    }
}
