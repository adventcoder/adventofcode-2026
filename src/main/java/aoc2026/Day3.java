package aoc2026;

public class Day3 extends AbstractDay {

    public Integer part1(String input) {
        String[] grid = input.split("\n");
        int count = 0;
        for (int y1 = 0; y1 < grid.length - 1; y1++) {
            for (int x1 = 0; x1 < grid[y1].length() - 1; x1++) {
                if (grid[y1].charAt(x1) != '#') continue;

                int N = Math.min(grid.length - y1, grid[y1].length() - x1);
                for (int n = 2; n <= N; n++) {
                    int x2 = x1 + n - 1, y2 = y1 + n - 1;
                    if (grid[y2].charAt(x2) == '#' && grid[y2].charAt(x1) == '#' && grid[y1].charAt(x2) == '#')
                        count++;
                }
            }
        }
        return count;
    }

    public Integer part2(String input) {
        String[] grid = input.split("\n");
        int count = 0;
        for (int y1 = 0; y1 < grid.length; y1++) {
            for (int x1 = 0; x1 < grid[y1].length(); x1++) {
                if (grid[y1].charAt(x1) != '#') continue;

                for (int y2 = 0; y2 < grid.length; y2++) {
                    for (int x2 = 0; x2 < grid[y2].length(); x2++) {
                        if ((x1 == x2 && y1 == y2) || grid[y2].charAt(x2) != '#') continue;
                        int dx = x2 - x1, dy = y2 - y1;

                        int x3 = x1 - dy, y3 = y1 + dx;
                        if (y3 < 0 || y3 >= grid.length || x3 < 0 || x3 >= grid[y3].length() || grid[y3].charAt(x3) != '#') continue;

                        int x4 = x2 - dy, y4 = y2 + dx;
                        if (y4 < 0 || y4 >= grid.length || x4 < 0 || x4 >= grid[y4].length() || grid[y4].charAt(x4) != '#') continue;

                        count++;
                    }
                }
            }
        }
        return count / 4;
    }
}
