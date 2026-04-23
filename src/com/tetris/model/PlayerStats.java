package com.tetris.model;

public class PlayerStats {
    private int highScore;
    private int totalGames;
    private int highestLevel;

    public PlayerStats(int highScore, int totalGames, int highestLevel){
        this.highScore = highScore;
        this.totalGames = totalGames;
        this.highestLevel = highestLevel;
    }

    public PlayerStats(){
        this(0,0,1);
    }

    public int getHighScore() {
        return highScore;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public int getHighestLevel() {
        return highestLevel;
    }

    public void upgradeHighScore(int score){
        if (score > highScore) highScore = score;
    }

    public void incrementTotalGames(){
        totalGames++;
    }

    public void updateHighestLevel(int level){
        if (level > highestLevel) highestLevel = level;
    }

    @Override
    public String toString(){
        return String.format("PlayerStats{highscore=%,d, totalGmaes=%,d, highestLevel=%,d}", highScore,totalGames,highestLevel);
    }
}
