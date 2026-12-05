import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import aoc2026.AbstractDay;
import aoc2026.PartFunction;

public class AbstractDayTest {
    private final AbstractDay day;

    public AbstractDayTest(AbstractDay day) {
        this.day = day;
    }

    public void testPart(int part, PartFunction partFunc) throws Exception {
        String input = "";
        String answer = null;
        assumeTrue(answer != null);
        assertEquals(answer, partFunc.call(day, input).toString());
    }
}
