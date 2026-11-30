/**
 * One line of the leaderboard: a player's name, star rank, days spent and total steps.
 * Entries are ordered by star rank (more stars first), then days spent (fewer first),
 * then total steps (fewer first). Entries equal in all three are tied.
 */
public class LeaderboardEntry implements Comparable<LeaderboardEntry> {
    private final String name;
    private final int stars;
    private final int days;
    private final int steps;

    /**
     * Creates an entry.
     *
     * <p><b>Pre-condition:</b> name is not blank; stars, days and steps are not negative.</p>
     *
     * @param name  the player's name
     * @param stars the star rank reached
     * @param days  the number of days spent
     * @param steps the total number of steps traveled
     */
    public LeaderboardEntry(String name, int stars, int days, int steps) {
        this.name = name.trim();
        this.stars = stars;
        this.days = days;
        this.steps = steps;
    }

    /** @return the player's name */
    public String getName() {
        return name;
    }

    /** @return the star rank reached */
    public int getStars() {
        return stars;
    }

    /** @return the days spent */
    public int getDays() {
        return days;
    }

    /** @return the total steps traveled */
    public int getSteps() {
        return steps;
    }

    /**
     * Compares two entries by the leaderboard rules. The names are not compared.
     *
     * @param other the entry to compare with
     * @return negative if this entry ranks higher, positive if it ranks lower, 0 if tied
     */
    @Override
    public int compareTo(LeaderboardEntry other) {
        if (stars != other.stars) {
            return Integer.compare(other.stars, stars);
        }
        if (days != other.days) {
            return Integer.compare(days, other.days);
        }
        return Integer.compare(steps, other.steps);
    }
}
