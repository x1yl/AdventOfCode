package year2026.Day02;

public class Day02Part1 {
    public static String solve(String input) {
        String pattern = "roygbv";
        char currentWaypoint = 'r';
        int distance = 0;

        for (int i = 0; i < input.length(); i++) {
            char currentInstruction = input.charAt(i);
            int index = pattern.indexOf(currentWaypoint);
            int instructionIndex = pattern.indexOf(currentInstruction);
            if (instructionIndex > index) {
                distance += instructionIndex - index;
            } else {
                distance += (5-index) + instructionIndex + 1;
            }
            currentWaypoint = currentInstruction;
        }

        return String.valueOf(distance);
    }


}
