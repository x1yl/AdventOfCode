package aoc;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Identifies a single Advent of Code puzzle.
 *
 * <p>The year and day also determine where the solution lives:
 * {@code year2025.Day01.Day01}.
 */
public record Puzzle(int year, int day) {

    public static final int FIRST_YEAR = 2015;
    public static final int LAST_DAY = 25;

    /** Advent of Code unlocks puzzles at midnight in UTC-5 (Eastern Time). */
    public static final ZoneId AOC_ZONE = ZoneId.of("America/New_York");

    public Puzzle {
        if (year < FIRST_YEAR) {
            throw new AocException("Year must be " + FIRST_YEAR + " or later, got " + year + ".");
        }
        if (day < 1 || day > LAST_DAY) {
            throw new AocException("Day must be between 1 and " + LAST_DAY + ", got " + day + ".");
        }
    }

    public String dayFolder() {
        return String.format("Day%02d", day);
    }

    public String packageName() {
        return "year" + year + "." + dayFolder();
    }

    public String className() {
        return dayFolder();
    }

    /** Today's puzzle, using the timezone Advent of Code releases on. */
    public static Puzzle today() {
        LocalDate date = LocalDate.now(AOC_ZONE);
        if (date.getYear() < FIRST_YEAR) {
            throw new AocException("Advent of Code started in " + FIRST_YEAR + "; today is " + date + ".");
        }
        if (date.getMonthValue() != 12) {
            throw new AocException("Advent of Code runs in December; today is " + date + ".");
        }
        if (date.getDayOfMonth() > LAST_DAY) {
            throw new AocException("There is no puzzle after December " + LAST_DAY + ".");
        }
        return new Puzzle(date.getYear(), date.getDayOfMonth());
    }

    @Override
    public String toString() {
        return year + " day " + day;
    }
}
