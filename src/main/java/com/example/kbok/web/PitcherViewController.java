package com.example.kbok.web;

import com.example.kbok.domain.player.popular.PlayerType;
import com.example.kbok.domain.player.popular.PlayerViewCounter;
import com.example.kbok.domain.player.ranking.PitchingStandard;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.example.kbok.domain.player.dto.PitcherDetailResponse;
import com.example.kbok.domain.player.dto.PitcherSearchCondition;
import com.example.kbok.domain.player.service.PitcherQueryService;
import com.example.kbok.domain.player.util.InningsConverter;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@Controller
@RequiredArgsConstructor
public class PitcherViewController {
    private final PlayerViewCounter playerViewCounter;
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

    @GetMapping("/pitchers/{kboPlayerId}")
    public String detail(@PathVariable String kboPlayerId,
                        @RequestParam(required = false) Integer season,
                        Model model) 
    {
        int targetSeason = season != null ? season : WebDefaults.CURRENT_SEASON;
        PitcherDetailResponse detail = pitcherQueryService.findDetail(kboPlayerId, targetSeason);

        playerViewCounter.increase(PlayerType.PITCHER, kboPlayerId);

        boolean comparable = detail.inningsPitched() != null
                                        && InningsConverter.toOuts(detail.inningsPitched()) >= PitchingStandard.COMPARABLE_OUTS;

        model.addAttribute("p", detail);
        model.addAttribute("cards", detail.stats().stream()
            .map(s -> StatCard.of(s, PlayerType.PITCHER, comparable))
            .toList());
        model.addAttribute("notice", notice(detail.qualified(), comparable));
        return "pitcher-detail";
    }
    
    private String notice(boolean qualified, boolean comparable) {
        if (qualified) return null;
        if (comparable) {
            return "규정이닝(144이닝)을 채우지 못해서 평균자책점·WHIP 순위는 매기지 않아요. "
                + "대신 리그 평균과는 비교해볼 수 있어요. 이닝이 적은 만큼 참고로만 봐주세요.";
        }
        return "규정이닝(144이닝)을 채우지 못해서 평균자책점·WHIP 순위는 매기지 않아요. "
            + "대신 리그 평균과는 비교해볼 수 있어요. 이닝이 적은 만큼 참고로만 봐주세요.";
    }
}
