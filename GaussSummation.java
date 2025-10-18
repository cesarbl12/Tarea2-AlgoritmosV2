package com.example.tareaia;

public class GaussSummation implements SummationStrategy {
    @Override public String name() { return "Gauss"; }
    @Override public long compute(long n) {
        return (n * (n + 1)) / 2;
    }
}
