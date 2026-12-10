package aoc2026.utils;

public record Point(int x, int y) {
    public Point neighbor(Dir4 d) {
        return new Point(x + d.x, y + d.y);
    }
}
