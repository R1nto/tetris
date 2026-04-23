import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MainMenuPanel - Tampilan main menu Tetris
 * Berisi: Start Game, Leaderboard, Settings, Quit
 *
 * Konsep OOP:
 * - Inheritance  : extends JPanel
 * - Interface    : implements KeyListener
 * - Encapsulation: state menu tersembunyi
 */
public class MainMenuPanel extends JPanel implements KeyListener {

    private enum Screen { MAIN, LEADERBOARD, SETTINGS }

    private static final int W = 460;
    private static final int H = 660;

    private static final Color BG          = new Color(18, 18, 30);
    private static final Color ACCENT      = new Color(100, 180, 255);
    private static final Color TEXT        = new Color(220, 220, 240);
    private static final Color MUTED       = new Color(120, 120, 150);
    private static final Color SELECT_BG   = new Color(40, 60, 100);
    private static final Color SELECT_BORD = new Color(100, 180, 255);
    private static final Color INPUT_BG    = new Color(25, 25, 45);
    private static final Color GREEN       = new Color(80, 220, 120);

    private static final Color[] PIECE_COLORS = {
        new Color(0, 240, 240), new Color(240, 240, 0), new Color(160, 0, 240),
        new Color(0, 240, 0),   new Color(240, 0, 0),   new Color(0, 0, 240),
        new Color(240, 160, 0)
    };

    // ---- State navigasi ----
    private Screen currentScreen = Screen.MAIN;
    private int    selectedIndex = 0;
    private final String[] menuItems = { "START GAME", "LEADERBOARD", "SETTINGS", "QUIT" };

    // ---- State settings ----
    private boolean ghostEnabled;
    private boolean musicEnabled;
    private int     startLevel;
    private String  playerName;        // nama yang sedang diedit (lokal)
    private int     settingsIndex = 0;

    // Index item di settings:
    // 0 = Nama Pemain, 1 = Ghost Piece, 2 = Music, 3 = Start Level, 4 = Kembali
    private final String[] settingsItems = {
        "Nama Pemain", "Ghost Piece", "Music", "Start Level", "Kembali"
    };

    // Mode edit nama: apakah sedang mengetik di field nama
    private boolean editingName = false;

    // ---- Referensi ----
    private final JFrame             frame;
    private final LeaderboardManager leaderboard;
    private final SettingsManager    settings;
    private Runnable onStartGame;

    // ============================================================
    //  CONSTRUCTOR
    // ============================================================
    public MainMenuPanel(JFrame frame, LeaderboardManager leaderboard, SettingsManager settings) {
        this.frame       = frame;
        this.leaderboard = leaderboard;
        this.settings    = settings;

        setPreferredSize(new Dimension(W, H));
        setBackground(BG);
        setFocusable(true);
        addKeyListener(this);
        syncSettingsLocal();
    }

    public void setOnStartGame(Runnable callback) { this.onStartGame = callback; }

    private void syncSettingsLocal() {
        ghostEnabled = settings.isGhostPieceEnabled();
        musicEnabled = settings.isMusicEnabled();
        startLevel   = settings.getStartLevel();
        playerName   = settings.getPlayerName();
    }

    // ============================================================
    //  PAINTING
    // ============================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawDecorativeBlocks(g2);
        switch (currentScreen) {
            case MAIN:        drawMainMenu(g2);    break;
            case LEADERBOARD: drawLeaderboard(g2); break;
            case SETTINGS:    drawSettings(g2);    break;
        }
    }

    private void drawDecorativeBlocks(Graphics2D g) {
        int[][] pos = {
            {20,20},{50,20},{80,20},{110,20},{140,20},{20,50},{20,80},
            {360,20},{390,20},{420,20},{420,50},{420,80},
            {20,600},{50,600},{80,600},{380,600},{410,600},{440,600}
        };
        int[] ci = {0,1,2,3,4,5,6,0,1,2,3,4,5,6,0,1,2,3};
        for (int i = 0; i < pos.length; i++) {
            Color c = PIECE_COLORS[ci[i] % PIECE_COLORS.length];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
            g.fillRect(pos[i][0], pos[i][1], 24, 24);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));
            g.drawRect(pos[i][0], pos[i][1], 24, 24);
        }
    }

    // ---- MAIN MENU ----
    private void drawMainMenu(Graphics2D g) {
        g.setFont(new Font("Monospaced", Font.BOLD, 52));
        FontMetrics fm = g.getFontMetrics();
        String title = "TETRIS";
        g.setColor(ACCENT);
        g.drawString(title, (W - fm.stringWidth(title)) / 2, 160);

        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        fm = g.getFontMetrics();
        String sub = "Pemrograman Berorientasi Objek";
        g.setColor(MUTED);
        g.drawString(sub, (W - fm.stringWidth(sub)) / 2, 185);

        // Tampilkan nama pemain saat ini jika sudah diisi
        String pn = settings.getPlayerName();
        if (!pn.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.PLAIN, 12));
            fm = g.getFontMetrics();
            String greeting = "Halo, " + pn + "!";
            g.setColor(GREEN);
            g.drawString(greeting, (W - fm.stringWidth(greeting)) / 2, 210);
        }

        int startY = 270;
        int itemH  = 56;
        for (int i = 0; i < menuItems.length; i++) {
            int x = 100, y = startY + i * itemH, bw = W - 200, bh = 44;
            if (i == selectedIndex) {
                g.setColor(SELECT_BG);
                g.fillRoundRect(x, y, bw, bh, 10, 10);
                g.setColor(SELECT_BORD);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(x, y, bw, bh, 10, 10);
                g.setStroke(new BasicStroke(1));
                g.setColor(Color.WHITE);
            } else {
                g.setColor(new Color(40, 40, 60));
                g.fillRoundRect(x, y, bw, bh, 10, 10);
                g.setColor(MUTED);
                g.drawRoundRect(x, y, bw, bh, 10, 10);
                g.setColor(TEXT);
            }
            g.setFont(new Font("Monospaced", Font.BOLD, 15));
            fm = g.getFontMetrics();
            g.drawString(menuItems[i], x + (bw - fm.stringWidth(menuItems[i])) / 2, y + 28);
        }

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(MUTED);
        String hint = "[v/^] navigasi    [ENTER] pilih";
        g.drawString(hint, (W - g.getFontMetrics().stringWidth(hint)) / 2, H - 30);
    }

    // ---- LEADERBOARD ----
    private void drawLeaderboard(Graphics2D g) {
        drawScreenTitle(g, "LEADERBOARD");
        List<LeaderboardManager.Entry> entries = leaderboard.getEntries();

        int tableX = 40, tableY = 160, rowH = 38;

        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(ACCENT);
        g.drawString("#",     tableX,       tableY);
        g.drawString("NAMA",  tableX + 40,  tableY);
        g.drawString("SKOR",  tableX + 180, tableY);
        g.drawString("LVL",   tableX + 280, tableY);
        g.drawString("BARIS", tableX + 340, tableY);
        g.setColor(MUTED);
        g.drawLine(tableX, tableY + 8, W - tableX, tableY + 8);

        if (entries.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.PLAIN, 13));
            g.setColor(MUTED);
            String msg = "Belum ada skor. Ayo main dulu!";
            g.drawString(msg, (W - g.getFontMetrics().stringWidth(msg)) / 2, tableY + 80);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                LeaderboardManager.Entry e = entries.get(i);
                int y = tableY + 20 + (i + 1) * rowH;
                if (i % 2 == 0) {
                    g.setColor(new Color(30, 30, 50));
                    g.fillRect(tableX - 5, y - 20, W - 2 * tableX + 10, rowH);
                }
                if      (i == 0) g.setColor(new Color(255, 215, 0));
                else if (i == 1) g.setColor(new Color(192, 192, 192));
                else if (i == 2) g.setColor(new Color(205, 127, 50));
                else              g.setColor(TEXT);
                g.setFont(new Font("Monospaced", Font.BOLD, 13));
                g.drawString(String.valueOf(i + 1),          tableX,       y);
                g.drawString(truncate(e.name, 12),           tableX + 40,  y);
                g.drawString(String.format("%06d", e.score), tableX + 180, y);
                g.drawString(String.valueOf(e.level),        tableX + 280, y);
                g.drawString(String.valueOf(e.lines),        tableX + 340, y);
            }
        }
        drawBackHint(g);
    }

    // ---- SETTINGS ----
    private void drawSettings(Graphics2D g) {
        drawScreenTitle(g, "SETTINGS");

        int startY = 155;
        int itemH  = 82;

        for (int i = 0; i < settingsItems.length; i++) {
            int x = 50, y = startY + i * itemH, bw = W - 100, bh = 64;
            boolean selected = (i == settingsIndex);

            // Background item
            if (selected) {
                g.setColor(SELECT_BG);
                g.fillRoundRect(x, y, bw, bh, 10, 10);
                g.setColor(SELECT_BORD);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(x, y, bw, bh, 10, 10);
                g.setStroke(new BasicStroke(1));
            } else {
                g.setColor(new Color(30, 30, 50));
                g.fillRoundRect(x, y, bw, bh, 10, 10);
                g.setColor(MUTED);
                g.drawRoundRect(x, y, bw, bh, 10, 10);
            }

            // Label
            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            g.setColor(selected ? Color.WHITE : TEXT);
            g.drawString(settingsItems[i], x + 16, y + 22);

            // ---- Nilai / input per item ----
            switch (i) {
                case 0: // Nama Pemain — tampilkan field teks
                    drawNameField(g, x, y, bw, selected);
                    break;
                case 1: // Ghost Piece
                    drawToggle(g, x, y, bw, bh, ghostEnabled);
                    break;
                case 2: // Music
                    drawToggle(g, x, y, bw, bh, musicEnabled);
                    break;
                case 3: // Start Level
                    drawLevelSelector(g, x, y, bw, bh);
                    break;
                case 4: // Kembali — tidak ada value
                    break;
            }
        }

        // Petunjuk bawah
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(MUTED);
        String hint = editingName
            ? "[ENTER] simpan nama    [ESC] batal"
            : "[ENTER/</> ] ubah    [ESC] kembali";
        g.drawString(hint, (W - g.getFontMetrics().stringWidth(hint)) / 2, H - 18);
    }

    // ---- Field teks nama ----
    private void drawNameField(Graphics2D g, int itemX, int itemY, int itemW, boolean selected) {
        int fx = itemX + 16, fy = itemY + 32, fw = itemW - 32, fh = 24;

        // Background field
        g.setColor(INPUT_BG);
        g.fillRoundRect(fx, fy, fw, fh, 6, 6);

        if (editingName && selected) {
            // Border berkedip saat edit
            g.setColor(ACCENT);
            g.setStroke(new BasicStroke(1.5f));
        } else {
            g.setColor(selected ? MUTED : new Color(50, 50, 70));
            g.setStroke(new BasicStroke(1));
        }
        g.drawRoundRect(fx, fy, fw, fh, 6, 6);
        g.setStroke(new BasicStroke(1));

        // Teks nama + kursor
        String display = playerName + (editingName && selected ? "_" : "");
        if (display.isEmpty() && !editingName) display = "(belum diisi)";

        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(playerName.isEmpty() ? MUTED : Color.WHITE);
        // Clip agar tidak meluber
        g.setClip(fx + 4, fy, fw - 8, fh + 2);
        g.drawString(display, fx + 6, fy + 17);
        g.setClip(null);
    }

    // ---- Toggle ON/OFF ----
    private void drawToggle(Graphics2D g, int x, int y, int bw, int bh, boolean on) {
        int tw = 52, th = 26;
        int tx = x + bw - tw - 16, ty = y + (bh - th) / 2;
        Color trackOn  = new Color(60, 160, 100);
        Color trackOff = new Color(60, 60, 80);
        g.setColor(on ? trackOn : trackOff);
        g.fillRoundRect(tx, ty, tw, th, th, th);
        g.setColor(Color.WHITE);
        int cx = on ? tx + tw - th / 2 - 2 : tx + th / 2;
        g.fillOval(cx - th/2 + 3, ty + 3, th - 6, th - 6);
    }

    // ---- Level selector ----
    private void drawLevelSelector(Graphics2D g, int x, int y, int bw, int bh) {
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        String val = "< " + startLevel + " >";
        g.setColor(ACCENT);
        g.drawString(val, x + bw - fm.stringWidth(val) - 16, y + bh / 2 + 6);
    }

    private void drawScreenTitle(Graphics2D g, String title) {
        g.setFont(new Font("Monospaced", Font.BOLD, 26));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(ACCENT);
        g.drawString(title, (W - fm.stringWidth(title)) / 2, 100);
        g.setColor(MUTED);
        g.drawLine(60, 115, W - 60, 115);
    }

    private void drawBackHint(Graphics2D g) {
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(MUTED);
        String hint = "[ESC] kembali ke menu";
        g.drawString(hint, (W - g.getFontMetrics().stringWidth(hint)) / 2, H - 30);
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }

    // ============================================================
    //  KEY LISTENER
    // ============================================================
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        switch (currentScreen) {
            case MAIN:        handleMainKey(key);        break;
            case LEADERBOARD: handleLeaderboardKey(key); break;
            case SETTINGS:    handleSettingsKey(key);    break;
        }
        repaint();
    }

    private void handleMainKey(int key) {
        if (key == KeyEvent.VK_UP)    selectedIndex = (selectedIndex - 1 + menuItems.length) % menuItems.length;
        if (key == KeyEvent.VK_DOWN)  selectedIndex = (selectedIndex + 1) % menuItems.length;
        if (key == KeyEvent.VK_ENTER) {
            switch (selectedIndex) {
                case 0: if (onStartGame != null) onStartGame.run(); break;
                case 1: currentScreen = Screen.LEADERBOARD; break;
                case 2:
                    syncSettingsLocal();
                    settingsIndex = 0;
                    editingName   = false;
                    currentScreen = Screen.SETTINGS;
                    break;
                case 3: System.exit(0); break;
            }
        }
    }

    private void handleLeaderboardKey(int key) {
        if (key == KeyEvent.VK_ESCAPE) currentScreen = Screen.MAIN;
    }

    private void handleSettingsKey(int key) {
        // ---- Mode edit nama aktif ----
        if (editingName) {
            if (key == KeyEvent.VK_ESCAPE) {
                // Batal edit, kembalikan nama dari settings
                playerName  = settings.getPlayerName();
                editingName = false;
            } else if (key == KeyEvent.VK_ENTER) {
                // Simpan nama
                settings.setPlayerName(playerName);
                editingName = false;
            } else if (key == KeyEvent.VK_BACK_SPACE && playerName.length() > 0) {
                playerName = playerName.substring(0, playerName.length() - 1);
            }
            return;
        }

        // ---- Navigasi normal ----
        if (key == KeyEvent.VK_ESCAPE) { currentScreen = Screen.MAIN; return; }
        if (key == KeyEvent.VK_UP)   settingsIndex = (settingsIndex - 1 + settingsItems.length) % settingsItems.length;
        if (key == KeyEvent.VK_DOWN) settingsIndex = (settingsIndex + 1) % settingsItems.length;

        if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT) {
            switch (settingsIndex) {
                case 0: // Nama Pemain — aktifkan mode edit
                    editingName = true;
                    break;
                case 1: // Ghost Piece
                    ghostEnabled = !ghostEnabled;
                    settings.setGhostPieceEnabled(ghostEnabled);
                    break;
                case 2: // Music
                    musicEnabled = !musicEnabled;
                    settings.setMusicEnabled(musicEnabled);
                    break;
                case 3: // Start Level
                    if (key == KeyEvent.VK_LEFT)  startLevel = Math.max(1,  startLevel - 1);
                    else                           startLevel = Math.min(10, startLevel + 1);
                    settings.setStartLevel(startLevel);
                    break;
                case 4: // Kembali
                    currentScreen = Screen.MAIN;
                    break;
            }
        }
    }

    // ---- Tangkap ketikan karakter saat edit nama ----
    @Override
    public void keyTyped(KeyEvent e) {
        if (currentScreen != Screen.SETTINGS || !editingName) return;
        char c = e.getKeyChar();
        if ((Character.isLetterOrDigit(c) || c == ' ') && playerName.length() < 15) {
            playerName += Character.toUpperCase(c);
            repaint();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
}