package aoc2026;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import aoc2026.utils.Fn;

public class Day5 extends AbstractDay {
    public Integer part1(String input) {
        List<Button> buttons = parse(input);
        Set<Integer> nums = new HashSet<>();
        nums.add(0);
        nums.addAll(expand(nums, buttons));
        nums.addAll(expand(nums, buttons));
        nums.addAll(expand(nums, buttons));
        return Fn.sumInt(nums);
    }

    public Integer part2(String input) {
        List<Button> buttons = parse(input);
        Set<Integer> nums = new HashSet<>();
        nums.add(0);
        while (nums.addAll(expand(nums, buttons))) {
        }
        return Fn.sumInt(nums);
    }

    private static Set<Integer> expand(Collection<Integer> nums, List<Button> buttons) {
        Set<Integer> result = new HashSet<>();
        for (int num : nums) {
            for (Button button : buttons) {
                int newNum = button.apply(num);
                if (newNum <= 9999)
                    result.add(newNum);
            }
        }
        return result;
    }

    public List<Button> parse(String input) {
        return Fn.findAll(input, "\\[([^]]*)\\]")
            .map(mr -> {
                String s = mr.group(1);
                if (s.startsWith("*")) {
                    return Button.multiply(Integer.parseInt(s.substring(1)));
                } else if (s.startsWith("/")) {
                    return Button.divide(Integer.parseInt(s.substring(1)));
                } else if (s.contains("->")) {
                    String[] pair = s.split("->", 2);
                    return Button.replace(Integer.parseInt(pair[0]), Integer.parseInt(pair[1]));
                } else if (s.equalsIgnoreCase("oct")) {
                    return Button.OCT;
                } else if (s.equalsIgnoreCase("bksp")) {
                    return Button.BKSP;
                } else {
                    return Button.append(Integer.parseInt(s));
                }
            })
            .toList();
    }

    @FunctionalInterface 
    public interface Button {

        public int apply(int n);

        public static Button append(int A) {
            return n -> n * 10 + A;
        }

        public static Button multiply(int A) {
            return n -> n * A;
        }

        public static Button divide(int A) {
            return n -> n / A;
        }

        public static Button replace(int A, int B) {
            return n -> {
                String s = Integer.toString(n);
                s = s.replace((char) (A + '0'), (char) (B + '0'));
                return Integer.parseInt(s);
            };
        }

        public static final Button OCT = n -> Integer.parseInt(Integer.toString(n, 8));

        public static final Button BKSP = n -> n / 10;
    }
}
