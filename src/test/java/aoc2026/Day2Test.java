package aoc2026;

import org.junit.jupiter.api.Test;

public class Day2Test extends AbstractDayTest {
    public Day2Test() {
        super(new Day2());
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
