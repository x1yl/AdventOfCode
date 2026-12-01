package aoc;

/**
 * A single day's solution.
 *
 * <p>Implementations are discovered by name, so a day for 2025-12-01 must be the
 * public class {@code year2025.Day01.Day01} with a public no-argument
 * constructor. Returning {@code null} or a blank string means "not solved yet";
 * the framework will not submit it.
 */
public interface Day {

    String part1(String input) throws Exception;

    String part2(String input) throws Exception;
}
