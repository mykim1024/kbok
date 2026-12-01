package com.example.kbok.web;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.example.kbok.domain.player.dto.StatInterpretation;
import com.example.kbok.domain.player.dto.StatKey;
import com.example.kbok.domain.player.popular.PlayerType;

public record StatCard(
    String title,
    String english,
    String value,
    String tone,
    String meaning,
    String compare,
    String rank,
    Integer rankNo,
    Integer bar
) {
    public static StatCard of(StatInterpretation s, PlayerType type, boolean comparable){
        StatGuide guid = StatGuide.of(s.key());
        BigDecimal value = toDecimal(s.value());
        BigDecimal avg = s.leagueAverage();
        boolean ranked = s.rank() != null;

        return new StatCard(
            guid.title(),
            guid.english(),
            format(s.key(), value),
            ranked ? tone(value, avg, guid.higherIsBetter()) : "",
            guid.meaning(),
            compareText(s.key(), value, avg, comparable),
            rankText(s, type),
            s.rank(),
            ranked ? barWidth(s.rank(), s.total()) : null
        );
    }

    private static String format(StatKey key, BigDecimal v){
        if(v == null) return "-";
        
        return switch(key){
            case AVG, OBP, SLG, OPS -> dropLeadingZero(v.setScale(3, RoundingMode.HALF_UP).toPlainString());
            case ERA, WHIP -> v.setScale(2, RoundingMode.HALF_UP).toPlainString();
            default -> v.setScale(0, RoundingMode.HALF_UP).toPlainString();
        };
    }

    private static String dropLeadingZero(String s){
        return s.startsWith("0.") ? s.substring(1) : s;
    }

    private static String tone(BigDecimal v, BigDecimal avg, boolean higherIsBetter){
        if(v == null || avg == null) return "";
        int result = v.compareTo(avg) * (higherIsBetter ? 1 : -1);
        return result > 0 ? "good" : result < 0 ? "bad" : "";
    }

    private static String compareText(StatKey key, BigDecimal v, BigDecimal avg, boolean comparable){
        if(v == null || avg == null) return null;
        String avgText = format(key, avg);
        if(!comparable) return "리그 평균은 " + avgText + " 수준이에요.";

        int cmp = v.compareTo(avg);
        if(cmp == 0) return  "리그 평균(" + avgText + ")과 같아요.";
        String diff100 = v.subtract(avg).abs().movePointRight(2).setScale(0, RoundingMode.HALF_UP).toPlainString();

        return switch (key) {
            case AVG -> "리그 평균 " + avgText + "보다 " + (cmp > 0 ? "높아요" : "낮아요")
                    + ". 100번 치면 안타를 평균 타자보다 " + diff100 + "개 " + (cmp > 0 ? "더" : "덜") + " 쳤어요.";
            case OBP -> "리그 평균 " + avgText + "보다 " + (cmp > 0 ? "높아요" : "낮아요")
                    + ". 100번 타석에 서면 평균 타자보다 " + diff100 + "번 " + (cmp > 0 ? "더" : "덜") + " 나갔어요.";
            case ERA -> "리그 평균 " + avgText + "보다 "
                    + v.subtract(avg).abs().setScale(2, RoundingMode.HALF_UP).toPlainString()
                    + "점 " + (cmp < 0 ? "적게" : "더") + " 내줬어요.";
            case WHIP -> "한 이닝에 주자를 평균 " + format(key, v) + "명 내보냈어요. 리그 평균은 " + avgText + "명이에요.";
            default -> "리그 평균 " + avgText + "보다 " + (cmp > 0 ? "높아요." : "낮아요.");
        };
    }

    private static String rankText(StatInterpretation s, PlayerType type){
        boolean isRate = s.leagueAverage() != null;
        boolean isBatter = type == PlayerType.BATTER;

        if(s.rank() == null){
            if(isRate){
                return (isBatter ? "규정타석" : "규정이닝") + "을 채우지 못해서 순위는 매기지 않아요.";
            }
            return "기록이 없어서 순위를 매기지 않아요.";
        }

        String group = isRate ? (isBatter ? "규정타석 타자 " : "규정이닝 투수 ") : (isBatter ? "전체 타자 " : "전체 투수 ");

        return group + s.total() + "명 중 상위 " + s.topPercent() + "%";
    }

    private static BigDecimal toDecimal(Number n) {
        return n == null ? null : new BigDecimal(n.toString());
    }

    private static int barWidth(int rank, int total) {
        if (total <= 1) return 100;
        int beaten = total - rank;
        return Math.max(beaten * 100 / (total - 1), 2);
    }
}

