package com.example.kbok.domain.player.compare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

public class SampleStandardTest {
    
    @Test
    void 시즌이_끝나면_기존_기준과_같거나_비슷하다() {
        assertThat(SampleStandard.qualifiedPa(144)).isEqualTo(446);
        assertThat(SampleStandard.minimumPa(144)).isEqualTo(100);
        assertThat(SampleStandard.qualifiedOuts(144)).isEqualTo(432);
        assertThat(SampleStandard.minimumOuts(144)).isEqualTo(86); 
    }

    @Test
    void 소수_오차_없이_계산한다() {
        assertThat(SampleStandard.minimumPa(90)).isEqualTo(63);
    }

    @Test
    void 삼십_경기부터_판정한다() {
        assertThat(SampleStandard.isJudgeable(29)).isFalse();
        assertThat(SampleStandard.isJudgeable(30)).isTrue();
    }

}
