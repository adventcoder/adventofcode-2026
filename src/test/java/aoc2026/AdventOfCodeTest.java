package aoc2026;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.Assumptions;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.stream.*;

import static org.junit.jupiter.api.Assertions.*;

class AdventOfCodeTest {

    private static final int YEAR = 2026;
    private static final String PACKAGE = "aoc2026";

    private static final Map<Integer, PartFunction> PARTS = Map.of(
        1, AbstractDay::part1,
        2, AbstractDay::part2
    );

    @TestFactory
    Stream<DynamicTest> testsForYear() {
        int lastDay = availableDays();

        return IntStream.rangeClosed(1, lastDay)
            .boxed()
            .flatMap(this::testsForDay);
    }

    private Stream<DynamicTest> testsForDay(int day) {
        String className = PACKAGE + ".Day" + day;

        Class<? extends AbstractDay> dayClass;

        try {
            dayClass = Class.forName(className)
                .asSubclass(AbstractDay.class);
        } catch (ClassNotFoundException e) {
            return Stream.of(DynamicTest.dynamicTest(
                "Day " + day + " implementation",
                () -> Assumptions.abort(
                    "No implementation found: " + className
                )
            ));
        }

        return PARTS.entrySet().stream()
            .map(entry -> {
                int part = entry.getKey();
                PartFunction function = entry.getValue();

                return DynamicTest.dynamicTest(
                    "Day " + day + " Part " + part,
                    () -> runPart(dayClass, day, part, function)
                );
            });
    }

    private void runPart(
            Class<? extends AbstractDay> dayClass,
            int day,
            int part,
            PartFunction function) throws Exception {

        String base = "/" + PACKAGE + "/Day" + day;

        Properties answers = loadProperties(base + ".properties");

        String expected = answers.getProperty("part" + part);

        Assumptions.assumeTrue(
            expected != null,
            "Part " + part + " has not been solved yet"
        );

        String input = loadResource(base + ".txt");

        AbstractDay instance = dayClass
            .getDeclaredConstructor()
            .newInstance();

        Object actual = function.call(instance, input);

        assertNotNull(actual, "Solution returned null");

        assertEquals(
            expected,
            actual.toString(),
            "Incorrect answer for Day " + day + " Part " + part
        );
    }

    private static String loadResource(String name)
            throws IOException {

        try (InputStream stream =
                 AdventOfCodeTest.class.getResourceAsStream(name)) {

            if (stream == null) {
                throw new FileNotFoundException(
                    "Missing resource: " + name
                );
            }

            return new String(
                stream.readAllBytes(),
                StandardCharsets.UTF_8
            );
        }
    }

    private static Properties loadProperties(String name)
            throws IOException {

        Properties properties = new Properties();

        try (InputStream stream =
                 AdventOfCodeTest.class.getResourceAsStream(name)) {

            if (stream == null) {
                throw new FileNotFoundException(
                    "Missing resource: " + name
                );
            }

            try (Reader reader = new InputStreamReader(
                    stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        }

        return properties;
    }

    private static int availableDays() {
        LocalDate today = LocalDate.now(
            ZoneOffset.ofHours(-5)
        );

        LocalDate start = LocalDate.of(YEAR, Month.DECEMBER, 1);
        LocalDate end = LocalDate.of(YEAR, Month.DECEMBER, 12);

        if (today.isBefore(start)) {
            return 0;
        }

        if (today.isAfter(end)) {
            return 12;
        }

        return today.getDayOfMonth();
    }
}