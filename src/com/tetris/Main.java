package com.tetris;
// import static com.tetris.util.TetrisColors.Piece_Colors;
// import com.tetris.util.FontUtil;
//import com.tetris.model.PlayerStats;
//import com.tetris.model.AppContext;
//import com.tetris.model.LeaderboardEntry;
//import com.tetris.game.Tetromino.Type;
//import  com.tetris.game.Tetromino;

import com.tetris.game.GameBoard;
import com.tetris.game.Tetromino;

import java.awt.*;

public class Main {
    public static void main(String[] args){
        // untuk tes sementara
//        System.out.println("jumlah warna " + Piece_Colors.length);
//        for (int i = 0; i < Piece_Colors.length; i++) {
//            String hexColor = String.format("#%06X",(0xFFFFF & Piece_Colors[i].getRGB()));     // untuk tes file tetrisColors.java
//            System.out.println("warna ke - "+ (i + 1) + ": " + hexColor);
//        }

//        java.awt.Font f = FontUtil.get(14f, Font.BOLD);
//        System.out.println("Font: " + f.getName());
//        System.out.println("Size: " + f.getSize());                                            //untuk tes Fontutill.java
//        System.out.println("Bold: " + f.isBold());

//        PlayerStats s = new PlayerStats(123400,47,12);
//        System.out.println("highscore : " + s.getHighScore());
//        System.out.println("total game : " + s.getTotalGames());
//        System.out.println("highest level : " + s.getHighestLevel());
//        s.upgradeHighScore(20000000);
//        System.out.println("update : " + s.getHighScore());                                   // untuk tes PlayerStats.java
//        s.upgradeHighScore(3400);
//        System.out.println("no change : " + s.getHighScore());
//        s.incrementTotalGames();
//        System.out.println("games : " + s.getTotalGames());

//        AppContext a = AppContext.get();
//        AppContext b = AppContext.get();
//        System.out.println("singleton  : " + (a == b));
//        System.out.println("Name : " + a.getPlayerName());
//        a.setPlayerName("Skadi sayang");                                                     // untuk tes AppContext.java
//        System.out.println("name updated : " + b.getPlayerName());
//        System.out.println("SoundFX : " + a.isSoundEffects());
//        System.out.println("SFX Vol : " + a.getSfxVolume());
//        System.out.println("Score : " + a.getStats().getHighScore());

//        LeaderboardEntry[] leaderboardEntries = LeaderboardEntry.dummyData();
//
//        for (LeaderboardEntry player : leaderboardEntries) {
//            System.out.printf("%-5d | %-12s | %-8d | %-5d | %-5d | %-10s%n",
//                    player.getRank(),                                                       // untuk tes LeaderboardEntry
//                    player.getName(),
//                    player.getScore(),
//                    player.getLines(),
//                    player.getLevel(),
//                    player.getDate());
//        }


//        for (Type t : Type.values()) {
//            Tetromino piece = new Tetromino(t);
//            System.out.println(t + " warna = " + piece.getColor().getRed());
//            piece.rotateRight();piece.rotateRight();
//            piece.rotateRight();piece.rotateRight();
//            System.out.println("Rotasi = " + piece.getRotation());                    // untuk tes Tetromino.java
//        }
//        Tetromino orig = new Tetromino(Type.T);
//        Tetromino copy = orig.copy();
//        copy.setX(9);
//        System.out.println("Orig X = " + orig.getX() + "Copy X = " + copy.getX());

//        GameBoard b = new GameBoard();
//        System.out.println("Started = " + b.isStarted());
//        b.start();
//        System.out.println("Started = " + b.isStarted());
//        System.out.println("Level = " + b.getLevel());
//        System.out.println("Score = " + b.getScore());
//        System.out.println("Current !=null" + (b.getCurrent()!=null));
//        System.out.println("Next !=null " + (b.getNext()!=null));
//        int x0 = b.getCurrent().getX();
//        b.moveLeft();
//        System.out.println("Move Left : x " + x0 + "->" + b.getCurrent().getX());
//        b.rotate();
//        System.out.println("Rotasi OK : ROT = " + b.getCurrent().getRotation());
//        b.hardDrop();
//        System.out.println("After hardDrop-GameOver " + b.isGameOver());
//
//
//
//        GameBoard b2 = new GameBoard();                                                       // untuk tes GameBoard.java
//        b2.start();
//        Color[][] grid = b2.getGrid();
//        for (int i = 0; i < GameBoard.COLS; i++) {
//            grid[19][i] = Color.BLUE;
//        }
//        for (int i = 0; i<5; i++){
//            grid[18][i] = Color.CYAN;
//        }
//        System.out.println("kondisi gr sebelum clear");
//        printGrid(grid);
//
//        b2.clearLines();
//
//        System.out.println("kondisi setelah");
//        printGrid(b2.getGrid());
//
//        System.out.println("line clear = " + b2.getLines());
//        System.out.println("Score = " + b2.getScore());
//        System.out.println("level = " + b2.getLevel());
//
//   }
//
//    private static void printGrid(Color[][] grid) {
//        for (int i = 0; i < GameBoard.ROWS; i++) {
//            System.out.printf("%02d: ",i);
//            for (int j = 0; j < GameBoard.COLS; j++) {
//                if (grid[i][j] == null) {
//                    System.out.println(". ");
//                }else {
//                    System.out.println("# ");
//                }
//            }
//            System.out.println();
//        }
    }
}
