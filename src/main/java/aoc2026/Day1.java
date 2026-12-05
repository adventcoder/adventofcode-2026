package aoc2026;

import aoc2026.utils.Counter;
import aoc2026.utils.Fn;

public class Day1 extends AbstractDay {

    public Integer part1(String input) {
        Counter<Integer> counts = input.lines()
            .map(Integer::valueOf)
            .collect(Counter.into());

        return Fn.productInt(counts.mostCommon(3));
    }

    public Integer part2(String input) {
        Counter<Integer> counts = input.lines()
            .map(Integer::valueOf)
            .collect(Counter.into());

        return Fn.productInt(counts.leastCommon(3));
    }
}
