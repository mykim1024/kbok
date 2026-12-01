package com.example.kbok.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.example.kbok.domain.player.dto.StatInterpretation;
import com.example.kbok.domain.player.dto.StatKey;
import com.example.kbok.domain.player.popular.PlayerType;

class StatCardTest {

    @Test
    void 모든_기록_종류에_설명이_있다() {
        for (StatKey key : StatKey.values()) {
            assertThatCode(() -> StatGuide.of(key)).doesNotThrowAnyException();
        }
    }

    @Test
    void 타율이_리그_평균보다_높으면_파랑이고_100번_기준으로_풀어준다() {
        StatInterpretation s = new StatInterpretation(StatKey.AVG, "타율",
                new BigDecimal("0.308"), 14, 52, 27, new BigDecimal("0.268"));

        StatCard card = StatCard.of(s, PlayerType.BATTER, true);

        assertThat(card.value()).isEqualTo(".308");
        assertThat(card.tone()).isEqualTo("good");
        assertThat(card.compare()).contains("4개 더");
        assertThat(card.rank()).isEqualTo("규정타석 타자 52명 중 상위 27%");
        assertThat(card.rankNo()).isEqualTo(14);
        assertThat(card.bar()).isEqualTo(73);
    }

    @Test
    void 평균자책점은_낮을수록_파랑이다() {
        StatInterpretation s = new StatInterpretation(StatKey.ERA, "평균자책점",
                new BigDecimal("2.24"), 1, 25, 4, new BigDecimal("4.68"));

        StatCard card = StatCard.of(s, PlayerType.PITCHER, true);

        assertThat(card.tone()).isEqualTo("good");
        assertThat(card.compare()).contains("2.44점 적게");
    }

    @Test
    void 규정타석_미달이면_순위_대신_이유를_보여준다() {
        StatInterpretation s = new StatInterpretation(StatKey.AVG, "타율",
                new BigDecimal("0.290"), null, null, null, new BigDecimal("0.268"));

        StatCard card = StatCard.of(s, PlayerType.BATTER, true);

        assertThat(card.tone()).isEmpty();
        assertThat(card.rank()).isEqualTo("규정타석을 채우지 못해서 순위는 매기지 않아요.");
        assertThat(card.bar()).isNull();
    }

    @Test
    void 표본이_너무_적으면_리그_평균만_알려준다() {
        StatInterpretation s = new StatInterpretation(StatKey.ERA, "평균자책점",
                new BigDecimal("0.00"), null, null, null, new BigDecimal("4.68"));

        StatCard card = StatCard.of(s, PlayerType.PITCHER, false);

        assertThat(card.compare()).isEqualTo("리그 평균은 4.68 수준이에요.");
    }

    @Test
    void 누적_기록이_0이면_비교_문장도_순위도_없다() {
        StatInterpretation s = new StatInterpretation(StatKey.SAVES, "세이브",
                0, null, null, null, null);

        StatCard card = StatCard.of(s, PlayerType.PITCHER, true);

        assertThat(card.compare()).isNull();
        assertThat(card.rank()).isEqualTo("기록이 없어서 순위를 매기지 않아요.");
    }
}