import java.io.*;
import java.util.*;

public class ScoreDB {

    private static final String DB_FILE     = "scores.dat";
    private static final int    MAX_ENTRIES = 10;

    public static class Entry implements Comparable<Entry> {
        public final String name;
        public final int    score;
        public final int    seconds;

        public Entry(String name, int score, int seconds) {
            this.name    = name;
            this.score   = score;
            this.seconds = seconds;
        }

        public String formatTime() {
            return String.format("%02d:%02d", seconds / 60, seconds % 60);
        }

        @Override
        public int compareTo(Entry o) {
            return Integer.compare(o.score, this.score);
        }
    }

    public static List<Entry> loadAll() {
        List<Entry> list = new ArrayList<>();
        File f = new File(DB_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", 3);
                if (p.length < 3) continue;
                try {
                    list.add(new Entry(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2])));
                } catch (NumberFormatException ignored) {}
            }
        } catch (IOException ignored) {}
        Collections.sort(list);
        return list;
    }

    public static int getHighScore() {
        List<Entry> all = loadAll();
        return all.isEmpty() ? 0 : all.get(0).score;
    }

    public static boolean saveScore(String name, int score, int seconds) {
        if (name == null || name.isBlank()) name = "HERO";
        name = name.trim().toUpperCase();

        List<Entry> all = loadAll();
        boolean newHigh = all.isEmpty() || score > all.get(0).score;

        all.add(new Entry(name, score, seconds));
        Collections.sort(all);
        if (all.size() > MAX_ENTRIES) all = all.subList(0, MAX_ENTRIES);

        try (PrintWriter pw = new PrintWriter(new FileWriter(DB_FILE))) {
            for (Entry e : all) pw.println(e.name + "|" + e.score + "|" + e.seconds);
        } catch (IOException ignored) {}

        return newHigh;
    }
}
