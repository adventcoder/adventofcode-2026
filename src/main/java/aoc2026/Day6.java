package aoc2026;

import java.io.FileNotFoundException;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import aoc2026.utils.DefaultHashMap;
import aoc2026.utils.IntVec2;

public class Day6 extends AbstractDay {
    public String part1(String input) throws FileNotFoundException {
        var graph = parseGraph(input);
        var grid = reconstructGrid(graph);
        int cy = grid.length / 2;
        int cx = grid[cy].length / 2;
        return grid[cy][cx];
    }

    public IntVec2 part2(String input) throws FileNotFoundException {
        var graph = parseGraph(input);
        var grid = reconstructGrid(graph);

        Map<String, IntVec2> knownCoords = new HashMap<>();
        knownCoords.put("1", new IntVec2(47, 30));
        knownCoords.put("2", new IntVec2(29, 59));
        knownCoords.put("3", new IntVec2(56, 35));

        //TODO: don't actually need to rotate the whole grid here? just the specific coordinates.
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                Set<IntVec2> offsets = new HashSet<>();
                for (String a : knownCoords.keySet())
                    offsets.add(knownCoords.get(a).sub(coordinateOf(grid, a)));
                if (offsets.size() == 1)
                    return offsets.iterator().next().add(coordinateOf(grid, "2026"));

                grid = rotateClockwise(grid);
            }

            grid = flipVertical(grid);
        }

        return null;
    }

    private Map<String, Set<String>> parseGraph(String input) {
        Map<String, Set<String>> graph = new DefaultHashMap<>(k -> new HashSet<>());
        for (String line : input.split("\n")) {
            String[] pair = line.split("-");
            for (String a : pair[0].split(",")) {
                for (String b : pair[1].split(",")) {
                    graph.get(a).add(b);
                    graph.get(b).add(a);
                }
            }
        }
        return graph;
    }

    private String[][] reconstructGrid(Map<String, Set<String>> graph) {
        List<String> corners = graph.keySet().stream()
            .filter(a -> graph.get(a).size() == 2)
            .toList();

        // choose any corner, call it A for the top left
        String A = corners.get(0);
        var dA = distancesFrom(graph, A);

        // find the opposite corner (furthest distance), call it D for the bottom right
        String D = corners.stream()
            .collect(Collectors.maxBy(Comparator.comparingInt(b -> dA.get(b))))
            .get();

        // the other two corners are adjacent to A, we'll call B the top right, C the bottom Left
        List<String> adjacentCorners = corners.stream()
            .filter(b -> !b.equals(A) && !b.equals(D))
            .toList();
        String B = adjacentCorners.get(0);
        String C = adjacentCorners.get(1);

        int width = dA.get(B) + 1;
        int height = dA.get(C) + 1;

        // find the distances from the top right corner B
        var dB = distancesFrom(graph, B);

        // now we can solve for the x, y coordinate
        // 
        // dA = x + y
        // dB = (W - 1 - x) + y
        //
        // x = (W - 1 + dA - dB) / 2
        // y = (dA + dB - W + 1) / 2
        //
        String[][] grid = new String[height][width];
        for (String a : graph.keySet()) {
            int x = (width - 1 + dA.get(a) - dB.get(a)) / 2;
            int y = (dA.get(a) + dB.get(a) - width + 1) / 2;
            grid[y][x] = a;
        }

        return grid;
    }

    private Map<String, Integer> distancesFrom(Map<String, Set<String>> graph, String start) {
        Map<String, Integer> distances = new HashMap<>();
        Queue<String> queue = new ArrayDeque<>();
        distances.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            String current = queue.remove();
            int nextDistance = distances.get(current) + 1;
            for (String neighbor : graph.get(current)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, nextDistance);
                    queue.add(neighbor);
                }
            }
        }
        return distances;
    }

    private IntVec2 coordinateOf(String[][] grid, String a) {
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x].equals(a))
                    return new IntVec2(x, y);
            }
        }
        return null;
    }

    private String[][] rotateClockwise(String[][] grid) {
        String[][] result = new String[grid[0].length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                result[x][grid.length - 1 - y] = grid[y][x];
            }
        }
        return result;
    }

    private String[][] flipVertical(String[][] grid) {
        String[][] result = new String[grid.length][];
        for (int y = 0; y < grid.length; y++) {
            result[grid.length - 1 - y] = grid[y].clone();
        }
        return result;
    }
}

