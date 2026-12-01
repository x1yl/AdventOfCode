package year2025.Day05;

import aoc.Day;
import aoc.Inputs;

import java.util.ArrayList;

public class Day05 implements Day {

    @Override
    public String part1(String input) {
        InputData data = readInputData(input);
        return String.valueOf(Day05Part1.solve(data.freshProducts(), data.products()));
    }

    @Override
    public String part2(String input) {
        return String.valueOf(Day05Part2.solve(readInputData(input).freshProducts()));
    }

    public record InputData(ArrayList<String> freshProducts, ArrayList<Long> products) {
    }

    public static InputData readInputData(String input) {
        ArrayList<String> freshProducts = new ArrayList<>();
        ArrayList<Long> products = new ArrayList<>();

        for (String line : Inputs.lines(input)) {
            if (line.contains("-")) {
                freshProducts.add(line);
            } else if (!line.isEmpty()) {
                products.add(Long.parseLong(line));
            }
        }

        freshProducts.sort((a, b) -> {
            long startA = Long.parseLong(a.split("-")[0]);
            long startB = Long.parseLong(b.split("-")[0]);
            return Long.compare(startA, startB);
        });

        return new InputData(freshProducts, products);
    }
}
