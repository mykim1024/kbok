package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;

public record AreaResult (
    String area,
    BigDecimal first,
    BigDecimal second,
    int firstTop,
    int secondTop,
    Verdict verdict
) {}