import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The ranked list of players, stored in a text file with one line per player:
 * {@code name,stars,days,steps}.
 */
public class Leaderboard {
    private final List<LeaderboardEntry> entries = new ArrayList<>();

    /**
     * Adds an entry and keeps the list ranked.
     *
     * <p><b>Post-condition:</b> the entry is in the list and the list is sorted by the ranking rules;
     * tied entries keep the order they were added in.</p>
     *
     * @param entry the entry to add
     */
    public void add(LeaderboardEntry entry) {
        entries.add(entry);
        Collections.sort(entries);
    }

    /** @return a read-only list of the entries, best first */
    public List<LeaderboardEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Gets the displayed rank of an entry. Tied entries share a rank (1, 1, 3, ...).
     *
     * <p><b>Pre-condition:</b> index is a valid position in the list.</p>
     *
     * @param index the position of the entry in the sorted list (0 is the best)
     * @return the rank number to display
     */
    public int getRankAt(int index) {
        int first = index;
        // Walk back over tied entries so that ties share the same rank number
        while (first > 0 && entries.get(first - 1).compareTo(entries.get(index)) == 0) {
            first--;
        }
        return first + 1;
    }

    /**
     * Reads a leaderboard from a file. A missing file gives an empty leaderboard, and lines that
     * cannot be understood are skipped.
     *
     * @param file the text file
     * @return the leaderboard
     * @throws IOException if the file exists but cannot be read
     */
    public static Leaderboard load(Path file) throws IOException {
        Leaderboard board = new Leaderboard();
        if (!Files.exists(file)) {
            return board;
        }
        // One entry per line: name,stars,days,steps (the name itself may contain commas)
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] parts = line.split(",");
            if (parts.length < 4) {
                continue;
            }
            try {
                int n = parts.length;
                String name = String.join(",", java.util.Arrays.copyOfRange(parts, 0, n - 3));
                board.entries.add(new LeaderboardEntry(name, Integer.parseInt(parts[n - 3].trim()),
                        Integer.parseInt(parts[n - 2].trim()), Integer.parseInt(parts[n - 1].trim())));
            } catch (NumberFormatException e) {
                // skip a line that is not a leaderboard entry
            }
        }
        Collections.sort(board.entries);
        return board;
    }

    /**
     * Writes the leaderboard to a file, replacing its contents. Commas in names are replaced by spaces.
     *
     * @param file the text file
     * @throws IOException if the file cannot be written
     */
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (LeaderboardEntry e : entries) {
            lines.add(e.getName().replace(',', ' ') + "," + e.getStars() + "," + e.getDays() + "," + e.getSteps());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
