package com.example.kbok.domain.player.compare;

public enum SampleLevel {
    ENOUGH, 
    REFERENCE,
    TOO_SMALL;

    public static SampleLevel of(int amount, int qualified, int minimum){
        if(amount >= qualified) return ENOUGH;
        if(amount >= minimum) return REFERENCE;
        return TOO_SMALL;
    }
}
