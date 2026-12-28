package com.example.kbok.domain.player.compare;

import java.util.List;

public record BatterCompareResponse (
    ComparedPlayer first,
    ComparedPlayer second,
    List<AreaResult> areas
) {}
