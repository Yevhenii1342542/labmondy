package pl.labmondy.math;

import pl.labmondy.model.ConcurrencyMode;
import pl.labmondy.model.FunctionType;
import pl.labmondy.model.IntegrationMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.DoubleUnaryOperator;

public class IntegratorFactory {

    public static Integrator create(ConcurrencyMode mode, int workers) {
        return switch (mode) {
            case SEQUENTIAL -> new SequentialIntegrator();
            case EXECUTOR -> new ExecutorIntegrator(Math.max(1, workers));
            case FORK_JOIN -> new ForkJoinIntegrator(Math.max(1, workers));
            case BLOCKING_QUEUE -> new BlockingQueueIntegrator(Math.max(1, workers));
        };
    }

    private static double computeStep(double x, double step, IntegrationMethod method, DoubleUnaryOperator function) {
        return switch (method) {
            case RECTANGLE -> function.applyAsDouble(x + step / 2);
            case TRAPEZOID -> function.applyAsDouble(x) + function.applyAsDouble(x + step);
            case SIMPSON -> function.applyAsDouble(x) + 4 * function.applyAsDouble(x + step / 2) + function.applyAsDouble(x + step);
        };
    }

    private static double weight(IntegrationMethod method) {
        return switch (method) {
            case RECTANGLE, TRAPEZOID -> 1.0;
            case SIMPSON -> 1.0 / 6.0;
        };
    }

    private static class SequentialIntegrator implements Integrator {
        @Override
        public double integrate(double start, double end, long steps, IntegrationMethod method, FunctionType functionType, int workers) {
            validate(method, steps);
            DoubleUnaryOperator function = functionType.getFunction();
            double step = (end - start) / steps;
            double sum = 0.0;
            for (long i = 0; i < steps; i++) {
                double x = start + i * step;
                sum += computeStep(x, step, method, function);
            }
            return sum * step * weight(method);
        }
    }

    private static class ExecutorIntegrator implements Integrator {
        private final int workers;

        ExecutorIntegrator(int workers) {
            this.workers = workers;
        }

        @Override
        public double integrate(double start, double end, long steps, IntegrationMethod method, FunctionType functionType, int workersOverride) throws InterruptedException, ExecutionException {
            validate(method, steps);
            DoubleUnaryOperator function = functionType.getFunction();
            double step = (end - start) / steps;
            int tasks = Math.min(this.workers, (int) steps);
            long segmentSize = steps / tasks;
            ExecutorService executor = Executors.newFixedThreadPool(this.workers);
            List<Future<Double>> futures = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                long from = i * segmentSize;
                long to = (i == tasks - 1) ? steps : from + segmentSize;
                futures.add(executor.submit(() -> {
                    double localSum = 0.0;
                    for (long j = from; j < to; j++) {
                        double x = start + j * step;
                        localSum += computeStep(x, step, method, function);
                    }
                    return localSum;
                }));
            }
            double sum = 0.0;
            for (Future<Double> future : futures) {
                sum += future.get();
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
            return sum * step * weight(method);
        }
    }

    private static class ForkJoinIntegrator implements Integrator {
        private final ForkJoinPool pool;

        ForkJoinIntegrator(int workers) {
            pool = new ForkJoinPool(workers);
        }

        @Override
        public double integrate(double start, double end, long steps, IntegrationMethod method, FunctionType functionType, int workersOverride) {
            validate(method, steps);
            double step = (end - start) / steps;
            ForkJoinTask<Double> task = new SimpsonTask(start, steps, step, method, functionType.getFunction());
            return pool.invoke(task) * step * weight(method);
        }

        private static class SimpsonTask extends RecursiveTask<Double> {
            private final double start;
            private final long steps;
            private final double step;
            private final IntegrationMethod method;
            private final DoubleUnaryOperator function;

            SimpsonTask(double start, long steps, double step, IntegrationMethod method, DoubleUnaryOperator function) {
                this.start = start;
                this.steps = steps;
                this.step = step;
                this.method = method;
                this.function = function;
            }

            @Override
            protected Double compute() {
                if (steps <= 1_000) {
                    double localSum = 0.0;
                    for (long i = 0; i < steps; i++) {
                        localSum += computeStep(start + i * step, step, method, function);
                    }
                    return localSum;
                }
                long mid = steps / 2;
                SimpsonTask left = new SimpsonTask(start, mid, step, method, function);
                SimpsonTask right = new SimpsonTask(start + mid * step, steps - mid, step, method, function);
                left.fork();
                double rightResult = right.compute();
                double leftResult = left.join();
                return leftResult + rightResult;
            }
        }
    }

    private static class BlockingQueueIntegrator implements Integrator {
        private final int workers;

        BlockingQueueIntegrator(int workers) {
            this.workers = workers;
        }

        @Override
        public double integrate(double start, double end, long steps, IntegrationMethod method, FunctionType functionType, int workersOverride) throws InterruptedException {
            validate(method, steps);
            DoubleUnaryOperator function = functionType.getFunction();
            double step = (end - start) / steps;
            BlockingQueue<Segment> queue = new ArrayBlockingQueue<>(workers * 2);
            List<Thread> threads = new ArrayList<>();
            ResultAccumulator accumulator = new ResultAccumulator();
            for (int i = 0; i < workers; i++) {
                Thread t = new Thread(() -> {
                    try {
                        while (true) {
                            Segment segment = queue.take();
                            if (segment.isPoison()) {
                                break;
                            }
                            accumulator.add(computeSegment(segment, start, step, method, function));
                        }
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                });
                t.start();
                threads.add(t);
            }
            for (long i = 0; i < steps; i++) {
                queue.put(new Segment(i, false));
            }
            for (int i = 0; i < workers; i++) {
                queue.put(Segment.poison());
            }
            for (Thread t : threads) {
                t.join();
            }
            return accumulator.getValue() * step * weight(method);
        }

        private double computeSegment(Segment segment, double start, double step, IntegrationMethod method, DoubleUnaryOperator function) {
            double x = start + segment.index * step;
            return computeStep(x, step, method, function);
        }
    }

    private static class Segment {
        private final long index;
        private final boolean poison;

        private Segment(long index, boolean poison) {
            this.index = index;
            this.poison = poison;
        }

        static Segment poison() {
            return new Segment(-1, true);
        }

        boolean isPoison() {
            return poison;
        }
    }

    private static class ResultAccumulator {
        private double value = 0.0;

        synchronized void add(double partial) {
            value += partial;
        }

        synchronized double getValue() {
            return value;
        }
    }

    private static void validate(IntegrationMethod method, long steps) {
        if (steps <= 0) {
            throw new IllegalArgumentException("Steps must be positive");
        }
        if (method == IntegrationMethod.SIMPSON && steps % 2 != 0) {
            throw new IllegalArgumentException("Simpson method requires an even number of steps");
        }
    }
}
