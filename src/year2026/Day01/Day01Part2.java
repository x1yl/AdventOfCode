package year2026.Day01;

import java.util.ArrayList;
import java.util.List;

import aoc.Inputs;

public class Day01Part2 {
    public static String solve(String input) {
        List<Integer> nums = new ArrayList<>();

        for (String line : Inputs.lines(input)) {
            if (!line.isBlank()) {
                nums.add(Integer.parseInt(line.trim()));
            }
        }

        int[] counts = new int[1000];

        for (int num : nums) {
            counts[num]++;
        }

        int first = 1000, second = 1000, third = 1000;
        int min1 = 1000, min2 = 1000, min3 = 1000;


        for (int i = 0; i < counts.length; i++) {
            if (counts[i] != 0) {
                if (counts[i] < min1) {
                    min3 = min2;
                    third = second;
                    min2 = min1;
                    second = first;
                    min1 = counts[i];
                    first = i;
                } else if (counts[i] < min2) {
                    min3 = min2;
                    third = second;
                    min2 = counts[i];
                    second = i;
                } else if (counts[i] < min3) {
                    min3 = counts[i];
                    third = i;
                }
            }
        }

        int product =  first * second * third;

        return String.valueOf(product);
    }
}
