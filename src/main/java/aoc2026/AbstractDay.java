package aoc2026;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import aoc2026.utils.TextIO;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class AbstractDay implements Callable<Integer> {
    public final int day;

    @Option(names = "--part1", description = "Run part 1")
    private boolean runPart1;

    @Option(names = "--part2", description = "Run part 2")
    private boolean runPart2;

    public AbstractDay(int day) {
        this.day = day;
    }

    public AbstractDay() {
        this.day = getDay(getClass());
    }

    public static void main(Class<? extends AbstractDay> mainClass, String[] args) throws Exception {
        new CommandLine(newInstance(mainClass)).execute(args);
    }

    public static AbstractDay newInstance(Class<? extends AbstractDay> dayClass) throws ReflectiveOperationException {
        return dayClass.getDeclaredConstructor().newInstance();
    }

    public static int getDay(Class<? extends AbstractDay> dayClass) {
        return Integer.parseInt(dayClass.getSimpleName().replaceFirst("^Day", ""));
    }

    // this can be overridden in subclasses for quick testing
    public String getInput() throws IOException {
        return TextIO.readResource(getClass(), getInputName(), StandardCharsets.UTF_8);
    }

    public String getInputName() {
        return getClass().getSimpleName() + ".txt";
    }

    public Object part1(String input) throws Exception {
        throw new UnsupportedOperationException();
    }

    public Object part2(String input) throws Exception {
        throw new UnsupportedOperationException();
    }

    @Override
    public Integer call() throws Exception {
        if (!runPart1 && !runPart2) {
            System.out.println("Please specify a part to run (--part1 or --part2).");
            return 0;
        }

        String input = getInput();

        if (runPart1)
            runPart("Part 1", AbstractDay::part1, input);

        if (runPart2)
            runPart("Part 2", AbstractDay::part2, input);

        return 0;
    }

    private void runPart(String prefix, PartFunction partFunction, String input) throws Exception {
        long startTime = System.nanoTime();
        Object answer = partFunction.call(this, input);
        long endTime = System.nanoTime();

        printAnswer(prefix, answer, endTime - startTime);
    }

    private void printAnswer(String prefix, Object answer, long answerTimeNanos) {
        String[] lines = Objects.toString(answer).split("\n");

        for (int i = 0; i < lines.length; i++) {
            if (i == 0) {
                System.out.print(prefix + ": ");
            } else {
                System.out.print(" ".repeat(prefix.length()) + "  ");
            }

            System.out.print(lines[i]);

            if (i == lines.length - 1) {
                System.out.print(" [" + formatTime(answerTimeNanos) + "]");
            }
        }
        System.out.println();
    }

    private String formatTime(long timeNanos) {
        return String.format("%.3f ms", timeNanos * 1e-6);
    }
}
