package aoc2026.utils;

public record LongInterval(long min, long max) {
    public static LongInterval empty() {
        return new LongInterval(Long.MAX_VALUE, Long.MIN_VALUE);
    }

    public static LongInterval all() {
        return new LongInterval(Long.MIN_VALUE, Long.MAX_VALUE);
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

    public LongInterval intersect(LongInterval other) {
        return new LongInterval(Math.max(min, other.min), Math.min(max, other.max));
    }
}