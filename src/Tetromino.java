import java.awt.Color;

/**
 * Tetromino - Representasi setiap potongan (piece) dalam game Tetris
 * Menggunakan konsep OOP: Encapsulation & data modeling
 * 
 * Setiap Tetromino memiliki:
 * - Bentuk (shape) dalam bentuk array 2D
 * - Warna
 * - Posisi X dan Y di board
 */
public class Tetromino {

    // ============================================================
    //  DATA: Semua 7 bentuk Tetromino (I, O, T, S, Z, J, L)
    // ============================================================
    public static final int[][][] SHAPES = {
        // I - Panjang horizontal
        {
            {0,0,0,0},
            {1,1,1,1},
            {0,0,0,0},
            {0,0,0,0}
        },
        // O - Kotak 2x2
        {
            {1,1},
            {1,1}
        },
        // T - Bentuk T
        {
            {0,1,0},
            {1,1,1},
            {0,0,0}
        },
        // S - Bentuk S
        {
            {0,1,1},
            {1,1,0},
            {0,0,0}
        },
        // Z - Bentuk Z
        {
            {1,1,0},
            {0,1,1},
            {0,0,0}
        },
        // J - Bentuk J
        {
            {1,0,0},
            {1,1,1},
            {0,0,0}
        },
        // L - Bentuk L
        {
            {0,0,1},
            {1,1,1},
            {0,0,0}
        }
    };

    // Warna untuk setiap jenis Tetromino
    public static final Color[] COLORS = {
        new Color(0, 240, 240),   // I - Cyan
        new Color(240, 240, 0),   // O - Kuning
        new Color(160, 0, 240),   // T - Ungu
        new Color(0, 240, 0),     // S - Hijau
        new Color(240, 0, 0),     // Z - Merah
        new Color(0, 0, 240),     // J - Biru
        new Color(240, 160, 0)    // L - Orange
    };

    // ============================================================
    //  FIELDS (Encapsulation - akses lewat getter/setter)
    // ============================================================
    private int[][] shape;
    private Color color;
    private int x;       // posisi kolom di board
    private int y;       // posisi baris di board
    private int type;    // index tipe (0-6)

    // ============================================================
    //  CONSTRUCTOR
    // ============================================================
    public Tetromino(int type) {
        this.type  = type;
        this.shape = copyShape(SHAPES[type]);
        this.color = COLORS[type];
        this.x     = 3;  // spawn di tengah (kolom 3)
        this.y     = 0;  // spawn di baris atas
    }

    // ============================================================
    //  ROTASI: memutar shape 90 derajat searah jarum jam
    // ============================================================
    public void rotate() {
        int n = shape.length;
        int m = shape[0].length;
        int[][] rotated = new int[m][n];

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                rotated[c][n - 1 - r] = shape[r][c];
            }
        }
        shape = rotated;
    }

    // ============================================================
    //  HELPER: deep-copy shape array
    // ============================================================
    private int[][] copyShape(int[][] src) {
        int[][] copy = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            copy[i] = src[i].clone();
        }
        return copy;
    }

    // ============================================================
    //  GETTERS & SETTERS
    // ============================================================
    public int[][] getShape() { return shape; }
    public Color   getColor() { return color; }
    public int     getX()     { return x; }
    public int     getY()     { return y; }
    public int     getType()  { return type; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public void moveLeft()  { x--; }
    public void moveRight() { x++; }
    public void moveDown()  { y++; }

    // Kembalikan salinan shape saat ini (untuk collision preview)
    public int[][] getShapeCopy() { return copyShape(shape); }
}