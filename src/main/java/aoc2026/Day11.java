package aoc2026;

import java.util.ArrayList;
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.List;
import java.util.function.LongUnaryOperator;

import aoc2026.utils.LongInterval;
import aoc2026.utils.LongIntervalSet;

public class Day11 extends AbstractDay {
    public Long part1(String input) {
        long acc = 2026L;
        for (String line : input.split("\n")) {
            //System.out.println("acc = " + Operator.parse(line));
            acc = Operator.parse(line).applyAsLong(acc);
        }
        return acc;
    }

    public Long part2(String input) {
        List<Operator> ops = new ArrayList<>();
        for (String line : input.split("\n"))
            ops.add(Operator.parse(line));
        Collections.reverse(ops);

        LongIntervalSet acc = LongIntervalSet.of(LongInterval.of(2026L));
        for (Operator op : ops)
            acc = op.applyInverse(acc);

        return acc.size();
    }

    public interface Operator extends LongUnaryOperator {
        public LongIntervalSet applyInverse(LongIntervalSet acc);

        public static Operator parse(String line) {
            String[] tokens = line.split("\\s+");

            Operator instruction = switch (tokens[3]) {
                case "+" -> new Add(Long.parseLong(tokens[4]));
                case "-" -> new SubtractFrom(Long.parseLong(tokens[2]));
                default -> throw new InputMismatchException(tokens[3]);
            };

            if (tokens.length > 5) {
                LongInterval cond = switch (tokens[7]) {
                    case "<" -> LongInterval.lessThan(Long.parseLong(tokens[8]));
                    case ">" -> LongInterval.greaterThan(Long.parseLong(tokens[8]));
                    default -> throw new InputMismatchException(tokens[7]);
                };

                instruction = new Conditional(instruction, cond);
            }

            return instruction;
        }
    }

    public record Conditional(Operator op, LongInterval cond) implements Operator {
        @Override
        public long applyAsLong(long acc) {
            return cond.contains(acc) ? op.applyAsLong(acc) : acc;
        }

        @Override
        public LongIntervalSet applyInverse(LongIntervalSet acc) {
            LongIntervalSet A = op.applyInverse(acc).and(LongIntervalSet.of(cond));
            LongIntervalSet B = acc.and(cond.complement());
            return A.or(B);
        }

        @Override
        public String toString() {
            if (cond.min() == Long.MIN_VALUE)
                return op.toString() + " if acc <= " + cond.max();
            if (cond.max() == Long.MAX_VALUE)
                return op.toString() + " if acc >= " + cond.min();
            return op.toString() + " if " + cond.min() + " <= acc <= " + cond.max();
        }
    }

    public record Add(long x) implements Operator {
        @Override
        public long applyAsLong(long acc) {
            return acc + x;
        }

        @Override
        public LongIntervalSet applyInverse(LongIntervalSet acc) {
            return acc.add(-x);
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
        public LongIntervalSet applyInverse(LongIntervalSet acc) {
            return acc.subtractFrom(x);
        }

        @Override
        public String toString() {
            return x + " - acc";
        }
    }
}
