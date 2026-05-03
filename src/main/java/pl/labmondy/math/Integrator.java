package pl.labmondy.math;

import pl.labmondy.model.ConcurrencyMode;
import pl.labmondy.model.FunctionType;
import pl.labmondy.model.IntegrationMethod;

public interface Integrator {
    double integrate(double start, double end, long steps, IntegrationMethod method, FunctionType functionType, int workers) throws Exception;
}
