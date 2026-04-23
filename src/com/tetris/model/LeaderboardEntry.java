package com.tetris.model;

public class LeaderboardEntry {
    private final int rank;
    private final String name;
    private final int score;
    private final int lines;
    private final int level;
    private final String date;

    public LeaderboardEntry(int rank, String name, int score, int lines, int level, String date){
        this.rank = rank;
        this.name = name;
        this.score = score;
        this.lines = lines;
        this.level = level;
        this.date = date;
    }

    public int getRank() {
        return rank;
    }

    public String getName() {
        return name;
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

    public String getDate() {
        return date;
    }
    //darta dummmy
    public static LeaderboardEntry [] dummyData(){
        return new LeaderboardEntry[]{
                new LeaderboardEntry(1,"Skadi",245_800,156,18,"2026-03-15"),
                new LeaderboardEntry(2, "Amiya",198_400, 132, 16, "2026-03-14"),
                new LeaderboardEntry(3, "Shiro",175_200, 120, 15, "2026-03-13"),
                new LeaderboardEntry(4, "Hobit",156_900, 108, 14, "2026-03-12"),
                new LeaderboardEntry(5, "Rin",142_300,  98, 13, "2026-03-11"),
                new LeaderboardEntry(6, "Kala",128_700,  89, 12, "2026-03-10"),
                new LeaderboardEntry(7, "Prab...",115_600,  82, 11, "2026-03-09"),
                new LeaderboardEntry(8, "Orang solo",98_400,  75, 10, "2026-03-08"),
        };
    }
}
