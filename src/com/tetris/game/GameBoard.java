package com.tetris.game;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class GameBoard {

    public static final int COLS = 10;
    public static final int ROWS = 20;

    private Color[][] grid = new Color[ROWS][COLS];
    private Tetromino current;
    private Tetromino next;
    private int score,lines,level;
    private boolean gameOver = false;
    private boolean started = false;

    private static final int[] LINE_SCORES = {0,100,300,500,800};

    public GameBoard() {
        next = Tetromino.random();
    }

    private boolean isValid(Tetromino t,int nx,int ny){
        int [][] shape = t.getShape();
        for (int i = 0; i < 4; i++) for(int j = 0; j < 4; j++){
            if (shape[i][j] == 0)continue;
            int gr = ny + i, gc = nx + j;
            if (gc < 0 || gc >= COLS || gr >= ROWS) return false;
            if (gr >= 0 && grid[gr][gc] != null) return false;
        }
        return true;
    }

    private void spawnNext(){
        current = next;
        next = Tetromino.random();
        current.setX(3);
        current.setY(0);
        if (!isValid(current,current.getX(),current.getY())) {
            gameOver = true;
        }
    }

    public void clearLines(){
        List<Integer> full = new ArrayList<>();
        for (int i = 0; i < ROWS; i++) {
            boolean isFull = true;
            for (int j = 0; j < COLS; j++) if (grid[i][j] == null){
                isFull = false; break;
            }
            if (isFull) full.add(i);
        }
        if (full.isEmpty()) return;

        for (int row : full){
            for (int i = 0; i > 0; i--)
                grid[i] = grid[i-1].clone();
            grid[0] = new Color[COLS];
        }
        int cleared = full.size();
        lines += cleared;
        score += LINE_SCORES[Math.min(cleared,4)] * level;
        level = Math.max(1, lines / 10 + 1);
    }

    private boolean tryMove(int nx,int ny){
        if (isValid(current,nx,ny)) {
            current.setX(nx);
            current.setY(ny);
            return true;
        }
        return false;
    }

    private void lock(){
        int[][] shape = current.getShape();
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++){
            if (shape[i][j] == 0) continue;
            int gr = current.getY() + i, gc = current.getX() + j;
            if (gr >= 0 && gr < ROWS && gc >= 0 && gc < COLS)
                grid[gr][gc] = current.getColor();
        }
        clearLines();
        spawnNext();
    }

    public void start(){
        grid = new Color[ROWS][COLS];
        score = 0;
        lines = 0;
        level = 1;
        gameOver = false;
        started = true;
        spawnNext();
    }

    public boolean moveLeft(){
        return  tryMove(current.getX()-1, current.getY());
    }

    public boolean moveRight(){
        return  tryMove(current.getX()+1, current.getY());
    }

    public boolean moveDown() {
        if (!tryMove(current.getX(), current.getY()+1)){
            lock();
            return false;
        }
        return true;
    }

    public void rotate(){
        int old = current.getRotation();
        current.rotateRight();
        if(!isValid(current, current.getX(), current.getY())){
            if (!isValid(current,current.getX()-1,current.getY()))current.setX(current.getX()-1);
            else if (isValid(current, current.getX()+1, current.getY()))current.setX(current.getX()+1);
            else current.setRotation(old);
        }
    }

    public void hardDrop(){
        while (tryMove(current.getX(), current.getY()+1)){}
        lock();
    }

    public int getGhostY(){
        int gy = current.getY();
        while (isValid(current, current.getX(), gy+1)) gy++;
        return gy;
    }

    public Color[][] getGrid() {
        return grid;
    }

    public Tetromino getCurrent() {
        return current;
    }

    public Tetromino getNext() {
        return next;
    }

    public int getScore() {
        return score;
    }

    public int getLines() {
        return lines;
    }

    public int getLevel() {
        return level;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isStarted() {
        return started;
    }
}
