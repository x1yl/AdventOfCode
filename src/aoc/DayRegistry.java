package aoc;

/** Loads day implementations by the {@code yearYYYY.DayDD.DayDD} convention. */
public final class DayRegistry {

    private DayRegistry() {
    }

    public static Day load(Puzzle puzzle) {
        String className = puzzle.packageName() + "." + puzzle.className();
        Class<?> type;
        try {
            type = Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new AocException("No solution found for " + puzzle + " (looked for " + className + ").\n"
                    + "Create it with: java aoc.Aoc generate " + puzzle.year() + " " + puzzle.day());
        }

        if (!Day.class.isAssignableFrom(type)) {
            throw new AocException(className + " does not implement " + Day.class.getName() + ".");
        }

        try {
            return (Day) type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new AocException(className + " needs a public no-argument constructor.", e);
        }
    }

    public static boolean exists(Puzzle puzzle) {
        try {
            Class.forName(puzzle.packageName() + "." + puzzle.className());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
