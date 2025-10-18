package com.example.tareaia;

public class BenchmarkPoint {
    public final long n;
    public final long timeIterNs;
    public final long timeGaussNs;
    public final Long timeRecNs;

    public BenchmarkPoint(long n, long timeIterNs, long timeGaussNs, Long timeRecNs) {
        this.n = n;
        this.timeIterNs = timeIterNs;
        this.timeGaussNs = timeGaussNs;
        this.timeRecNs = timeRecNs;
    }

    public double msIter()  { return timeIterNs / 1_000_000.0; }
    public double msGauss() { return timeGaussNs / 1_000_000.0; }
    public Double msRec()   { return timeRecNs == null ? null : timeRecNs / 1_000_000.0; }
}
