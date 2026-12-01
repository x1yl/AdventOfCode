package year2025.Day03;

import aoc.Day;
import aoc.Inputs;

public class Day03 implements Day {

    @Override
    public String part1(String input) {
        return Day03Part1.solve(Inputs.lines(input));
    }

    @Override
    public String part2(String input) {
        return Day03Part2.solve(Inputs.lines(input));
    }
}
