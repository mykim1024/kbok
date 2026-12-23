package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kbok.domain.player.dto.BatterDetailRow;
import com.example.kbok.domain.player.dto.BatterStatValues;
import com.example.kbok.domain.player.ranking.RankCalculator;
import com.example.kbok.domain.player.repository.BatterStatQueryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly =  true)
public class BatterCompareService {
    private static final int TEAM_GAMES = 144;

    private final BatterStatQueryRepository repository;
    
    public AreaResult compareAvg(String firstId, String secondId, Integer season){
        BatterDetailRow first = repository.findDetail(firstId, season);
        BatterDetailRow second = repository.findDetail(secondId, season);

        int qualifiedPa = SampleStandard.qualifiedPa(TEAM_GAMES);

        List<BigDecimal> averages = repository.findSeasonValues(season).stream()
            .filter(v -> v.pa() != null && v.pa() >= qualifiedPa)
            .map(BatterStatValues::avg)
            .toList();

        int firstTop = RankCalculator.rankOf(first.avg(), averages).topPercent();
        int secondTop = RankCalculator.rankOf(second.avg(), averages).topPercent();

        Verdict verdict = VerdictJudge.judge(firstTop, secondTop);

        return new AreaResult("안타", first.avg(), second.avg(), firstTop, secondTop, verdict);
        

    }
}
