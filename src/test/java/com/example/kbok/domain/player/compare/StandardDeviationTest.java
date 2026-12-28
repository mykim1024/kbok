package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

public class StandardDeviationTest {
    
    @Test
    void 비슷비슷하면_작다() {
        assertThat(StandardDeviation.of(decimals("0.300", "0.280", "0.260")))
            .isCloseTo(0.0163, within(0.0001));
    }

    @Test
    void 들쭉날쭉하면_크다() {
        assertThat(StandardDeviation.of(decimals("0.330", "0.280", "0.230")))
            .isCloseTo(0.0408, within(0.0001));
    }

    @Test
    void 모두_같으면_0이다() {
        assertThat(StandardDeviation.of(decimals("0.280", "0.280")))
            .isCloseTo(0, within(0.0001));
    }

    private List<BigDecimal> decimals(String... values){
        return List.of(values).stream().map(BigDecimal::new).toList();
    }
}
