package aoc2026;

public class Day4 extends AbstractDay {

    public Integer part1(String input) {
        return input.lines()
            .mapToInt(barcode -> solve(barcode).length())
            .sum();
    }

    public Integer part2(String input) {
        String barcode = input.replaceAll("\\s+", "");
        return solve(barcode).length();
    }

    private String solve(String barcode) {
        char[] cs = new char[barcode.length()];
        for (int n = 1; n < barcode.length(); n++) {
            if (solve(barcode, cs, n))
                return new String(cs, 0, n);
        }
        return barcode;
    }

    private boolean solve(String barcode, char[] cs, int n) {
            for (int i = 0; i < n; i++)
                cs[i] = barcode.charAt(i);
            int pos = 0;
            for (int i = n; i < barcode.length(); i++) {
                if (barcode.charAt(i) != '?') {
                    if (cs[pos] == '?') {
                        cs[pos] = barcode.charAt(i);
                    } else if (cs[pos] != barcode.charAt(i)) {
                        return false;
                    }
                }
                pos = (pos + 1) % n;
            }
            return true;
    }
}
