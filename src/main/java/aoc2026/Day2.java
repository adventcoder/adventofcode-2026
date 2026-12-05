package aoc2026;

public class Day2 extends AbstractDay {

    private static final String waypoints = "roygbv";

    public Integer part1(String input) {
        int pos = 0;
        int distance = 0;
        for (int wp : parse(input)) {
            distance += waypoints.length() - Math.floorMod(pos - wp, waypoints.length());
            pos = wp;
        }
        return distance;
    }

    public Integer part2(String input) {
        int[] counts = new int[waypoints.length()];
        for (int wp : parse(input))
            counts[wp]++;

        int pos = 0;
        int distance = 0;
        for (int i = 0; i < waypoints.length(); i++) {
            int wp = Math.floorMod(-i, waypoints.length());
            if (counts[wp] > 0) {
                distance += waypoints.length() * counts[wp] - Math.floorMod(pos - wp, waypoints.length());
                pos = wp;
            }
        }

        return distance;
    }

    private int[] parse(String input) {
        return input.chars().map(waypoints::indexOf).toArray();
    }
}
