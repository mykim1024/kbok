package com.example.kbok.web;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.example.kbok.domain.player.dto.BatterDetailResponse;
import com.example.kbok.domain.player.dto.BatterSearchCondition;
import com.example.kbok.domain.player.popular.PlayerType;
import com.example.kbok.domain.player.popular.PlayerViewCounter;
import com.example.kbok.domain.player.ranking.BattingStandard;
import com.example.kbok.domain.player.service.BatterQueryService;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@Controller
@RequiredArgsConstructor
public class BatterViewController {
    
    private final BatterQueryService batterQueryService;
    private final TeamRepository teamRepository;
    private final PlayerViewCounter playerViewCounter;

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

    @GetMapping("/batters/{kboPlayerId}")
    public String detail(@PathVariable String kboPlayerId,
                        @RequestParam(required = false) Integer season,
                        Model model) 
    {
        int targetSeason = season != null ? season : WebDefaults.CURRENT_SEASON;
        BatterDetailResponse detail = batterQueryService.findDetail(kboPlayerId, targetSeason);

        playerViewCounter.increase(PlayerType.BATTER, kboPlayerId);

        boolean comparable = detail.pa() != null && detail.pa() >= BattingStandard.COMPARABLE_PA;

        model.addAttribute("p", detail);
        model.addAttribute("cards", detail.stats().stream()
            .map(s -> StatCard.of(s, PlayerType.BATTER, comparable))
            .toList());
        model.addAttribute("notice", notice(detail.qualified(), comparable));
        return "batter-detail";
    }
    
    private String notice(boolean qualified, boolean comparable) {
        if (qualified) return null;
        if (comparable) {
            return "규정타석(446타석)을 채우지 못해서 타율·출루율·장타율·OPS 순위는 매기지 않아요. "
                + "대신 리그 평균과는 비교해볼 수 있어요. 타석이 적은 만큼 참고로만 봐주세요.";
        }
        return "규정타석(446타석)을 채우지 못해서 순위는 매기지 않아요. "
            + "타석이 적으면 한두 경기로 숫자가 크게 바뀌거든요.";
    }
}
