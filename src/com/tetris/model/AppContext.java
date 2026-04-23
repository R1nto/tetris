package com.tetris.model;

public class AppContext {

    private static AppContext instance;

    private boolean soundEffects = true;
    private boolean bgMusic= true;
    private int sfxVolume = 70;
    private int musicVolume = 50;
    private String playerName = "Player";

    private PlayerStats stats = new PlayerStats(125_400,47,12);

    private AppContext(){}

    public static AppContext get(){
        if (instance == null) instance = new AppContext();
        return instance;
    }

    public boolean isSoundEffects() {
        return soundEffects;
    }

    public void  setSoundEffects(boolean v) {
        soundEffects = v;
    }

    public boolean isBgMusic() {
        return bgMusic;
    }

    public void setBgMusic(boolean v){
        bgMusic = v;
    }

    public int getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(int sfxVolume) {
        this.sfxVolume = sfxVolume;
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(int musicVolume) {
        this.musicVolume = musicVolume;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public PlayerStats getStats() {
        return stats;
    }
}
