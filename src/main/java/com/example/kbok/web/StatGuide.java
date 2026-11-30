package com.example.kbok.web;

import com.example.kbok.domain.player.dto.StatKey;

public enum StatGuide {
    //타자
    AVG("타율", "AVG", true, "타석에서 안타를 친 비율이에요. .300(3할)이면 10번 쳐서 3번 안타예요. 높을수록 좋아요."),
    OBP("출루율", "OBP", true, "안타, 볼넷, 몸에 맞는 공으로 1루 이상 나간 비율이에요. 높을수록 좋아요."),
    SLG("장타율", "SLG", true,
        "한 번 칠 때 평균 몇 루를 나갔는지예요. 2루타나 홈런이 많으면 높아져요. 높을수록 좋아요."),
    OPS("OPS", "출루율 + 장타율", true,
        "잘 나가는지(출루율)와 멀리 치는지(장타율)를 더한 숫자예요. 타자를 한 번에 볼 때 가장 많이 써요. 높을수록 좋아요."),
    HR("홈런", "HR", true,
        "공을 담장 밖으로 넘긴 횟수예요. 많을수록 좋아요."),

    //투수
    ERA("평균자책점", "ERA", false,
        "한 경기(9이닝)를 던지면 몇 점을 내주는지예요. 낮을수록 좋아요."),
    WHIP("이닝당 출루 허용", "WHIP", false,
        "한 이닝에 안타와 볼넷으로 내보낸 주자 수예요. 낮을수록 좋아요."),
    WINS("승리", "W", true,
        "팀이 이긴 경기에서 승리 투수가 된 횟수예요. 팀 타선의 도움도 크게 받아요."),
    SO("탈삼진", "SO", true,
        "삼진으로 잡아낸 타자 수예요. 많을수록 좋아요."),
    SAVES("세이브", "SV", true,
        "이기고 있는 경기의 마지막을 지켜낸 횟수예요. 주로 마무리 투수의 기록이에요."),
    HOLDS("홀드", "HLD", true, "이기고 있는 상황을 지키고 다음 투수에게 넘긴 횟수예요. 주로 중간 계투의 기록이에요.");

    private final String title;
    private final String english;
    private final boolean higherIsBetter;
    private final String meaning;

    StatGuide(String title, String english, boolean higherIsBetter, String meaning){
        this.title = title;
        this.english = english;
        this.higherIsBetter = higherIsBetter;
        this.meaning = meaning;
    }

    public static StatGuide of(StatKey key){
        return valueOf(key.name());
    }

    public String title() {return title;}
    public String english() { return english; }
    public boolean higherIsBetter() { return higherIsBetter; }
    public String meaning() { return meaning; }
}
