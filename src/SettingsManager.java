import java.io.*;
import java.util.Properties;

/**
 * SettingsManager - Menyimpan pengaturan game ke file .properties
 *
 * Konsep OOP: Encapsulation, File I/O
 */
public class SettingsManager {

    private static final String FILE_NAME    = "settings.properties";
    private static final String KEY_GHOST    = "ghost_piece";
    private static final String KEY_MUSIC    = "music";
    private static final String KEY_START_LVL = "start_level";
    private static final String KEY_NAME     = "player_name";

    private Properties props;

    public SettingsManager() {
        props = new Properties();
        props.setProperty(KEY_GHOST,     "true");
        props.setProperty(KEY_MUSIC,     "true");
        props.setProperty(KEY_START_LVL, "1");
        props.setProperty(KEY_NAME,      "");
        load();
    }

    // ---- GETTERS ----
    public boolean isGhostPieceEnabled() {
        return Boolean.parseBoolean(props.getProperty(KEY_GHOST, "true"));
    }

    public boolean isMusicEnabled() {
        return Boolean.parseBoolean(props.getProperty(KEY_MUSIC, "true"));
    }

    public int getStartLevel() {
        try {
            int lvl = Integer.parseInt(props.getProperty(KEY_START_LVL, "1"));
            return Math.max(1, Math.min(10, lvl));
        } catch (NumberFormatException e) { return 1; }
    }

    public String getPlayerName() {
        return props.getProperty(KEY_NAME, "");
    }

    // ---- SETTERS (auto-save) ----
    public void setGhostPieceEnabled(boolean v) { props.setProperty(KEY_GHOST, String.valueOf(v)); save(); }
    public void setMusicEnabled(boolean v)       { props.setProperty(KEY_MUSIC, String.valueOf(v)); save(); }
    public void setStartLevel(int level)         { props.setProperty(KEY_START_LVL, String.valueOf(Math.max(1, Math.min(10, level)))); save(); }
    public void setPlayerName(String name)       { props.setProperty(KEY_NAME, name.trim()); save(); }

    // ---- FILE I/O ----
    private void save() {
        try (FileOutputStream fos = new FileOutputStream(FILE_NAME)) {
            props.store(fos, "Tetris Settings");
        } catch (IOException e) { /* abaikan */ }
    }

    private void load() {
        try (FileInputStream fis = new FileInputStream(FILE_NAME)) {
            props.load(fis);
        } catch (IOException e) { /* file belum ada */ }
    }
}