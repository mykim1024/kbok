package com.example.kbok.domain.player.compare;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
    
    public BatterCompareResponse compare(String firstId, String secondId, Integer season){
        BatterDetailRow first = findRow(firstId, season);
        BatterDetailRow second = findRow(secondId, season);

        ComparedPlayer firstPlayer = toPlayer(first);
        ComparedPlayer secondPlayer = toPlayer(second);
        boolean judgeable = canJudge(firstPlayer, secondPlayer);

        int qualifiedPa = SampleStandard.qualifiedPa(TEAM_GAMES);
        List<BatterStatValues> qualified = repository.findSeasonValues(season).stream()
            .filter(v -> v.pa() != null && v.pa() >= qualifiedPa)
            .toList();
        
        List<AreaResult> areas = List.of(
            compareArea("안타", first.avg(), second.avg(), qualified.stream().map(BatterStatValues::avg).toList(), judgeable),
            compareArea("출루", first.obp(), second.obp(), qualified.stream().map(BatterStatValues::obp).toList(), judgeable),
            compareArea("장타", first.slg(), second.slg(), qualified.stream().map(BatterStatValues::slg).toList(), judgeable),
            compareArea("종합", first.ops(), second.ops(), qualified.stream().map(BatterStatValues::ops).toList(), judgeable)
        );

        return new BatterCompareResponse(firstPlayer, secondPlayer, areas);
    }

    private ComparedPlayer toPlayer(BatterDetailRow row){
        SampleLevel sample = SampleLevel.of(row.pa(), SampleStandard.qualifiedPa(TEAM_GAMES), SampleStandard.minimumPa(TEAM_GAMES));

        return new ComparedPlayer(row.kboPlayerId(), row.name(), row.team(), row.pa(), sample);
    }

    private boolean canJudge(ComparedPlayer first, ComparedPlayer second){
        return SampleStandard.isJudgeable(TEAM_GAMES)
            && first.sample() != SampleLevel.TOO_SMALL
            && second.sample() != SampleLevel.TOO_SMALL;
    }

    private AreaResult compareArea(String area, BigDecimal first, BigDecimal second, List<BigDecimal> values, boolean judgeable){
        int firstTop = RankCalculator.rankOf(first, values).topPercent();
        int secondTop = RankCalculator.rankOf(second, values).topPercent();

        double deviation = StandardDeviation.of(values);
        Verdict verdict = judgeable ? VerdictJudge.judge(first, second, deviation) : Verdict.NOT_JUDGED;

        return new AreaResult(area, first, second, firstTop, secondTop, verdict);
    }

    private BatterDetailRow findRow(String playerId, Integer season){
        BatterDetailRow row = repository.findDetail(playerId, season);
        if(row == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 시즌 기록이 없습니다.");
        }
        return row;
    }
}
