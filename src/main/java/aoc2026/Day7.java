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
        // for (String line : input.split("\n")) {
        //     String[] tokens = line.split("\\s+");
        //     if (tokens[2].equals("at")) {
        //         System.out.println(tokens[0] + " = {" + tokens[3] + "}");
        //     } else if (tokens[3].equals("from")) {
        //         System.out.println(tokens[0] + " = " + tokens[4] + " + {" + tokens[2] + "}");
        //     } else {
        //         System.out.println(tokens[0] + " = (" + tokens[3] + " + " + tokens[5] + ") / 2");
        //     }
        // }
        return solve(parse(input)).get("SHOVEL");
    }

    public IntVec2 part2(String input) {
        return solve(parse(input)).get("X");
    }

    private List<Instruction> parse(String input) {
        List<Instruction> rows = new ArrayList<>();
        for (String line : input.split("\n"))
            rows.add(new Instruction(line.split("\\s+")));
        return rows;
    }

    private Map<String, IntVec2> solve(List<Instruction> rows) {
        List<String> pivots = new ArrayList<>();

        Set<String> vars = new HashSet<>();
        for (Instruction row : rows)
            vars.addAll(row.coeffs.keySet());

        for (String var : vars) {
            int rank = pivots.size();

            int iPivot = IntStream.range(rank, rows.size())
                .filter(i -> rows.get(i).coeffs.getInt(var) != 0)
                .findAny()
                .orElse(-1);
            if (iPivot < 0) continue;

            Collections.swap(rows, iPivot, rank);
            pivots.add(var);
            Instruction pivotRow = rows.get(rank);

            int a = pivotRow.coeffs.getInt(var);
            for (int i = 0; i < rows.size(); i++) {
                if (i == rank) continue;

                Instruction row = rows.get(i);
                int b = row.coeffs.getInt(var);
                if (b != 0) {
                    int g = IntMath.gcd(Math.abs(a), Math.abs(b));
                    row.mul(a / g);
                    row.subMul(pivotRow, b / g);
                }
            }
        }

        Map<String, IntVec2> solution = new HashMap<>();
        for (int i = 0; i < pivots.size(); i++) {
            String pivot = pivots.get(i);
            Instruction row = rows.get(i);
            solution.put(pivot, row.pos.div(row.coeffs.getInt(pivot)));
        }

        System.out.println(solution);
        return solution;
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
