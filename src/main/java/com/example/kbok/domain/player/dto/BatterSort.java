package com.example.kbok.domain.player.dto;

public enum BatterSort {
    OPS(true), AVG(true), HR(false);

    private final boolean rateStat;

    BatterSort(boolean rateStat) {
        this.rateStat = rateStat;
    }

    public boolean isRateStat() {
        return rateStat;
    }
}