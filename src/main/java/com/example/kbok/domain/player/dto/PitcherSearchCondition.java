package com.example.kbok.domain.player.dto;


public record PitcherSearchCondition(
    Integer season,
    String team,
    String name,
    PitcherRole role,
    Boolean qualified,
    PitcherSort sort
) {
    public PitcherSearchCondition{
        if(sort == null){
            sort = role == PitcherRole.RELIEVER ? PitcherSort.SAVES : PitcherSort.ERA;
        }

        if(qualified == null){
            qualified = false;
        }
    }

    public PitcherSearchCondition withSeason(int defaultSeason){
        if(season != null){
            return this;
        }

        return new PitcherSearchCondition(defaultSeason, this.team, this.name, this.role, this.qualified, this.sort);
    }
}
