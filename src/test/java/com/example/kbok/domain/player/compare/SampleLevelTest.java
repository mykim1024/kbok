package com.example.kbok.domain.player.compare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SampleLevelTest {

    @Test
    void 규정을_채우면_충분하다() {
        assertThat(SampleLevel.of(446, 446, 100)).isEqualTo(SampleLevel.ENOUGH);
    }

    @Test
    void 규정에_모자라면_참고용이다() {
        assertThat(SampleLevel.of(445, 446, 100)).isEqualTo(SampleLevel.REFERENCE);
        assertThat(SampleLevel.of(100, 446, 100)).isEqualTo(SampleLevel.REFERENCE);
    }

    @Test
    void 최소_기준에_못_미치면_너무_적다() {
        assertThat(SampleLevel.of(99, 446, 100)).isEqualTo(SampleLevel.TOO_SMALL);
    }
}