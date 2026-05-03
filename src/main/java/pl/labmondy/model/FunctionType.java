package pl.labmondy.model;

import java.util.function.DoubleUnaryOperator;

public enum FunctionType {
    SIN(x -> Math.sin(x)),
    COS(x -> Math.cos(x)),
    X2(x -> x * x),
    EXP(x -> Math.exp(x));

    private final DoubleUnaryOperator function;

    FunctionType(DoubleUnaryOperator function) {
        this.function = function;
    }

    public DoubleUnaryOperator getFunction() {
        return function;
    }
}
