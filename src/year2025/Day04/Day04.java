package year2025.Day04;

import aoc.Day;
import aoc.Inputs;

import java.util.ArrayList;

public class Day04 implements Day {

    @Override
    public String part1(String input) {
        return String.valueOf(Day04Part1.solve(readInputData(input)));
    }

    @Override
    public String part2(String input) {
        return String.valueOf(Day04Part2.solve(readInputData(input)));
    }

    private static ArrayList<String> readInputData(String input) {
        ArrayList<String> result = new ArrayList<>();
        for (String line : Inputs.lines(input)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
