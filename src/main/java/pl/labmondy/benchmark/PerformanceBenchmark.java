package pl.labmondy.benchmark;

import pl.labmondy.math.IntegratorFactory;
import pl.labmondy.model.ConcurrencyMode;
import pl.labmondy.model.FunctionType;
import pl.labmondy.model.IntegrationMethod;

public class PerformanceBenchmark {

    public static void main(String[] args) throws Exception {
        double start = 0;
        double end = Math.PI;
        long steps = 10_000_000L;
        System.out.println("mode,threads,iteration,timeMillis");

        for (ConcurrencyMode mode : new ConcurrencyMode[]{ConcurrencyMode.SEQUENTIAL, ConcurrencyMode.EXECUTOR, ConcurrencyMode.FORK_JOIN, ConcurrencyMode.BLOCKING_QUEUE}) {
            for (int threads : new int[]{1, 2, 4, 8}) {
                warmUp(mode, start, end, steps, threads);
                for (int iteration = 1; iteration <= 5; iteration++) {
                    long startTime = System.nanoTime();
                    double result = IntegratorFactory.create(mode, threads)
                            .integrate(start, end, steps, IntegrationMethod.TRAPEZOID, FunctionType.SIN, threads);
                    long duration = (System.nanoTime() - startTime) / 1_000_000;
                    System.out.printf("%s,%d,%d,%d%n", mode, threads, iteration, duration);
                    if (iteration == 1) {
                        System.out.println("result=" + result);
                    }
                }
                System.out.println();
            }
        }
    }

    private static void warmUp(ConcurrencyMode mode, double start, double end, long steps, int threads) throws Exception {
        IntegratorFactory.create(mode, threads)
                .integrate(start, end, steps / 10, IntegrationMethod.TRAPEZOID, FunctionType.SIN, threads);
    }
}
