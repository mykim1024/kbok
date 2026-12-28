package com.example.kbok.domain.player.compare;

public record ComparedPlayer(
    String kboPlayerId,
    String name,
    String team,
    Integer pa,
    SampleLevel sample
) {}
