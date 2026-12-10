package aoc2026.utils;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum Dir4 {
    N(0, -1), E(1, 0), S(0, 1), W(-1, 0);

    public static final Dir4[] cachedValues = values();

    public final int x;
    public final int y;

    public Dir4 opposite() {
        return cachedValues[(ordinal() + 2) % 4];
    }
}
