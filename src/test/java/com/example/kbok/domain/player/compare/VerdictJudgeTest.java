package com.example.kbok.domain.player.compare;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

public class VerdictJudgeTest {

    @Test
    void 타율_5리_차이는_비슷하다() {
        assertThat(judge("0.303", "0.308", 0.025)).isEqualTo(Verdict.EVEN);
    }

    @Test
    void OPS_차이가_크면_앞선다() {
        assertThat(judge("0.920", "1.060", 0.100)).isEqualTo(Verdict.SECOND);
    }

    @Test
    void 표준편차의_절반부터_앞선다() {
        assertThat(judge("1.0", "0.5", 1.0)).isEqualTo(Verdict.FIRST);
    }

    @Test
    void 표준편차의_한배_반부터_확실히_앞선다() {
        assertThat(judge("2.0", "0.5", 1.0)).isEqualTo(Verdict.FIRST_CLEAR);
    }

    @Test
    void 두번째_선수가_크게_좋으면_확실히_앞선다() {
        assertThat(judge("0.5", "2.0", 1.0)).isEqualTo(Verdict.SECOND_CLEAR);
    }

    private Verdict judge(String first, String second, double deviation) {
        return VerdictJudge.judge(new BigDecimal(first), new BigDecimal(second), deviation);
    }
}
