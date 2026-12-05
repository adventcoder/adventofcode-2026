package aoc2026;

import aoc2026.utils.Counter;
import aoc2026.utils.IntMath;

public class Day1 extends AbstractDay {

    public Integer part1(String input) {
        Counter<Integer> counts = input.lines()
            .map(Integer::valueOf)
            .collect(Counter.collector());

        return counts.mostCommon(3).reduce(1, IntMath::product);
    }

    public Integer part2(String input) {
        Counter<Integer> counts = input.lines()
            .map(Integer::valueOf)
            .collect(Counter.collector());

        return counts.leastCommon(3).reduce(1, IntMath::product);
    }
}
