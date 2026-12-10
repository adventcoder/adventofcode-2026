package aoc2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

import aoc2026.utils.Dir4;
import aoc2026.utils.Fn;
import aoc2026.utils.Point;

public class Day10 extends AbstractDay {

    public Long part1(String input) {
        long product = 1L;
        for (String chunk : input.split("\n\n")) {
            String[] grid = chunk.split("\n");

            List<Point> starts = findPositions(grid, '@');
            List<Point> ends = findPositions(grid, 'S');

            List<Integer> lengths = new ArrayList<>();
            for (int i = 0; i < starts.size(); i++)
                lengths.add(bfs(grid, ends.get(i)).get(starts.get(i)));

            product *= Fn.sumInt(lengths);
        }
        return product;
    }

    public Long part2(String input) {
        long product = 1L;
        String[] chunks = input.split("\n\n");
        for (String chunk : chunks) {
            String[] grid = chunk.split("\n");

            List<Point> starts = findPositions(grid, '@');
            List<Point> ends = findPositions(grid, 'S');

            int cost = astar(grid, starts, ends);
            product *= cost;
        }
        return product;
    }

    private List<Point> findPositions(String[] grid, char c) {
        List<Point> result = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length(); x++) {
                if (grid[y].charAt(x) == c)
                    result.add(new Point(x, y));
            }
        }
        return result;
    }

    public int astar(String[] grid, List<Point> starts, List<Point> ends) {
        List<Map<Point, Integer>> distances = new ArrayList<>();
        for (Point end : ends)
            distances.add(bfs(grid, end));

        Map<List<Point>, Integer> costs = new HashMap<>();
        costs.put(starts, 0);

        Queue<Entry> open = new PriorityQueue<>(Comparator.comparingInt(Entry::f));
        open.add(new Entry(starts, 0, estimate(starts, distances)));

        while (!open.isEmpty()) {
            var current = open.poll();
            List<Point> ps = current.points();

            if (current.g() != costs.get(ps)) continue; // prune stale branches

            if (ps.equals(ends)) {
                return current.g();
            }

            for (Dir4 d : Dir4.cachedValues) {
                List<Point> ns = neighbor(grid, ps, d);
                if (ns.equals(ps)) continue;

                int g = current.g() + 1;
                if (g >= costs.getOrDefault(ns, Integer.MAX_VALUE)) continue;

                costs.put(ns, g);
                open.add(new Entry(ns, g, g + estimate(ns, distances)));
            }
        }

        return -1;
    }

    record Entry(List<Point> points, int g, int f) {
    }

    private int estimate(List<Point> positions, List<Map<Point, Integer>> distances) {
        int dist = 0;
        for (int i = 0; i < positions.size(); i++) {
            dist = Math.max(dist, distances.get(i).get(positions.get(i)));
        }
        return dist;
    }

    private List<Point> neighbor(String[] grid, List<Point> ps, Dir4 d) {
        List<Point> newPs = new ArrayList<>(ps.size());
        for (int i = 0; i < ps.size(); i++) {
            Point p = ps.get(i);
            Point n = p.neighbor(d);
            newPs.add(grid[n.y()].charAt(n.x()) == '#' ? p : n);
        }
        return newPs;
    }

    private Map<Point, Integer> bfs(String[] grid, Point start) {
        Map<Point, Integer> distances = new HashMap<>();
        Queue<Point> queue = new ArrayDeque<>();

        distances.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            Point p = queue.poll();
            int dist = distances.get(p) + 1;

            for (Dir4 d : Dir4.cachedValues) {
                Point n = p.neighbor(d);

                if (grid[n.y()].charAt(n.x()) == '#') continue;
                if (distances.containsKey(n)) continue;

                distances.put(n, dist);
                queue.add(n);
            }
        }

        return distances;
    }
}
