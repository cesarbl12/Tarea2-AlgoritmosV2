package com.example.tareaia;

public class IterativeSummation implements SummationStrategy {
    @Override public String name() { return "Iterativa"; }
    @Override public long compute(long n) {
        long acc = 0L;
        for (long i = 1; i <= n; i++) acc += i;
        return acc;
    }
}
