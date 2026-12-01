package year2026.Day01;

import aoc.Inputs;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class Day01Part1 {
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

      int first = 0, second = 0, third = 0;
      int max1 = 0, max2 = 0, max3 = 0;


      for (int i = 0; i < counts.length; i++) {
        if (counts[i] > max1) {
          max3 = max2;
          third = second;
          max2 = max1;
          second = first;
          max1 = counts[i];
          first = i;
        } else if (counts[i] > max2) {
          max3 = max2;
          third = second;
          max2 = counts[i];
          second = i;
        } else if (counts[i] > max3) {
          max3 = counts[i];
          third = i;
        }
      }

      int product =  first * second * third;

      return String.valueOf(product);
    }
}
