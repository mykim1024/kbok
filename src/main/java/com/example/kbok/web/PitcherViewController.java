package com.example.kbok.web;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.example.kbok.domain.player.dto.PitcherSearchCondition;
import com.example.kbok.domain.player.service.PitcherQueryService;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
@RequiredArgsConstructor
public class PitcherViewController {
    private final PitcherQueryService pitcherQueryService;
    private final TeamRepository teamRepository;

    @GetMapping("/pitchers")
    public String list(PitcherSearchCondition cond, @PageableDefault (size = 20) Pageable pageable, Model model) {
        PitcherSearchCondition searchCond = cond.withSeason(WebDefaults.CURRENT_SEASON);
    
        model.addAttribute("cond", searchCond);
        model.addAttribute("page", pitcherQueryService.search(searchCond, pageable));
        model.addAttribute("teams", teamNames());
        model.addAttribute("league", pitcherQueryService.findLeaguePitchingTotals(searchCond.season()));
        
        return "pitchers";
    }

    private List<String> teamNames(){
        return teamRepository.findAll().stream()
            .map(Team::getName)
            .sorted()
            .toList();
    }
    
}
