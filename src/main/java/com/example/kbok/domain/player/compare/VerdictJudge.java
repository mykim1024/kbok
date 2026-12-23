package com.example.kbok.domain.player.compare;

public final class VerdictJudge {
    
    static final int EVEN_LIMIT = 10;
    static final int CLEAR_LIMIT = 30;

    private VerdictJudge() {}

    public static Verdict judge(int firstTopPercent, int secondTopPercent){
        int diff = secondTopPercent - firstTopPercent;
        int gap = Math.abs(diff);

        if(gap < EVEN_LIMIT){
            return Verdict.EVEN;
        }

        boolean firstBetter = diff > 0;

        if(gap >= CLEAR_LIMIT){
            return firstBetter ? Verdict.FIRST_CLEAR : Verdict.SECOND_CLEAR;
        }

        return firstBetter ? Verdict.FIRST : Verdict.SECOND;

    }
}
