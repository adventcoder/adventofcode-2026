package aoc2026;

import org.junit.jupiter.api.Test;

public class Day1Test extends AbstractDayTest {
    public Day1Test() {
        super(new Day1());
    }

    @Test
    public void part1() throws Exception {
        testPart(1, AbstractDay::part1);
    }

    @Test
    public void part2() throws Exception {
        testPart(2, AbstractDay::part2);
    }
}
