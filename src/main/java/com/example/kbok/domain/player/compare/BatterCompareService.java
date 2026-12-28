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

        return new BatterCompareResponse(
            firstPlayer,
            secondPlayer,
            compareAvg(firstId, secondId, season, judgeable)
        );
    }

    private ComparedPlayer toPlayer(BatterDetailRow row){
        SampleLevel sample = SampleLevel.of(row.pa(), SampleStandard.qualifiedPa(TEAM_GAMES), SampleStandard.minimumPa(TEAM_GAMES));

        return new ComparedPlayer(row.kboPlayerId(), row.name(), row.team(), row.pa(), sample);
    }

    public AreaResult compareAvg(String firstId, String secondId, Integer season, boolean judgeable){
        BatterDetailRow first = repository.findDetail(firstId, season);
        BatterDetailRow second = repository.findDetail(secondId, season);

        int qualifiedPa = SampleStandard.qualifiedPa(TEAM_GAMES);

        List<BigDecimal> averages = repository.findSeasonValues(season).stream()
            .filter(v -> v.pa() != null && v.pa() >= qualifiedPa)
            .map(BatterStatValues::avg)
            .toList();

        int firstTop = RankCalculator.rankOf(first.avg(), averages).topPercent();
        int secondTop = RankCalculator.rankOf(second.avg(), averages).topPercent();

        Verdict verdict = judgeable ? VerdictJudge.judge(firstTop, secondTop) : Verdict.NOT_JUDGED;

        return new AreaResult("안타", first.avg(), second.avg(), firstTop, secondTop, verdict);
    }

    private boolean canJudge(ComparedPlayer first, ComparedPlayer second){
        return SampleStandard.isJudgeable(TEAM_GAMES)
            && first.sample() != SampleLevel.TOO_SMALL
            && second.sample() != SampleLevel.TOO_SMALL;
    }

    private BatterDetailRow findRow(String playerId, Integer season){
        BatterDetailRow row = repository.findDetail(playerId, season);
        if(row == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 시즌 기록이 없습니다.");
        }
        return row;
    }
}
