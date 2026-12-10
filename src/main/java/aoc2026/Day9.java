package aoc2026;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import aoc2026.utils.Dir4;
import aoc2026.utils.Point;
import lombok.AllArgsConstructor;
import picocli.CommandLine.Option;

public class Day9 extends AbstractDay {
    @Option(names = "--verbose")
    private boolean verbose;

    @AllArgsConstructor
    private static enum Tile {
        EMPTY(0, '.', '·'),
        BLOCK(0, '#', '■'),
        VERT(2, '|', '│'),
        HORZ(3, '-', '─'),
        CORNER_TL(5, 'F', '┌'),
        CORNER_TR(7, '7', '┐'),
        CORNER_BL(11, 'L', '└'),
        CORNER_BR(13, 'J', '┘');

        public final int score;
        public final char inputChar;
        public final char formatChar;
    }

    private static final Map<Character, Tile> tileMap = Arrays.stream(Tile.values())
        .collect(Collectors.toMap(tile -> tile.inputChar, tile -> tile));

    private static final Map<Tile, EnumSet<Dir4>> traceDirs = Map.of(
        Tile.VERT, EnumSet.of(Dir4.N, Dir4.S),
        Tile.HORZ, EnumSet.of(Dir4.W, Dir4.E),
        Tile.CORNER_TL, EnumSet.of(Dir4.E, Dir4.S),
        Tile.CORNER_TR, EnumSet.of(Dir4.W, Dir4.S),
        Tile.CORNER_BL, EnumSet.of(Dir4.E, Dir4.N),
        Tile.CORNER_BR, EnumSet.of(Dir4.W, Dir4.N)
    );

    public Long part1(String input) {
        Tile[][] grid = parse(input);
        deduceTiles(grid);
        if (verbose)
            System.out.println(format(grid));
        return totalScore(grid);
    }

    public Long part2(String input) {
        Tile[][] grid = parse(input);
        grid = solve(grid);
        if (verbose)
            System.out.println(format(grid));
        return totalScore(grid);
    }

    private Tile[][] parse(String input) {
        return input.lines()
            .map(line -> line.chars().mapToObj(c -> tileMap.get((char) c)).toArray(Tile[]::new))
            .toArray(Tile[][]::new);
    }

    private String format(Tile[][] grid) {
        return Arrays.stream(grid)
            .map(row -> Arrays.stream(row).collect(StringBuilder::new, (sb, tile) -> sb.append(tile.formatChar), StringBuilder::append).toString())
            .collect(Collectors.joining("\n"));
    }

    private long totalScore(Tile[][] grid) {
        long result = 0L;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                result += grid[y][x].score * (1 + y + 1000*x);
            }
        }
        return result;
    }

    private boolean deduceTiles(Tile[][] grid) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x] != Tile.EMPTY) continue;

                    List<Tile> candidates = candidates(grid, x, y);
                    if (candidates.isEmpty())
                        return false;

                    if (candidates.size() == 1) {
                        grid[y][x] = candidates.get(0);
                        changed = true;
                    }
                }
            }
        }

        return true;
    }

    private List<Tile> candidates(Tile[][] grid, int x, int y) {
        return traceDirs.keySet().stream()
            .filter(trace -> canPlace(grid, x, y, trace))
            .filter(trace -> !isPrematureClosedLoop(grid, x, y, trace))
            .toList();
    }

    public boolean canPlace(Tile[][] grid, int x, int y, Tile tile) {
        for (Dir4 dir : Dir4.cachedValues) {
            Tile neighbor = tileAt(grid, x + dir.x, y + dir.y);
            if (neighbor == Tile.EMPTY) continue;

            boolean tileOpen = traceDirs.get(tile).contains(dir);
            boolean neighborOpen = neighbor != Tile.BLOCK && traceDirs.get(neighbor).contains(dir.opposite());

            if (tileOpen != neighborOpen)
                return false;
        }
        return true;
    }

    private Tile tileAt(Tile[][] grid, int x, int y) {
        return (y >= 0 && y < grid.length && x >= 0 && x < grid[y].length) ? grid[y][x] : Tile.BLOCK;
    }

    private Tile[][] solve(Tile[][] grid) {
        if (!deduceTiles(grid))
            return null;

        if (isSolved(grid))
            return grid;

        Point cell = selectCell(grid);

        for (Tile candidate : candidates(grid, cell.x(), cell.y())) {
            Tile[][] branch = copyGrid(grid);
            branch[cell.y()][cell.x()] = candidate;

            Tile[][] solution = solve(branch);
            if (solution != null)
                return solution;
        }

        return null;
    }

    private Tile[][] copyGrid(Tile[][] grid) {
        Tile[][] newGrid = new Tile[grid.length][];
        for (int y = 0; y < grid.length; y++)
            newGrid[y] = grid[y].clone();
        return newGrid;
    }

    private boolean isSolved(Tile[][] grid) {
        return Arrays.stream(grid)
            .flatMap(Arrays::stream)
            .noneMatch(tile -> tile == Tile.EMPTY);
    }

    private Point selectCell(Tile[][] grid) {
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == Tile.EMPTY)
                    return new Point(x, y);
            }
        }
        return null;
    }

    private boolean isPrematureClosedLoop(Tile[][] grid, int x, int y, Tile trace) {
        Dir4 firstDir = traceDirs.get(trace).iterator().next();

        int cx = x + firstDir.x;
        int cy = y + firstDir.y;
        int length = 1;

        Dir4 previousDir = firstDir.opposite();

        while (true) {
            // Have we returned to the proposed tile?
            if (cx == x && cy == y) {
                return length < fullCircuitLength(grid);
            }

            Tile current = tileAt(grid, cx, cy);

            if (current == Tile.EMPTY || current == Tile.BLOCK)
                return false;

            length++;

            // Follow the connection other than the one we arrived through.
            Dir4 nextDir = null;
            for (Dir4 dir : traceDirs.get(current)) {
                if (dir != previousDir) {
                    nextDir = dir;
                    break;
                }
            }

            previousDir = nextDir.opposite();
            cx += nextDir.x;
            cy += nextDir.y;
        }
    }

    private int fullCircuitLength(Tile[][] grid) {
        return Arrays.stream(grid).flatMap(row -> Arrays.stream(row)).mapToInt(tile -> tile == Tile.BLOCK ? 0 : 1).sum();
    }
}
