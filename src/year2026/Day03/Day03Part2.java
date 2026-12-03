package year2026.Day03;

import java.util.Arrays;
import java.util.List;

import aoc.Inputs;

public class Day03Part2 {
    public static String solve(String input) {
        int count = 0;
        List<String> inputs = Inputs.lines(input);
        char[][] grid = new char[inputs.size()][];

        for (int i = 0; i < inputs.size(); i++) {
            grid[i] = inputs.get(i).toCharArray();
        }
        int[][] index = new int[grid.length * grid[0].length][2];
        int tempInt = 0;

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                char current = grid[r][c];

                if (current == '#') {
                    index[tempInt] = new int[]{r, c};
                    tempInt++;
                }
            }
        }
        index = Arrays.copyOf(index, tempInt);

        for (int i = 0; i < index.length; i++) {
            int r = index[i][0];
            int c = index[i][1];

            for (int j = 0; j < index.length; j++) {
                int r2 = index[j][0];
                int c2 = index[j][1];

                int rDistance = r2 - r;
                int cDistance = c2 - c;

                if (rDistance >= 0 && cDistance > 0) {
                    int r3 = r + cDistance;
                    int c3 = c - rDistance;
                    int r4 = r2 + cDistance;
                    int c4 = c2 - rDistance;

                    if (r3 >= 0 && r3 < grid.length && c3 >= 0 && c3 < grid[r3].length &&
                            r4 >= 0 && r4 < grid.length && c4 >= 0 && c4 < grid[r4].length &&
                            grid[r3][c3] == '#' && grid[r4][c4] == '#') {
                        count++;
                    }
                }
            }
        }

        return String.valueOf(count);
    }
}
