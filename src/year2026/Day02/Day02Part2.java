package year2026.Day02;

import java.util.ArrayList;

public class Day02Part2 {
    public static String solve(String input) {
        ArrayList<String> sortedInput = new ArrayList<>();
        String pattern = "rvbgyo";

        for (int i = 0; i < pattern.length(); i++) {
            char waypointChar = pattern.charAt(i);
            for (int j = 0; j < input.length(); j++) {
                if (input.charAt(j) == waypointChar) {
                    sortedInput.add(String.valueOf(waypointChar));
                }
            }
        }
        String sortedInputString = String.join("", sortedInput);
        return Day02Part1.solve(sortedInputString);
    }
}
