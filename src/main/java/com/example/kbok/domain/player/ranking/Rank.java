package com.example.kbok.domain.player.ranking;

public record Rank (int rank, int total) {
    public int topPercent(){
        return Math.min(100, (int)Math.ceil(rank * 100.0 / total));
    }
}
