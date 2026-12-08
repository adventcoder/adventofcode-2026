package aoc2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import aoc2026.utils.IntMath;
import aoc2026.utils.IntVec2;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

//TODO: cleanup/fixme
public class Day7 extends AbstractDay {
    
    public IntVec2 part1(String input) {
        return eval(parse(input), "SHOVEL");
    }

    public IntVec2 part2(String input) {
        return eval(parse(input), "X");
    }

    private Set<Instruction> parse(String input) {
        Set<Instruction> rows = new HashSet<>();
        for (String line : input.split("\n")) {
            rows.add(new Instruction(line.split("\\s+")));
        }
        return rows;
    }

    private IntVec2 eval(Set<Instruction> rows, String target) {
        Map<String, Instruction> pivotRows = new HashMap<>();
        List<String> pivotVars = new ArrayList<>();

        Queue<String> queue = new ArrayDeque<>();
        queue.add(target);

        while (!queue.isEmpty()) {
            String var = queue.poll();
            pivotVars.add(var);

            Instruction pivotRow = rows.stream()
                .filter(eqn -> eqn.coeffs.getInt(var) != 0)
                .findAny()
                .get();

            rows.remove(pivotRow);
            pivotRows.put(var, pivotRow);

            // Elimination
            int a = pivotRow.coeffs.getInt(var);
            for (Instruction row : rows) {
                int b = row.coeffs.getInt(var);
                if (b != 0) {
                    int g = IntMath.gcd(a, b);
                    row.mul(b / g);
                    row.subMul(pivotRow, a / g);
                }
            }

            for (String depVar : pivotRow.coeffs.keySet()) {
                if (!pivotRows.containsKey(depVar))
                    queue.add(depVar);
            }
        }

        // Back substitution
        Map<String, IntVec2> vals = new HashMap<>();
        for (int i = pivotVars.size() - 1; i >= 0; i--) {
            String var = pivotVars.get(i);
            Instruction row = pivotRows.get(var);

            IntVec2 result = row.pos;
            for (var entry : row.coeffs.object2IntEntrySet()) {
                if (!entry.getKey().equals(var)) {
                    result = result.sub(vals.get(entry.getKey()).mul(entry.getIntValue()));
                }
            }
            vals.put(var, result.div(row.coeffs.getInt(var)));
        }
 
        return vals.get(target);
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
