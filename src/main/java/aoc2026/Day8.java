package aoc2026;

import java.math.BigInteger;

public class Day8 extends AbstractDay {
    public String part1(String input) {
        Params params = Params.parse(input);
        return slice(params.seed, params.passwordStart, params.passwordLength);
    }

    public String part2(String input) {
        Params params = Params.parse(input);
        return slice(params.seed, params.passwordStart.add(new BigInteger("100000000000000")), params.passwordLength);
    }

    public record Params(String seed, BigInteger passwordStart, int passwordLength) {
        public static Params parse(String input) {
            String[] lines = input.split("\n");
            return new Params(
                lines[0].replace("Seed: ", ""),
                new BigInteger(lines[1].replace("Password start: ", "")).subtract(BigInteger.ONE),
                Integer.parseInt(lines[2].replace("Password length: ", ""))
            );
        }
    }

    private String slice(String seed, BigInteger start, int length) {
        char[] cs = new char[length];
        for (int i = 0; i < length; i++)
            cs[i] = charAt(seed, start.add(BigInteger.valueOf(i)));
        return new String(cs);
    }

    private char charAt(String seed, BigInteger i) {
        //
        // The N characters added on step N
        // Start at: seed.length() + (N-1)*N/2 (inclusive)
        // End at: seed.length() + (N-1)*N/2 + N (exclusive)
        //
        BigInteger L = BigInteger.valueOf(seed.length());
        if (i.compareTo(L) < 0) {
            return seed.charAt(i.intValue());
        } else {
            BigInteger N = triangleRoot(i.subtract(L));
            BigInteger offset = i.subtract(L).subtract(triangle(N));
            //
            // the characters added on step N
            // Start at: N-1
            // End at: N-1 + N
            // IN REVERSE!
            //
            BigInteger charsStart = N.subtract(BigInteger.ONE);
            BigInteger reverseOffset = N.subtract(BigInteger.ONE).subtract(offset);
            return charAt(seed, charsStart.add(reverseOffset));
        }
    }

    private BigInteger triangle(BigInteger n) {
        return n.multiply(n.subtract(BigInteger.ONE)).divide(BigInteger.TWO);
    }

    private BigInteger triangleRoot(BigInteger n) {
        // trirt(n) = (1 + sqrt(1 + 8*n))/2
        BigInteger disc = BigInteger.ONE.add(n.multiply(BigInteger.valueOf(8))).sqrt();
        return BigInteger.ONE.add(disc).divide(BigInteger.TWO);
    }
}
