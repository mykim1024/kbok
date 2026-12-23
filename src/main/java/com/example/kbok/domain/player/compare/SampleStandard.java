package com.example.kbok.domain.player.compare;

public final class SampleStandard {
    static final int MIN_TEAM_GAMES = 30;

    private SampleStandard() {}

    // 규정타석 = 경기수 * 3.1
    public static int qualifiedPa(int teamGames){
        return teamGames * 31 / 10;
    }

    // 최소 타석 = 경기수 * 0.7 (임의지정)
    public static int minimumPa(int teamGames){
        return teamGames * 7 / 10;
    }

    public static boolean isJudgeable(int teamGames){
        return teamGames >= MIN_TEAM_GAMES;
    }

    public static int qualifiedOuts(int teamGames){
        return teamGames * 3;
    }

    public static int minimumOuts(int teamGames){
        return teamGames * 6 /10;
    }
}
