package aoc2026.utils;

import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Fn {
    public static Stream<MatchResult> findAll(String input, String regex) {
        return Pattern.compile(regex).matcher(input).results();
    }

    public static <T> Stream<T> stream(Iterable<T> iter) {
        return StreamSupport.stream(iter.spliterator(), false);
    }

    public static <T> int sumInt(Iterable<T> xs, ToIntFunction<T> expr) {
        return stream(xs).mapToInt(expr).sum();
    }

    public static int sumInt(Iterable<? extends Number> xs) {
        return sumInt(xs, Number::intValue);
    }

    public static <T> long sumLong(Iterable<T> xs, ToLongFunction<T> expr) {
        return stream(xs).mapToLong(expr).sum();
    }

    public static long sumLong(Iterable<? extends Number> xs) {
        return sumLong(xs, Number::longValue);
    }

    public static <T> int productInt(Iterable<T> xs, ToIntFunction<T> expr) {
        return stream(xs).mapToInt(expr).reduce(1, (a, b) -> a * b);
    }

    public static int productInt(Iterable<? extends Number> xs) {
        return productInt(xs, Number::intValue);
    }

    public static <T> long productLong(Iterable<T> xs, ToLongFunction<T> expr) {
        return stream(xs).mapToLong(expr).reduce(1L, (a, b) -> a * b);
    }

    public static long productLong(Iterable<? extends Number> xs) {
        return productLong(xs, Number::longValue);
    }
}
