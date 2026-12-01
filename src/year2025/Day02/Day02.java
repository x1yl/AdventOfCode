package year2025.Day02;

import aoc.Day;

import java.util.ArrayList;
import java.util.List;

public class Day02 implements Day {

    @Override
    public String part1(String input) {
        return Day02Part1.solve(parseProductIDs(input));
    }

    @Override
    public String part2(String input) {
        return Day02Part2.solve(parseProductIDs(input));
    }

    private static List<Long> parseProductIDs(String input) {
        List<Long> productIDs = new ArrayList<>();
        for (String range : input.split(",")) {
            String[] parts = range.split("-");
            long first = Long.parseLong(parts[0].trim());
            long second = Long.parseLong(parts[1].trim());
            for (long id = first; id <= second; id++) {
                productIDs.add(id);
            }
        }
        return productIDs;
    }
}
