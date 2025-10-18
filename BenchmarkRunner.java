package com.example.tareaia;


import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunner {

    private final SummationStrategy iterative = new IterativeSummation();
    private final SummationStrategy gauss = new GaussSummation();

    private final SummationStrategy recursive = new RecursiveDivideSummation();

    private final int trials;

    public BenchmarkRunner(int trials) {
        this.trials = Math.max(1, trials);
    }

    public List<Long> defaultNs() {
        long[] arr = {100L, 1_000L, 10_000L, 100_000L, 1_000_000L, 10_000_000L, 100_000_000L};
        List<Long> list = new ArrayList<>();
        for (long v : arr) list.add(v);
        return list;
    }

    public List<BenchmarkPoint> runAll() {
        return runForNs(defaultNs());
    }

    public List<BenchmarkPoint> runForNs(List<Long> ns) {
        List<BenchmarkPoint> out = new ArrayList<>();
        for (long n : ns) {
            // Warmup ligero para JIT
            gauss.compute(n);

            long tIter = avgTimeNs(() -> iterative.compute(n), trials);
            long tGauss = avgTimeNs(() -> gauss.compute(n), trials);
            Long tRec  = avgTimeNsNullable(() -> recursive.compute(n), Math.min(trials, 2));

            // Validación rápida (n moderado para no tardar)
            long checkN = Math.min(n, 1_000_000L);
            if (iterative.compute(checkN) != gauss.compute(checkN)) {
                System.err.println("¡Alerta! Iterativa != Gauss en n=" + checkN);
            }
            if (recursive.compute(checkN) != gauss.compute(checkN)) {
                System.err.println("¡Alerta! Recursiva != Gauss en n=" + checkN);
            }

            out.add(new BenchmarkPoint(n, tIter, tGauss, tRec));
        }
        return out;
    }

    private long avgTimeNs(Runnable r, int times) {
        long acc = 0L;
        for (int i = 0; i < times; i++) {
            long t0 = System.nanoTime();
            r.run();
            long t1 = System.nanoTime();
            acc += (t1 - t0);
        }
        return acc / Math.max(times, 1);
    }

    private Long avgTimeNsNullable(Runnable r, int times) {
        long acc = 0L;
        try {
            for (int i = 0; i < times; i++) {
                long t0 = System.nanoTime();
                r.run();
                long t1 = System.nanoTime();
                acc += (t1 - t0);
            }
            return acc / Math.max(times, 1);
        } catch (Throwable t) {
            System.err.println("[Recursiva] fallo: " + t.getClass().getSimpleName() +
                    (t.getMessage() == null ? "" : (" - " + t.getMessage())));
            return null;
        }
    }
}
