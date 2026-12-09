package com.example.kbok.crawler.kbo.mapper;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.kbok.crawler.kbo.dto.PitcherStatDto;
import com.example.kbok.domain.player.entity.PitcherStat;
import com.example.kbok.domain.player.entity.Player;
import com.example.kbok.domain.player.repository.PitcherStatRepository;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class PitcherStatMapper {
    
    private final PlayerResolver playerResolver;
    private final TeamRepository teamRepository;
    private final PitcherStatRepository pitcherStatRepository;

    private PitcherStat upsert(PitcherStatDto dto){
        Team team = teamRepository.findByName(dto.getTeam())
            .orElseThrow(() -> new IllegalStateException("[PitcherStat] 팀 데이터 존재하지 않음."));
        
        String playerId = String.valueOf(dto.getPlayerId());
        // 명단에 없는 선수(시즌 중 방출·이적 등)도 기록이 버려지지 않게 기록 기준으로 만든다
        Player player = playerResolver.findOrCreate(dto.getPlayerId(), dto.getName());
    
        return pitcherStatRepository.findByPlayerKboPlayerIdAndSeason(playerId, dto.getSeason())
            .map(existing -> {
                existing.updatePitcherStat(player, dto.getGame(), dto.getGs(), dto.getW(), dto.getL(), dto.getSv(),
                    dto.getHld(), dto.getBsv(), dto.getSvo(), dto.getCg(), dto.getSho(), dto.getQs(), dto.getIp(),
                    dto.getTbf(), dto.getH(), dto.getHr(), dto.getDoubles(), dto.getTriples(),
                    dto.getBb(), dto.getIbb(), dto.getHbp(), dto.getSo(), dto.getR(), 
                    dto.getEr(), dto.getWp(), dto.getBk(), dto.getGdp(),
                    dto.getEra(), dto.getWhip());
                return existing;
            })
            .orElseGet(() -> pitcherStatRepository.save(
                PitcherStat.builder()
                    .player(player)
                    .team(team)
                    .season(dto.getSeason())
                    .games(dto.getGame())
                    .gamesStarted(dto.getGs())
                    .wins(dto.getW())
                    .losses(dto.getL())
                    .saves(dto.getSv())
                    .holds(dto.getHld())
                    .bsv(dto.getBsv())
                    .svo(dto.getSvo())
                    .cg(dto.getCg())
                    .sho(dto.getSho())
                    .qs(dto.getQs())
                    .inningsPitched((dto.getIp()))
                    .tbf(dto.getTbf())
                    .hits(dto.getH())
                    .homeRuns(dto.getHr())
                    .doubles(dto.getDoubles())
                    .triples(dto.getTriples())
                    .bb(dto.getBb())
                    .ibb(dto.getIbb())
                    .hbp(dto.getHbp())
                    .so(dto.getSo())
                    .runs(dto.getR())
                    .earnedRuns(dto.getEr())
                    .wildPitches(dto.getWp())
                    .balks(dto.getBk())
                    .gdp(dto.getGdp())
                    .era(dto.getEra())
                    .whip(dto.getWhip())
                    .build()
            ));
    }

    @Transactional
    public int upsertAll(List<PitcherStatDto> list){
        for(PitcherStatDto dto : list){
            try {
                upsert(dto);
            } catch (RuntimeException e) { 
                   throw new IllegalStateException(String.format("[PitcherStat] 저장 실패 - kboPlayerId=%d, name=%s", dto.getPlayerId(), dto.getName()), e);
            }
        }
        return list.size();
    }
}
