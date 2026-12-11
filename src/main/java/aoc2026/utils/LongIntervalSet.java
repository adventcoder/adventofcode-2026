package aoc2026.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

//TODO: cleanup chatgpt code
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@EqualsAndHashCode
@ToString
public class LongIntervalSet {
    private final List<LongInterval> intervals;

    public static LongIntervalSet of(LongInterval i) {
        return new LongIntervalSet(List.of(i));
    }

    public LongIntervalSet and(LongIntervalSet other) {
        List<LongInterval> result = new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < intervals.size() && j < other.intervals.size()) {
            LongInterval a = intervals.get(i);
            LongInterval b = other.intervals.get(j);

            LongInterval intersection = a.and(b);

            if (!intersection.isEmpty()) {
                result.add(intersection);
            }

            if (a.max() <= b.max()) {
                i++;
            } else {
                j++;
            }
        }

        return new LongIntervalSet(result);
    }

    public LongIntervalSet or(LongIntervalSet other) {
        List<LongInterval> a = intervals;
        List<LongInterval> b = other.intervals;
        List<LongInterval> result = new ArrayList<>(a.size() + b.size());

        int i = 0;
        int j = 0;

        while (i < a.size() || j < b.size()) {
            LongInterval next;

            if (j >= b.size() ||
                    (i < a.size() &&
                     a.get(i).min() <= b.get(j).min())) {
                next = a.get(i++);
            } else {
                next = b.get(j++);
            }

            if (result.isEmpty()) {
                result.add(next);
                continue;
            }

            int lastIndex = result.size() - 1;
            LongInterval last = result.get(lastIndex);

            // Merge overlapping or adjacent intervals.
            if (next.min() <= last.max()
                    || (last.max() != Long.MAX_VALUE
                        && next.min() == last.max() + 1)) {

                result.set(lastIndex, new LongInterval(
                    last.min(),
                    Math.max(last.max(), next.max())
                ));
            } else {
                result.add(next);
            }
        }

        return new LongIntervalSet(result);
    }

    public LongIntervalSet add(long x) {
        return new LongIntervalSet(intervals.stream().map(i -> i.add(x)).toList());
    }

    public LongIntervalSet subtractFrom(long x) {
        List<LongInterval> result = new ArrayList<>();
        intervals.stream().map(i -> i.subtractFrom(x)).forEach(result::add);
        Collections.reverse(result);
        return new LongIntervalSet(result);
    }

    public long size() {
        return intervals.stream().mapToLong(LongInterval::size).sum();
    }
}