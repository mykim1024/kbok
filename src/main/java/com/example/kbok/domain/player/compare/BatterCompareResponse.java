package com.example.kbok.domain.player.compare;

public record BatterCompareResponse (
    ComparedPlayer first,
    ComparedPlayer second,
    AreaResult avg
) {}
