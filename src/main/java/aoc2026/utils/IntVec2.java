package aoc2026.utils;

public record IntVec2(int x, int y) {

    public static final IntVec2 ZERO = new IntVec2(0, 0);

    public static final IntVec2 N = new IntVec2(0, -1);
    public static final IntVec2 S = new IntVec2(0, 1);
    public static final IntVec2 E = new IntVec2(1, 0);
    public static final IntVec2 W = new IntVec2(-1, 0);

    public IntVec2 add(IntVec2 v) {
        return new IntVec2(x + v.x, y + v.y);
    }

    public IntVec2 sub(IntVec2 v) {
        return new IntVec2(x - v.x, y - v.y);
    }

    public IntVec2 mul(int n) {
        return new IntVec2(x * n, y * n);
    }

    public IntVec2 div(int n) {
        return new IntVec2(x / n, y / n);
    }

    public IntVec2 negate() {
        return new IntVec2(-x, -y);
    }

    public int dot(IntVec2 v) {
        return x*v.x + y*v.y;
    }

    public int cross(IntVec2 v) {
        return x*v.y - y*v.x;
    }

    public boolean isZero() {
        return x == 0 && y == 0;
    }

    public int magnitudeSquared() {
        return dot(this);
    }

    public int abs() {
        return Math.abs(x) + Math.abs(y);
    }

    public IntVec2 perpRight() {
        return new IntVec2(-y, x);
    }

    public IntVec2 perpLeft() {
        return new IntVec2(y, -x);
    }

    public String toString() {
        return x + "," + y;
    }

    public static IntVec2 parse(String s) {
        String[] parts = s.split(",", 2);
        return new IntVec2(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
}
