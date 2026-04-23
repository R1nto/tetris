import java.io.*;
import java.util.*;

/**
 * LeaderboardManager - Menyimpan top 10 skor ke file lokal
 * 
 * Konsep OOP: Encapsulation, File I/O
 */
public class LeaderboardManager {

    private static final String FILE_NAME = "leaderboard.dat";
    private static final int    MAX_ENTRIES = 10;

    // Inner class untuk satu entri skor
    public static class Entry implements Serializable, Comparable<Entry> {
        private static final long serialVersionUID = 1L;
        public String name;
        public int    score;
        public int    level;
        public int    lines;

        public Entry(String name, int score, int level, int lines) {
            this.name  = name;
            this.score = score;
            this.level = level;
            this.lines = lines;
        }

        @Override
        public int compareTo(Entry other) {
            return Integer.compare(other.score, this.score); // descending
        }
    }

    // ============================================================
    private List<Entry> entries;

    public LeaderboardManager() {
        entries = load();
    }

    // ============================================================
    //  TAMBAH SKOR BARU
    // ============================================================
    public void addEntry(String name, int score, int level, int lines) {
        entries.add(new Entry(name, score, level, lines));
        Collections.sort(entries);
        if (entries.size() > MAX_ENTRIES) {
            entries = entries.subList(0, MAX_ENTRIES);
        }
        save();
    }

    // ============================================================
    //  CEK APAKAH SKOR LAYAK MASUK LEADERBOARD
    // ============================================================
    public boolean isHighScore(int score) {
        if (entries.size() < MAX_ENTRIES) return true;
        return score > entries.get(entries.size() - 1).score;
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    // ============================================================
    //  SIMPAN KE FILE
    // ============================================================
    @SuppressWarnings("unchecked")
    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(new ArrayList<>(entries));
        } catch (IOException e) {
            // Gagal simpan — abaikan saja
        }
    }

    // ============================================================
    //  LOAD DARI FILE
    // ============================================================
    @SuppressWarnings("unchecked")
    private List<Entry> load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (List<Entry>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
