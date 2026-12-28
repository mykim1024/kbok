package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class StandardDeviation {
    
    private StandardDeviation() {}

    public static double of(List<BigDecimal> values){
        double[] numbers = values.stream().filter(Objects::nonNull)
            .mapToDouble(BigDecimal::doubleValue)
            .toArray();

        double average = Arrays.stream(numbers).average().orElse(0);
        
        double variance = Arrays.stream(numbers)
            .map(n -> (n - average) * (n - average))
            .average().orElse(0);
        
        return Math.sqrt(variance);
    }
}
