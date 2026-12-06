package year2026.Day05;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Day05Part1 {

    public static String solve(String input) {
        return solve(input, 3);
    }

    public static String solve(String input, int maxPresses) {
        List<String> buttons = buttons(input);

        List<Integer> reachableValues = new ArrayList<>();
        reachableValues.add(0);

        List<Integer> valuesAfterPreviousPress = new ArrayList<>();
        valuesAfterPreviousPress.add(0);

        for (int press = 0; press < maxPresses; press++) {
            List<Integer> valuesAfterCurrentPress = new ArrayList<>();
            for (int currentValue : valuesAfterPreviousPress) {
                String display = String.valueOf(currentValue);
                for (String button : buttons) {
                    valuesAfterCurrentPress.add(applyButton(button, display));
                }
            }

            valuesAfterPreviousPress = newValues(valuesAfterCurrentPress, reachableValues);
            reachableValues.addAll(valuesAfterPreviousPress);
            reachableValues.sort(Integer::compareTo);
        }

        long sumOfReachableValues = reachableValues.stream()
                .mapToLong(Integer::longValue)
                .sum();

        return String.valueOf(sumOfReachableValues);
    }

    public static List<String> buttons(String input) {
        return Arrays.stream(input.trim().split("\\s+"))
                .map(token -> token.replace("[", "").replace("]", ""))
                .filter(token -> !token.isEmpty())
                .toList();
    }

    private static List<Integer> newValues(List<Integer> candidates, List<Integer> reachableValues) {
        List<Integer> sortedCandidates = new ArrayList<>(candidates);
        sortedCandidates.sort(Integer::compareTo);

        List<Integer> freshValues = new ArrayList<>();
        int previousValue = Integer.MIN_VALUE;
        for (int value : sortedCandidates) {
            if (value != previousValue) {
                previousValue = value;
                if (Collections.binarySearch(reachableValues, value) < 0) {
                    freshValues.add(value);
                }
            }
        }
        return freshValues;
    }

    public static int applyButton(String button, String display) {
        int result = 0;

        if (button.length() == 1 || button.contains("/") || button.contains("*")) {
            result = evaluateExpression(display + button);
        } else if (button.contains("->")) {
            char fromDigit = button.charAt(0);
            char toDigit = button.charAt(3);
            result = Integer.parseInt(display.replace(fromDigit, toDigit));
        } else if (button.equals("oct")) {
            int displayValue = Integer.parseInt(display);
            result = Integer.parseInt(Integer.toOctalString(displayValue));
        } else if (button.equals("bksp") && display.length() > 1) {
            result = Integer.parseInt(display.substring(0, display.length() - 1));
        }
        if (String.valueOf(Math.abs(result)).length() < 5) {
            return result;
        }
        return Integer.parseInt(display);
    }

    public static int evaluateExpression(String expression) {
        String[] tokens = expression.replace(" ", "").split("(?=[*/])|(?<=[*/])");
        int result = Integer.parseInt(tokens[0]);

        for (int tokenIndex = 1; tokenIndex + 1 < tokens.length; tokenIndex += 2) {
            int operand = Integer.parseInt(tokens[tokenIndex + 1]);
            result = tokens[tokenIndex].equals("*") ? result * operand : result / operand;
        }
        return result;
    }
}
