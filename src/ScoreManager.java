/**
 * ScoreManager - Mengelola sistem penilaian (score), level, dan baris
 *
 * Konsep OOP: Encapsulation, Single Responsibility
 */
public class ScoreManager {

    private static final int[] LINE_POINTS = {0, 100, 300, 500, 800};

    private int score;
    private int level;
    private int totalLines;

    public ScoreManager() { reset(); }

    public void reset() {
        score      = 0;
        level      = 1;
        totalLines = 0;
    }

    // Set level awal dari Settings (dipanggil setelah reset)
    public void setStartLevel(int startLevel) {
        level = Math.max(1, Math.min(10, startLevel));
    }

    public void addLines(int lines) {
        if (lines <= 0) return;
        totalLines += lines;
        int points = (lines < LINE_POINTS.length ? LINE_POINTS[lines] : LINE_POINTS[4]) * level;
        score += points;
        level = (totalLines / 10) + 1;
    }

    public int getDropDelay() {
        return Math.max(100, 800 - (level - 1) * 60);
    }

    public int getScore()      { return score; }
    public int getLevel()      { return level; }
    public int getTotalLines() { return totalLines; }
}
