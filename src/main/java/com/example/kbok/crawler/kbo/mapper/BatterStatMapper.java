package com.example.kbok.crawler.kbo.mapper;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.kbok.crawler.kbo.dto.BatterStatDto;
import com.example.kbok.crawler.kbo.dto.RunnerStatDto;
import com.example.kbok.domain.player.entity.BatterStat;
import com.example.kbok.domain.player.entity.Player;
import com.example.kbok.domain.player.repository.BatterStatRepository;
import com.example.kbok.domain.team.entity.Team;
import com.example.kbok.domain.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class BatterStatMapper  {

    private final BatterStatRepository batterStatRepository;
    private final TeamRepository teamRepository;
    private final PlayerResolver playerResolver;

    private BatterStat upsert(BatterStatDto dto){
        Team team = teamRepository.findByName(dto.getTeam())
                        .orElseThrow(() -> new IllegalStateException(
                            "Team 없음: " + dto.getTeam() + " (10개 팀 시드 데이터 확인 필요"));
        String playerId = String.valueOf(dto.getPlayerId());
        // 명단에 없는 선수(시즌 중 방출·이적 등)도 기록이 버려지지 않게 기록 기준으로 만든다
        Player player = playerResolver.findOrCreate(dto.getPlayerId(), dto.getName());
        

        return batterStatRepository.findByPlayerKboPlayerIdAndSeason(playerId, dto.getSeason())
            .map(existing -> {
                    existing.updateBatterStat(player, dto.getGame(), dto.getPa(), dto.getAb(), dto.getRun(), dto.getHit(),
                        dto.getDouble2b(), dto.getTriple3b(), dto.getHr(), dto.getTb(), dto.getRbi(), dto.getSac(), dto.getSf(), dto.getBb(),
                        dto.getIbb(), dto.getHbp(), dto.getSo(), dto.getGdp(), dto.getSlg(), dto.getObp(), dto.getOps(), dto.getAvg());
                // 트랜잭션 안에서 조회한 엔티티라 값만 바꾸면 커밋할 때 UPDATE된다 (변경 감지)
                return existing;
            })
            .orElseGet(() -> batterStatRepository.save(
                BatterStat.builder()
                    .player(player)
                    .team(team)
                    .season(dto.getSeason())
                    .games(dto.getGame())
                    .pa(dto.getPa())
                    .ab(dto.getAb())
                    .runs(dto.getRun())
                    .hits(dto.getHit())
                    .doubles(dto.getDouble2b())
                    .triples(dto.getTriple3b())
                    .homeRuns(dto.getHr())
                    .totalBases(dto.getTb())
                    .rbi(dto.getRbi())
                    .sac(dto.getSac())
                    .sf(dto.getSf())
                    .bb(dto.getBb())
                    .ibb(dto.getIbb())
                    .hbp(dto.getHbp())
                    .so(dto.getSo())
                    .gdp(dto.getGdp())
                    .slg(dto.getSlg())
                    .obp(dto.getObp())
                    .ops(dto.getOps())
                    .avg(dto.getAvg())
                    .build()
            ));
    }
    
 
    /**
     * 주루 기록(도루·도루 실패)을 이미 저장된 타자 기록에 반영한다.
     * 타석 없이 대주자로만 나온 선수처럼 타자 기록이 없으면 false.
     */
    private boolean updateRunning(RunnerStatDto dto, Integer season){
        String playerId = String.valueOf(dto.getPlayerId());
        return batterStatRepository.findByPlayerKboPlayerIdAndSeason(playerId, season)
            .map(existing -> {
                existing.updateRunning(
                    dto.getSb() != null ? dto.getSb() : 0,
                    dto.getCs() != null ? dto.getCs() : 0);
                return true;
            })
            .orElse(false);
    }

    @Transactional
    public int upsertAll(List<BatterStatDto> list){
        for(BatterStatDto dto : list){
            try {
                upsert(dto);
            } catch (RuntimeException e) { 
                   throw new IllegalStateException(String.format("[BatterStat] 저장 실패 - kboPlayerId=%d, name=%s", dto.getPlayerId(), dto.getName()), e);
            }
        }
        return list.size();
    }

    @Transactional
    public int updateRunningAll(List<RunnerStatDto> list, int season){
        int updated = 0;

        for (RunnerStatDto dto : list) {
            try {
                if(updateRunning(dto, season)){
                    updated++;
                }else{
                    log.debug("[Running] 타자 기록 없음 - name={}", dto.getName());
                }
            } catch (RuntimeException e) {
                 throw new IllegalStateException(String.format("[Running] 저장 실패 - kboPlayerId=%d, name=%s", dto.getPlayerId(), dto.getName()), e);
            }
        }
        return updated;
    }
}