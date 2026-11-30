package com.example.kbok.web;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.example.kbok.domain.player.dto.BatterSearchCondition;
import com.example.kbok.domain.player.service.BatterQueryService;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
@RequiredArgsConstructor
public class BatterViewController {
    
    private final BatterQueryService batterQueryService;
    private final TeamRepository teamRepository;

    @GetMapping("/batters")
    public String list(BatterSearchCondition cond, @PageableDefault(size = 20) Pageable pageable, Model model) {
        BatterSearchCondition searchCond = cond.withSeason(WebDefaults.CURRENT_SEASON);

        model.addAttribute("cond", searchCond);
        model.addAttribute("page", batterQueryService.search(searchCond, pageable));
        model.addAttribute("teams", teamNames());
        model.addAttribute("league", batterQueryService.findLeagueTotals(searchCond.season()));

        return "batters";
    }

    private List<String> teamNames(){
        return teamRepository.findAll().stream()
            .map(Team::getName)
            .sorted()
            .toList();
    }
    
}
