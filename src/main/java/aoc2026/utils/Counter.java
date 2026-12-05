package aoc2026.utils;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Stream;

public class Counter<T> extends Object2IntOpenHashMap<T> {
    public Counter() {
    }

    public Counter(Iterable<T> iter) {
        addAll(iter);
    }

    public static <T> Collector<T, Counter<T>, Counter<T>> into() {
        return Collector.of(
            Counter::new,
            Counter::add,
            (left, right) -> { left.addAll(right); return left; }
        );
    }

    public int total() {
        int total = 0;
        for (int count : values())
            total += count;
        return total;
    }

    public void add(T item, int n) {
        mergeInt(item, n, Integer::sum);
    }

    public void add(T item) {
        add(item, 1);
    }

    public void sub(T item, int n) {
        add(item, -n);
    }

    public void sub(T item) {
        sub(item, 1);
    }

    public void addAll(Iterable<T> iter) {
        for (T item : iter)
            add(item);
    }

    public void subAll(Iterable<T> iter) {
        for (T item : iter)
            sub(item);
    }

    public void addAll(Counter<T> other) {
        for (var entry : other.object2IntEntrySet())
            add(entry.getKey(), entry.getIntValue());
    }

    public void subAll(Counter<T> other) {
        for (var entry : other.object2IntEntrySet())
            sub(entry.getKey(), entry.getIntValue());
    }

    public Optional<T> mostCommon() {
        return object2IntEntrySet()
            .stream()
            .max(Comparator.comparingInt(entry -> entry.getIntValue()))
            .map(entry -> entry.getKey());
    }

    public Optional<T> leastCommon() {
        return object2IntEntrySet()
            .stream()
            .min(Comparator.comparingInt(entry -> entry.getIntValue()))
            .map(entry -> entry.getKey());
    }

    public List<T> mostCommon(int n) {
        return object2IntEntrySet()
            .stream()
            .sorted(Comparator.<Object2IntMap.Entry<T>>comparingInt(entry -> entry.getIntValue()).reversed())
            .limit(n)
            .map(entry -> entry.getKey())
            .toList();
    }

    public List<T> leastCommon(int n) {
        return object2IntEntrySet()
            .stream()
            .sorted(Comparator.comparingInt(entry -> entry.getIntValue()))
            .limit(n)
            .map(entry -> entry.getKey())
            .toList();
    }
}
