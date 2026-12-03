package year2026.Day03;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import aoc.Inputs;

public class Day03Part1 {
    public static String solve(String input) {
        int count = 0;
        List<String> inputs = Inputs.lines(input);
        char[][] grid = new char[inputs.size()][];

        for (int i = 0; i < inputs.size(); i++) {
            grid[i] = inputs.get(i).toCharArray();
        }
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                char current = grid[r][c];

                if (current == '#') {
                    for (int r2 = r + 1; r2 < grid.length; r2 ++) {
                        if (grid[r2][c] == '#') {
                            int distance = r2 - r;
                            for (int c2 = c + 1; c2 < grid[r].length; c2 ++) {
                                if (grid[r][c2] == '#' && grid[r2][c2] == '#' && distance == c2 - c) {
/*
                                    System.out.println(r + " " + c);
                                    System.out.println(r + " " + c2);
                                    System.out.println(r2 + " " + c);
                                    System.out.println(r + " " + c2);
                                    System.out.println();
*/
                                    count++;
                                    break;
                                }
                            }

                        }
                    }
                }
            }
        }
        return String.valueOf(count);
    }
}
