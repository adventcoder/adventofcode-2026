package aoc2026;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import aoc2026.utils.TextIO;

public class AbstractDayTest {
    private final AbstractDay day;

    public AbstractDayTest(AbstractDay day) {
        this.day = day;
    }

    public void testPart(int part, PartFunction partFunc) throws Exception {
        String input = day.getInput();
        String[] answers = getAnswers();
        assumeTrue(answers.length >= part);
        assertEquals(answers[part - 1], partFunc.call(day, input).toString());
    }

    private String[] getAnswers() throws IOException {
        return TextIO.readResource(getClass(), getAnswersName(), StandardCharsets.UTF_8).split("\n");
    }

    private String getAnswersName() {
        return "Day" + day.day + "_Answers.txt";
    }
}
