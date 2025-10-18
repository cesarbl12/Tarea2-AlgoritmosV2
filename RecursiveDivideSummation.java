package com.example.tareaia;

public class RecursiveDivideSummation implements SummationStrategy {
    @Override
    public String name() { return "Recursiva (divide)"; }

    @Override
    public long compute(long n) {
        if (n <= 0) return 0L;
        return sumRange(1, n);
    }

    private long sumRange(long lo, long hi) {
        if (hi < lo) return 0L;
        if (lo == hi) return lo;
        long mid = (lo + hi) >>> 1; // (lo+hi)/2 evitando overflow
        return sumRange(lo, mid) + sumRange(mid + 1, hi);
    }
}
