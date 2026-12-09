package aoc2026;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import aoc2026.utils.IntMath;
import aoc2026.utils.IntVec2;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

public class Day7 extends AbstractDay {
    
    public IntVec2 part1(String input) {
        return solve(parse(input), "SHOVEL");
    }

    public IntVec2 part2(String input) {
        return solve(parse(input), "X");
    }

    private List<Instruction> parse(String input) {
        List<Instruction> rows = new ArrayList<>();
        for (String line : input.split("\n"))
            rows.add(new Instruction(line.split("\\s+")));
        return rows;
    }

    private IntVec2 solve(List<Instruction> rows, String target) {
        List<String> pivots = new ArrayList<>();

        // process the target var last
        // that way it'll be at the bottom of the upper triangular matrix and not require any back substitution
        Set<String> vars = new HashSet<>();
        for (Instruction row : rows)
            vars.addAll(row.coeffs.keySet());
        vars.remove(target);

        for (String var : vars) {
            Instruction pivotRow = findPivotRow(rows, var, pivots.size());
            if (pivotRow == null) continue;

            pivots.add(var);

            int a = pivotRow.coeffs.getInt(var);
            for (int i = pivots.size(); i < rows.size(); i++) {
                Instruction row = rows.get(i);
                int b = row.coeffs.getInt(var);
                if (b != 0) {
                    int g = IntMath.gcd(Math.abs(a), Math.abs(b));
                    row.mul(a / g);
                    row.subMul(pivotRow, b / g);
                }
            }
        }

        Instruction row = findPivotRow(rows, target, pivots.size());
        return row.pos.div(row.coeffs.getInt(target));
    }

    private Instruction findPivotRow(List<Instruction> rows, String pivot, int start) {
        for (int i = start; i < rows.size(); i++) {
            Instruction row = rows.get(i);
            if (row.coeffs.getInt(pivot) != 0) {
                rows.set(i, rows.get(start));
                rows.set(start, row);
                return row;
            }
        }
        return null;
    }

    public class Instruction {
        public Object2IntMap<String> coeffs = new Object2IntOpenHashMap<>();
        public IntVec2 pos = IntVec2.ZERO;

        public Instruction(String[] tokens) {
            if (tokens[2].equals("at")) {
                coeffs.put(tokens[0], 1);
                pos = IntVec2.parse(tokens[3]);
            } else if (tokens[3].equals("from")) {
                coeffs.put(tokens[0], 1);
                coeffs.put(tokens[4], -1);
                pos = IntVec2.parse(tokens[2]);
            } else {
                coeffs.put(tokens[0], 2);
                coeffs.put(tokens[3], -1);
                coeffs.put(tokens[5], -1);
            }
        }

        public void mul(int n) {
            for (var entry : coeffs.object2IntEntrySet())
                entry.setValue(entry.getIntValue() * n);
            pos = pos.mul(n);
        }

        public void subMul(Instruction row, int n) {
            for (var entry : row.coeffs.object2IntEntrySet()) {
                int newVal = coeffs.getInt(entry.getKey()) - entry.getIntValue() * n;
                if (newVal == 0) {
                    coeffs.removeInt(entry.getKey());
                } else {
                    coeffs.put(entry.getKey(), newVal);
                }
            }
            pos = pos.sub(row.pos.mul(n));
        }
    }
}
