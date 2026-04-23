import java.awt.Color;

/**
 * Board - Papan permainan Tetris (logic layer)
 * Mengelola grid, collision detection, penempatan piece, dan penghapusan baris
 * 
 * Konsep OOP yang diterapkan:
 * - Encapsulation: semua data board tersembunyi, diakses lewat method
 * - Single Responsibility: Board hanya mengurus state grid
 */
public class Board {

    // ============================================================
    //  KONSTANTA UKURAN BOARD
    // ============================================================
    public static final int COLS = 10;
    public static final int ROWS = 20;

    // ============================================================
    //  FIELDS
    // ============================================================
    private Color[][] grid;  // menyimpan warna setiap sel yang terisi

    // ============================================================
    //  CONSTRUCTOR
    // ============================================================
    public Board() {
        grid = new Color[ROWS][COLS];
        clear();
    }

    // ============================================================
    //  HAPUS SELURUH BOARD
    // ============================================================
    public void clear() {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                grid[r][c] = null;
    }

    // ============================================================
    //  CEK APAKAH POSISI PIECE VALID (tidak tumbukan / di luar batas)
    // ============================================================
    public boolean isValidPosition(Tetromino piece, int offsetX, int offsetY) {
        int[][] shape = piece.getShape();
        int px = piece.getX() + offsetX;
        int py = piece.getY() + offsetY;

        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] == 0) continue;

                int newX = px + c;
                int newY = py + r;

                if (newX < 0 || newX >= COLS) return false;   // keluar batas kiri/kanan
                if (newY >= ROWS)             return false;   // keluar batas bawah
                if (newY >= 0 && grid[newY][newX] != null) return false; // sel sudah terisi
            }
        }
        return true;
    }

    // ============================================================
    //  TEMPATKAN PIECE KE DALAM GRID (lock/place)
    // ============================================================
    public void placePiece(Tetromino piece) {
        int[][] shape = piece.getShape();
        int px = piece.getX();
        int py = piece.getY();

        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] == 0) continue;
                int row = py + r;
                int col = px + c;
                if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                    grid[row][col] = piece.getColor();
                }
            }
        }
    }

    // ============================================================
    //  HAPUS BARIS PENUH — kembalikan jumlah baris yang dihapus
    // ============================================================
    public int clearFullLines() {
        int linesCleared = 0;

        for (int r = ROWS - 1; r >= 0; r--) {
            if (isLineFull(r)) {
                removeLine(r);
                linesCleared++;
                r++; // periksa baris yang sama lagi setelah shift
            }
        }
        return linesCleared;
    }

    // ============================================================
    //  CEK APAKAH BARIS PENUH
    // ============================================================
    private boolean isLineFull(int row) {
        for (int c = 0; c < COLS; c++) {
            if (grid[row][c] == null) return false;
        }
        return true;
    }

    // ============================================================
    //  HAPUS SATU BARIS & GESER SEMUA BARIS DI ATAS KE BAWAH
    // ============================================================
    private void removeLine(int row) {
        for (int r = row; r > 0; r--) {
            grid[r] = grid[r - 1].clone();
        }
        grid[0] = new Color[COLS]; // baris paling atas menjadi kosong
    }

    // ============================================================
    //  CEK APAKAH GAME OVER (ada blok di baris 0)
    // ============================================================
    public boolean isGameOver() {
        for (int c = 0; c < COLS; c++) {
            if (grid[0][c] != null) return true;
        }
        return false;
    }

    // ============================================================
    //  GETTER: warna sel di posisi tertentu
    // ============================================================
    public Color getCellColor(int row, int col) {
        return grid[row][col];
    }
}