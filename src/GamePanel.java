import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * GamePanel - Panel utama: rendering + game loop + input
 *
 * Konsep OOP:
 * - Inheritance  : extends JPanel
 * - Encapsulation: state tersembunyi
 * - Event-driven : KeyListener
 *
 * Fitur Hold/Swap:
 * - Tekan C atau SHIFT untuk menyimpan piece aktif ke slot HOLD
 * - Jika slot HOLD sudah terisi, piece aktif dan hold ditukar
 * - Piece yang baru diambil dari hold di-reset ke posisi spawn
 * - canHold menjadi false setelah swap — reset saat piece baru muncul
 *   (mencegah spam hold tanpa batas)
 */
public class GamePanel extends JPanel implements KeyListener {

    private static final int CELL_SIZE    = 30;
    private static final int BOARD_WIDTH  = Board.COLS * CELL_SIZE;
    private static final int BOARD_HEIGHT = Board.ROWS * CELL_SIZE;
    private static final int PANEL_WIDTH  = BOARD_WIDTH + 160;
    private static final int PANEL_HEIGHT = BOARD_HEIGHT + 60;

    private static final Color BG_COLOR     = new Color(18, 18, 30);
    private static final Color BOARD_BG     = new Color(28, 28, 45);
    private static final Color GRID_COLOR   = new Color(45, 45, 65);
    private static final Color TEXT_COLOR   = new Color(220, 220, 240);
    private static final Color ACCENT_COLOR = new Color(100, 180, 255);
    private static final Color GHOST_COLOR  = new Color(255, 255, 255, 40);
    private static final Color MUTED        = new Color(120, 120, 150);
    private static final Color HOLD_LOCKED  = new Color(80, 80, 100);   // warna tanda hold terkunci

    // ---- Komponen game ----
    private Board              board;
    private ScoreManager       scoreManager;
    private SettingsManager    settings;
    private LeaderboardManager leaderboard;
    private Tetromino          currentPiece;
    private Tetromino          nextPiece;
    private Tetromino          holdPiece;      // piece yang disimpan di slot hold
    private boolean            canHold;        // boleh hold lagi? reset saat piece baru
    private Random             random;
    private Timer              gameTimer;

    // ---- State ----
    private boolean gameOver    = false;
    private boolean paused      = false;
    private boolean gameStarted = false;
    private boolean enteringName = false;
    private StringBuilder playerName = new StringBuilder();

    private Runnable onBackToMenu;

    // ============================================================
    //  CONSTRUCTOR
    // ============================================================
    public GamePanel(SettingsManager settings, LeaderboardManager leaderboard) {
        this.settings    = settings;
        this.leaderboard = leaderboard;
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(BG_COLOR);
        setFocusable(true);
        addKeyListener(this);
        board        = new Board();
        scoreManager = new ScoreManager();
        random       = new Random();
    }

    public void setOnBackToMenu(Runnable cb) { this.onBackToMenu = cb; }

    // ============================================================
    //  START GAME
    // ============================================================
    public void startGame() {
        board.clear();
        scoreManager.reset();
        scoreManager.setStartLevel(settings.getStartLevel());
        gameOver     = false;
        paused       = false;
        gameStarted  = true;
        enteringName = false;
        playerName   = new StringBuilder();
        holdPiece    = null;     // reset hold slot
        canHold      = true;
        nextPiece    = spawnPiece();
        currentPiece = spawnPiece();
        if (gameTimer != null) gameTimer.stop();
        gameTimer = new Timer(scoreManager.getDropDelay(), e -> gameTick());
        gameTimer.start();
        requestFocusInWindow();
    }

    // ============================================================
    //  HOLD / SWAP
    // ============================================================
    private void holdCurrentPiece() {
        if (!canHold) return;   // sudah swap di giliran ini, tidak boleh lagi

        if (holdPiece == null) {
            // Slot kosong: simpan piece aktif, ambil nextPiece sebagai current
            holdPiece    = new Tetromino(currentPiece.getType()); // simpan tipe (shape di-reset)
            currentPiece = nextPiece;
            nextPiece    = spawnPiece();
        } else {
            // Slot terisi: tukar current <-> hold
            Tetromino temp = new Tetromino(holdPiece.getType());  // ambil dari hold (fresh/spawn)
            holdPiece      = new Tetromino(currentPiece.getType()); // simpan current ke hold
            currentPiece   = temp;
        }

        // Reset posisi piece baru ke tengah atas
        currentPiece.setX(3);
        currentPiece.setY(0);

        canHold = false;  // kunci hold sampai piece berikutnya
        repaint();
    }

    // ============================================================
    //  GAME LOOP
    // ============================================================
    private void gameTick() {
        if (gameOver || paused) return;
        if (board.isValidPosition(currentPiece, 0, 1)) currentPiece.moveDown();
        else lockPiece();
        repaint();
    }

    private void lockPiece() {
        board.placePiece(currentPiece);
        int lines = board.clearFullLines();
        scoreManager.addLines(lines);
        gameTimer.setDelay(scoreManager.getDropDelay());

        if (board.isGameOver()) {
            gameOver = true;
            gameTimer.stop();
            handleGameOver();
            repaint();
            return;
        }

        currentPiece = nextPiece;
        nextPiece    = spawnPiece();
        canHold      = true;   // piece baru → boleh hold lagi
    }

    private void handleGameOver() {
        if (!leaderboard.isHighScore(scoreManager.getScore())) return;
        String savedName = settings.getPlayerName();
        if (!savedName.isEmpty()) {
            leaderboard.addEntry(savedName, scoreManager.getScore(),
                                 scoreManager.getLevel(), scoreManager.getTotalLines());
        } else {
            enteringName = true;
        }
    }

    private Tetromino spawnPiece() { return new Tetromino(random.nextInt(7)); }

    private void hardDrop() {
        while (board.isValidPosition(currentPiece, 0, 1)) currentPiece.moveDown();
        lockPiece();
        repaint();
    }

    private int getGhostY() {
        int ghostY = currentPiece.getY();
        while (true) {
            int[][] shape = currentPiece.getShape();
            int px = currentPiece.getX();
            boolean ok = true;
            for (int r = 0; r < shape.length && ok; r++)
                for (int c = 0; c < shape[r].length && ok; c++) {
                    if (shape[r][c] == 0) continue;
                    int ny = ghostY + r + 1;
                    if (ny >= Board.ROWS || (ny >= 0 && board.getCellColor(ny, px + c) != null)) ok = false;
                }
            if (!ok) break;
            ghostY++;
        }
        return ghostY;
    }

    // ============================================================
    //  PAINTING
    // ============================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ox = 10, oy = 10;
        drawBoard(g2, ox, oy);
        drawSidebar(g2, ox + BOARD_WIDTH + 15, oy);
        drawStatusBar(g2, ox, oy + BOARD_HEIGHT + 5);
        if (!gameStarted)              drawOverlay(g2, ox, oy, "TETRIS", "Tekan ENTER untuk mulai");
        if (paused && !gameOver)       drawOverlay(g2, ox, oy, "PAUSE", "Tekan P untuk lanjut");
        if (gameOver && !enteringName) drawGameOverOverlay(g2, ox, oy);
        if (enteringName)              drawNameInputOverlay(g2, ox, oy);
    }

    private void drawBoard(Graphics2D g, int ox, int oy) {
        g.setColor(BOARD_BG); g.fillRect(ox, oy, BOARD_WIDTH, BOARD_HEIGHT);
        g.setColor(GRID_COLOR);
        for (int r = 0; r <= Board.ROWS; r++) g.drawLine(ox, oy+r*CELL_SIZE, ox+BOARD_WIDTH, oy+r*CELL_SIZE);
        for (int c = 0; c <= Board.COLS; c++) g.drawLine(ox+c*CELL_SIZE, oy, ox+c*CELL_SIZE, oy+BOARD_HEIGHT);
        for (int r = 0; r < Board.ROWS; r++)
            for (int c = 0; c < Board.COLS; c++) {
                Color col = board.getCellColor(r, c);
                if (col != null) drawCell(g, ox+c*CELL_SIZE, oy+r*CELL_SIZE, col);
            }
        if (currentPiece != null && !gameOver) {
            if (settings.isGhostPieceEnabled()) drawPieceAt(g, ox, oy, currentPiece, currentPiece.getX(), getGhostY(), true);
            drawPieceAt(g, ox, oy, currentPiece, currentPiece.getX(), currentPiece.getY(), false);
        }
        g.setColor(ACCENT_COLOR); g.setStroke(new BasicStroke(2));
        g.drawRect(ox, oy, BOARD_WIDTH, BOARD_HEIGHT); g.setStroke(new BasicStroke(1));
    }

    private void drawPieceAt(Graphics2D g, int ox, int oy, Tetromino piece, int px, int py, boolean ghost) {
        int[][] shape = piece.getShape();
        for (int r = 0; r < shape.length; r++)
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] == 0) continue;
                int x = ox+(px+c)*CELL_SIZE, y = oy+(py+r)*CELL_SIZE;
                if (ghost) {
                    g.setColor(GHOST_COLOR); g.fillRect(x+2, y+2, CELL_SIZE-4, CELL_SIZE-4);
                    Color pc = piece.getColor();
                    g.setColor(new Color(pc.getRed(), pc.getGreen(), pc.getBlue(), 80));
                    g.drawRect(x+1, y+1, CELL_SIZE-3, CELL_SIZE-3);
                } else drawCell(g, x, y, piece.getColor());
            }
    }

    private void drawCell(Graphics2D g, int x, int y, Color color) {
        g.setColor(color); g.fillRect(x+1, y+1, CELL_SIZE-2, CELL_SIZE-2);
        g.setColor(color.brighter().brighter());
        g.fillRect(x+1, y+1, CELL_SIZE-2, 3); g.fillRect(x+1, y+1, 3, CELL_SIZE-2);
        g.setColor(color.darker().darker());
        g.fillRect(x+1, y+CELL_SIZE-4, CELL_SIZE-2, 3); g.fillRect(x+CELL_SIZE-4, y+1, 3, CELL_SIZE-2);
    }

    // ---- SIDEBAR: nama, HOLD box, NEXT box, kontrol ----
    private void drawSidebar(Graphics2D g, int ox, int oy) {
        int curY = oy;

        // Nama pemain
        String name = settings.getPlayerName();
        if (!name.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.BOLD, 11));
            g.setColor(new Color(80, 220, 120));
            g.drawString(name, ox, curY + 12);
            curY += 18;
        }

        // ---- HOLD BOX ----
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(canHold ? ACCENT_COLOR : HOLD_LOCKED);
        g.drawString(canHold ? "HOLD" : "HOLD (X)", ox, curY + 16);

        int ps = 4 * CELL_SIZE;  // ukuran preview box = 4 sel
        int holdBoxY = curY + 20;

        // Background hold box
        g.setColor(new Color(20, 20, 38));
        g.fillRect(ox, holdBoxY, ps, ps);

        // Border: kuning jika ada isi, abu jika kosong atau terkunci
        if (holdPiece != null && canHold) {
            g.setColor(new Color(255, 215, 0));         // emas: hold tersedia
        } else if (holdPiece != null) {
            g.setColor(new Color(100, 100, 130));       // abu: hold terkunci
        } else {
            g.setColor(GRID_COLOR);                     // abu gelap: kosong
        }
        g.setStroke(new BasicStroke(canHold && holdPiece != null ? 2 : 1));
        g.drawRect(ox, holdBoxY, ps, ps);
        g.setStroke(new BasicStroke(1));

        // Gambar piece di dalam hold box
        if (holdPiece != null) {
            int[][] shape = holdPiece.getShape();
            int offX = (4 - shape[0].length) / 2;
            int offY2 = (4 - shape.length) / 2;
            for (int r = 0; r < shape.length; r++)
                for (int c = 0; c < shape[r].length; c++) {
                    if (shape[r][c] == 0) continue;
                    int px = ox + (offX + c) * CELL_SIZE;
                    int py = holdBoxY + (offY2 + r) * CELL_SIZE;
                    // Gambar dengan warna redup jika hold terkunci
                    Color pieceColor = holdPiece.getColor();
                    if (!canHold) {
                        pieceColor = new Color(
                            pieceColor.getRed() / 3,
                            pieceColor.getGreen() / 3,
                            pieceColor.getBlue() / 3
                        );
                    }
                    drawCell(g, px, py, pieceColor);
                }
        } else {
            // Label kosong di tengah
            g.setFont(new Font("Monospaced", Font.PLAIN, 10));
            g.setColor(MUTED);
            String empty = "kosong";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(empty, ox + (ps - fm.stringWidth(empty)) / 2, holdBoxY + ps / 2 + 5);
        }

        curY = holdBoxY + ps + 12;

        // ---- NEXT BOX ----
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(ACCENT_COLOR);
        g.drawString("NEXT", ox, curY + 16);

        int nextBoxY = curY + 20;
        g.setColor(BOARD_BG); g.fillRect(ox, nextBoxY, ps, ps);
        g.setColor(GRID_COLOR); g.drawRect(ox, nextBoxY, ps, ps);

        if (nextPiece != null) {
            int[][] shape = nextPiece.getShape();
            int offX = (4 - shape[0].length) / 2, offY2 = (4 - shape.length) / 2;
            for (int r = 0; r < shape.length; r++)
                for (int c = 0; c < shape[r].length; c++) {
                    if (shape[r][c] == 0) continue;
                    drawCell(g, ox+(offX+c)*CELL_SIZE, nextBoxY+(offY2+r)*CELL_SIZE, nextPiece.getColor());
                }
        }

        curY = nextBoxY + ps + 16;

        // ---- KONTROL ----
        g.setColor(ACCENT_COLOR); g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.drawString("KONTROL:", ox, curY);
        curY += 14;
        g.setColor(TEXT_COLOR); g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        String[] ctrl = {"< > : Gerak","^   : Rotasi","v   : Cepat","SPC : Drop","C   : Hold","P   : Pause","ESC : Menu"};
        for (String s : ctrl) { g.drawString(s, ox, curY); curY += 14; }
    }

    private void drawStatusBar(Graphics2D g, int ox, int oy) {
        g.setFont(new Font("Monospaced", Font.BOLD, 13)); g.setColor(TEXT_COLOR);
        g.drawString(String.format("SCORE: %06d", scoreManager.getScore()), ox, oy+20);
        g.drawString(String.format("LEVEL: %02d",  scoreManager.getLevel()), ox+180, oy+20);
        g.drawString(String.format("LINES: %03d",  scoreManager.getTotalLines()), ox+290, oy+20);
    }

    private void drawOverlay(Graphics2D g, int ox, int oy, String title, String sub) {
        g.setColor(new Color(0,0,0,160)); g.fillRect(ox, oy, BOARD_WIDTH, BOARD_HEIGHT);
        g.setFont(new Font("Monospaced", Font.BOLD, 28)); FontMetrics fm = g.getFontMetrics();
        g.setColor(ACCENT_COLOR); g.drawString(title, ox+(BOARD_WIDTH-fm.stringWidth(title))/2, oy+BOARD_HEIGHT/2-10);
        g.setFont(new Font("Monospaced", Font.PLAIN, 13)); fm = g.getFontMetrics();
        g.setColor(TEXT_COLOR); g.drawString(sub, ox+(BOARD_WIDTH-fm.stringWidth(sub))/2, oy+BOARD_HEIGHT/2+20);
    }

    private void drawGameOverOverlay(Graphics2D g, int ox, int oy) {
        g.setColor(new Color(0,0,0,180)); g.fillRect(ox, oy, BOARD_WIDTH, BOARD_HEIGHT);
        int cx = ox+BOARD_WIDTH/2, cy = oy+BOARD_HEIGHT/2;
        g.setFont(new Font("Monospaced", Font.BOLD, 26)); g.setColor(new Color(255,80,80));
        String go = "GAME OVER"; g.drawString(go, cx-g.getFontMetrics().stringWidth(go)/2, cy-60);
        String sn = settings.getPlayerName();
        if (!sn.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.PLAIN, 12)); g.setColor(new Color(80,220,120));
            g.drawString(sn, cx-g.getFontMetrics().stringWidth(sn)/2, cy-38);
        }
        g.setFont(new Font("Monospaced", Font.BOLD, 14)); g.setColor(ACCENT_COLOR);
        String sc = "SKOR: " + String.format("%06d", scoreManager.getScore());
        g.drawString(sc, cx-g.getFontMetrics().stringWidth(sc)/2, cy-15);
        g.setFont(new Font("Monospaced", Font.PLAIN, 12)); g.setColor(TEXT_COLOR);
        String[] hints = {"ENTER : Main lagi", "ESC   : Kembali ke Menu"};
        for (int i = 0; i < hints.length; i++)
            g.drawString(hints[i], cx-g.getFontMetrics().stringWidth(hints[i])/2, cy+18+i*20);
    }

    private void drawNameInputOverlay(Graphics2D g, int ox, int oy) {
        g.setColor(new Color(0,0,0,200)); g.fillRect(ox, oy, BOARD_WIDTH, BOARD_HEIGHT);
        int cx = ox+BOARD_WIDTH/2, cy = oy+BOARD_HEIGHT/2;
        g.setFont(new Font("Monospaced", Font.BOLD, 15)); g.setColor(new Color(255,215,0));
        String hs = "HIGH SCORE!"; g.drawString(hs, cx-g.getFontMetrics().stringWidth(hs)/2, cy-80);
        g.setFont(new Font("Monospaced", Font.BOLD, 13)); g.setColor(ACCENT_COLOR);
        String sc = "Skor: " + String.format("%06d", scoreManager.getScore());
        g.drawString(sc, cx-g.getFontMetrics().stringWidth(sc)/2, cy-55);
        g.setFont(new Font("Monospaced", Font.PLAIN, 12)); g.setColor(MUTED);
        String p1 = "Nama belum diisi di Settings.";
        String p2 = "Masukkan namamu sekarang:";
        g.drawString(p1, cx-g.getFontMetrics().stringWidth(p1)/2, cy-28);
        g.drawString(p2, cx-g.getFontMetrics().stringWidth(p2)/2, cy-10);
        String name = playerName.toString() + "_";
        g.setFont(new Font("Monospaced", Font.BOLD, 15)); FontMetrics fm = g.getFontMetrics();
        int bw=200, bh=34, bx=cx-bw/2, by=cy+8;
        g.setColor(new Color(40,40,70)); g.fillRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(ACCENT_COLOR); g.setStroke(new BasicStroke(1.5f)); g.drawRoundRect(bx, by, bw, bh, 8, 8); g.setStroke(new BasicStroke(1));
        g.setColor(Color.WHITE); g.drawString(name, bx+(bw-fm.stringWidth(name))/2, by+23);
        g.setFont(new Font("Monospaced", Font.PLAIN, 10)); g.setColor(MUTED);
        String tip = "Tip: isi nama permanen di Settings";
        g.drawString(tip, cx-g.getFontMetrics().stringWidth(tip)/2, cy+58);
        g.drawString("[ENTER] simpan", cx-g.getFontMetrics().stringWidth("[ENTER] simpan")/2, cy+72);
    }

    // ============================================================
    //  KEY LISTENER
    // ============================================================
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // Mode input nama
        if (enteringName) {
            if (key == KeyEvent.VK_BACK_SPACE && playerName.length() > 0) playerName.deleteCharAt(playerName.length()-1);
            else if (key == KeyEvent.VK_ENTER) {
                String name = playerName.toString().trim();
                if (name.isEmpty()) name = "PLAYER";
                leaderboard.addEntry(name, scoreManager.getScore(), scoreManager.getLevel(), scoreManager.getTotalLines());
                enteringName = false;
            }
            repaint(); return;
        }

        if (key == KeyEvent.VK_ESCAPE) {
            if (gameTimer != null) gameTimer.stop();
            gameStarted = false;
            if (onBackToMenu != null) onBackToMenu.run();
            return;
        }
        if (key == KeyEvent.VK_ENTER && gameOver) { startGame(); return; }
        if (!gameStarted || gameOver) return;

        if (key == KeyEvent.VK_P) {
            paused = !paused;
            if (paused) gameTimer.stop(); else gameTimer.start();
            repaint(); return;
        }
        if (paused) return;

        switch (key) {
            case KeyEvent.VK_LEFT:
                if (board.isValidPosition(currentPiece,-1,0)) { currentPiece.moveLeft(); repaint(); }
                break;
            case KeyEvent.VK_RIGHT:
                if (board.isValidPosition(currentPiece, 1,0)) { currentPiece.moveRight(); repaint(); }
                break;
            case KeyEvent.VK_DOWN:
                if (board.isValidPosition(currentPiece, 0,1)) { currentPiece.moveDown(); repaint(); }
                break;
            case KeyEvent.VK_UP:
                currentPiece.rotate();
                if (!board.isValidPosition(currentPiece,0,0)) {
                    if      (board.isValidPosition(currentPiece, 1,0)) currentPiece.setX(currentPiece.getX()+1);
                    else if (board.isValidPosition(currentPiece,-1,0)) currentPiece.setX(currentPiece.getX()-1);
                    else { currentPiece.rotate(); currentPiece.rotate(); currentPiece.rotate(); }
                }
                repaint(); break;
            case KeyEvent.VK_SPACE:
                hardDrop(); break;
            case KeyEvent.VK_C:
            case KeyEvent.VK_SHIFT:
                holdCurrentPiece(); break;   // HOLD / SWAP
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (!enteringName) return;
        char c = e.getKeyChar();
        if ((Character.isLetterOrDigit(c) || c == ' ') && playerName.length() < 12) {
            playerName.append(Character.toUpperCase(c));
            repaint();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
}