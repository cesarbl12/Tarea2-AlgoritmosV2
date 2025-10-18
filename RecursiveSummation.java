package com.example.tareaia;

public class RecursiveSummation implements SummationStrategy {
    @Override public String name() { return "Recursiva"; }
    @Override public long compute(long n) {
        if (n <= 0) return 0;
        return n + compute(n - 1);
    }
}
