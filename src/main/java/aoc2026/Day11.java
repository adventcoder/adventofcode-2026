package aoc2026;

import java.util.ArrayList;
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.List;
import java.util.function.LongUnaryOperator;

import aoc2026.utils.LongInterval;

public class Day11 extends AbstractDay {
    public Long part1(String input) {
        long acc = 2026L;
        for (String line : input.split("\n")) {
            Operator op = Operator.parse(line);
            //System.out.println("acc = " + op);
            acc = op.applyAsLong(acc);
        }
        return acc;
    }

    public Long part2(String input) {
        List<Operator> ops = new ArrayList<>();
        for (String line : input.split("\n")) {
            ops.add(Operator.parse(line));
        }
        Collections.reverse(ops);

        List<LongInterval> acc = new ArrayList<>();
        acc.add(new LongInterval(2026L, 2026L));
        for (Operator op : ops)
            acc = op.applyInverse(acc);

        return acc.stream().mapToLong(LongInterval::size).sum();
    }

    public interface Operator extends LongUnaryOperator {
        public List<LongInterval> applyInverse(List<LongInterval> acc);

        public static Operator parse(String line) {
            String[] tokens = line.split("\\s+");

            Operator result = switch (tokens[3]) {
                case "+" -> new Add(Long.parseLong(tokens[4]));
                case "-" -> new SubtractFrom(Long.parseLong(tokens[2]));
                default -> throw new InputMismatchException(tokens[3]);
            };

            if (tokens.length > 5) {
                result = switch (tokens[7]) {
                    case "<" -> new Conditional(result, new LongInterval(Long.MIN_VALUE, Long.parseLong(tokens[8]) - 1));
                    case ">" -> new Conditional(result, new LongInterval(Long.parseLong(tokens[8]) + 1, Long.MAX_VALUE));
                    default -> throw new InputMismatchException(tokens[7]);
                };
            }

            return result;
        }
    }

    public record Conditional(Operator op, LongInterval cond) implements Operator {
        @Override
        public long applyAsLong(long acc) {
            return cond.contains(acc) ? op.applyAsLong(acc) : acc;
        }

        @Override
        public List<LongInterval> applyInverse(List<LongInterval> intervals) {
            List<LongInterval> branch = intersect(op.applyInverse(intervals), cond);
            List<LongInterval> identity = intersectComplement(intervals, cond);
            return merge(branch, identity);
        }

        @Override
        public String toString() {
            return op.toString() + " if " + cond.min() + " <= acc <= " + cond.max();
        }
    }

    public record Add(long x) implements Operator {
        @Override
        public long applyAsLong(long acc) {
            return acc + x;
        }

        @Override
        public List<LongInterval> applyInverse(List<LongInterval> acc) {
            List<LongInterval> newAcc = new ArrayList<>();
            for (LongInterval interval : acc) {
                newAcc.add(new LongInterval(interval.min() - x, interval.max() - x));
            }
            return newAcc;
        }

        @Override
        public String toString() {
            return "acc + " + x;
        }
    }

    public record SubtractFrom(long x) implements Operator {
        @Override
        public long applyAsLong(long acc) {
            return x - acc;
        }

        @Override
        public List<LongInterval> applyInverse(List<LongInterval> acc) {
            List<LongInterval> result = new ArrayList<>();
            for (LongInterval interval : acc) {
                result.add(new LongInterval(x - interval.max(), x - interval.min()));
            }
            Collections.reverse(result);
            return result;
        }

        @Override
        public String toString() {
            return x + " - acc";
        }
    }

    private static List<LongInterval> intersect(List<LongInterval> intervals, LongInterval cond) {
        List<LongInterval> result = new ArrayList<>();

        for (LongInterval interval : intervals) {
            long min = Math.max(interval.min(), cond.min());
            long max = Math.min(interval.max(), cond.max());

            if (min <= max) {
                result.add(new LongInterval(min, max));
            }
        }

        return result;
    }

    private static List<LongInterval> intersectComplement(List<LongInterval> intervals, LongInterval cond) {
        List<LongInterval> result = new ArrayList<>();

        for (LongInterval interval : intervals) {
            if (interval.max() < cond.min() || interval.min() > cond.max()) {
                result.add(interval);
                continue;
            }

            // Portion before cond.
            if (interval.min() < cond.min()) {
                result.add(new LongInterval(interval.min(), cond.min() - 1));
            }

            // Portion after cond.
            if (interval.max() > cond.max()) {
                result.add(new LongInterval(cond.max() + 1, interval.max()));
            }
        }

        return result;
    }

    private static List<LongInterval> merge(List<LongInterval> a, List<LongInterval> b) {
        List<LongInterval> result = new ArrayList<>(a.size() + b.size());

        int i = 0;
        int j = 0;

        while (i < a.size() || j < b.size()) {
            LongInterval next;

            if (j >= b.size() || (i < a.size() && a.get(i).min() <= b.get(j).min())) {
                next = a.get(i++);
            } else {
                next = b.get(j++);
            }

            if (result.isEmpty()) {
                result.add(next);
                continue;
            }

            LongInterval last = result.get(result.size() - 1);

            // Merge overlapping or adjacent integer intervals.
            if (last.max() == Long.MAX_VALUE || next.min() <= last.max() + 1) {
                result.set(result.size() - 1, new LongInterval(last.min(), Math.max(last.max(), next.max())));
            } else {
                result.add(next);
            }
        }

        return result;
    }
}
