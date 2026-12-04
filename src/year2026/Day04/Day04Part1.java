package year2026.Day04;

import java.util.List;

import aoc.Inputs;

public class Day04Part1 {
    public static String solve(String input) {
        List<String> barcodes = Inputs.lines(input);
        int total = 0;
        for (String s : barcodes) {
            int length = s.length();
            int best = length;
            for (int i = 1; i <= length; i++) {
                char[] slot = new char[i];
                boolean ok = true;
                for (int j = 0; j < length && ok; j++) {
                    char c = s.charAt(j);
                    if (c == '?') {
                        continue;
                    }
                    int r = j % i;
                    if (slot[r] == 0) {
                        slot[r] = c;
                    }
                    else if (slot[r] != c) {
                        ok = false;
                    }
                }
                if (ok) {
                    best = i;
                    break;
                }
            }
            total += best;
        }
        return String.valueOf(total);
    }
}
