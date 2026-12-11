package aoc2026.utils;

import java.util.List;

public record LongInterval(long min, long max) {
    public static LongInterval of(long x) {
        return new LongInterval(x, x);
    }

    public static LongInterval empty() {
        return new LongInterval(Long.MAX_VALUE, Long.MIN_VALUE);
    }

    public static LongInterval entire() {
        return new LongInterval(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    public static LongInterval lessThan(long x) {
        if (x == Long.MIN_VALUE) return empty();
        return new LongInterval(Long.MIN_VALUE, x - 1);
    }

    public static LongInterval greaterThan(long x) {
        if (x == Long.MAX_VALUE) return empty();
        return new LongInterval(x + 1, Long.MAX_VALUE);
    }

    public boolean isEmpty() {
        return min > max;
    }

    public long size() {
        if (isEmpty()) return 0L;
        return Math.addExact(Math.subtractExact(max, min), 1L);
    }

    public boolean contains(long x) {
        return x >= min && x <= max;
    }

    public LongInterval and(LongInterval other) {
        return new LongInterval(Math.max(min, other.min), Math.min(max, other.max));
    }

    public LongIntervalSet complement() {
        if (isEmpty()) return LongIntervalSet.of(entire());
        LongInterval L = lessThan(min);
        LongInterval R = greaterThan(max);
        if (L.isEmpty()) return LongIntervalSet.of(R);
        if (R.isEmpty()) return LongIntervalSet.of(L);
        return new LongIntervalSet(List.of(L, R));
    }

    public LongInterval add(long x) {
        return new LongInterval(Math.addExact(min, x), Math.addExact(max, x));
    }

    public LongInterval subtractFrom(long x) {
        return new LongInterval(Math.subtractExact(x, max), Math.subtractExact(x, min));
    }
}