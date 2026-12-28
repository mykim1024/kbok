package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;

public final class VerdictJudge {

    static final double EVEN_TIMES = 0.5;
    static final double CLEAR_TIMES = 1.5;

    private VerdictJudge() {}

    public static Verdict judge(BigDecimal first, BigDecimal second, double deviation){
        if(deviation == 0){
            return Verdict.EVEN;
        }

        double diff = first.subtract(second).doubleValue();
        double times = Math.abs(diff) / deviation;

        if(times < EVEN_TIMES){
            return Verdict.EVEN;
        }

        boolean firstBetter = diff > 0;
        if(times >= CLEAR_TIMES){
            return firstBetter ? Verdict.FIRST_CLEAR : Verdict.SECOND_CLEAR;
        }

        return firstBetter ? Verdict.FIRST : Verdict.SECOND;

    }
}
