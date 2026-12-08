package aoc2026.utils;

public class IntMath {
    public static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int oldB = b;
            b = a % b;
            a = oldB;
        }
        return a;
    }
}
