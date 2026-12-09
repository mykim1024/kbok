package com.example.kbok.crawler.kbo.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.kbok.crawler.kbo.BatterStatCrawler;
import com.example.kbok.crawler.kbo.dto.BatterStatBasic1Dto;
import com.example.kbok.crawler.kbo.dto.BatterStatBasic2Dto;
import com.example.kbok.crawler.kbo.dto.BatterStatDto;
import com.example.kbok.crawler.kbo.dto.RunnerStatDto;
import com.example.kbok.crawler.kbo.mapper.BatterStatMapper;
import com.example.kbok.crawler.kbo.util.CollectVerifier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatterStatService {

    private final BatterStatCrawler crawler;
    private final BatterStatMapper mapper;

    public int syncBatter(String season, String teamCode) throws InterruptedException, IOException{
        List<BatterStatBasic1Dto> basic1List = crawler.crawlBasic1(teamCode, season);
        List<BatterStatBasic2Dto> basic2List = crawler.crawlBasic2(teamCode, season);
        // 두 페이지 모두 같은 팀 타자 전원이라 인원이 같아야 한다
        CollectVerifier.verifySame("타자", teamCode, Map.of(
            "기본기록1", basic1List.size(), "기본기록2", basic2List.size()));

        List<BatterStatDto> merged = mergedResult(basic1List, basic2List, Integer.parseInt(season));

        // 타석이 0이면 타격 기록이 없는 선수(투수, 대주자 전용 등)라 저장하지 않는다.
        // 포지션이 아니라 타석으로 거르는 이유: 투수도 타석에 서면 진짜 타격 기록이고,
        // 야수도 대주자로만 나오면 타격 기록이 없기 때문이다.
        List<BatterStatDto> batters = merged.stream()
            .filter(dto -> dto.getPa() != null && dto.getPa() > 0)
            .collect(Collectors.toList());
        int excluded = merged.size() - batters.size();
        if (excluded > 0) {
            log.info("[BatterStat] {} 타석 없는 선수 {}명 제외 (투수·대주자 전용 등)", teamCode, excluded);
        }
        
        int saved = mapper.upsertAll(batters);
        log.info("[BatterStat] {} 저장 완료 - {}명", teamCode, saved);
        
        return saved;
    }    

    public List<BatterStatDto> mergedResult(List<BatterStatBasic1Dto> basic1List, List<BatterStatBasic2Dto> basic2List, Integer season){
        Map<Long, BatterStatBasic1Dto> basic1Map = basic1List.stream()
            .collect(Collectors.toMap(BatterStatBasic1Dto::getPlayerId, Function.identity()));  
        
        return basic2List.stream()
            .map(basic2 -> {
                BatterStatBasic1Dto basic1 = basic1Map.get(basic2.getPlayerId());
                if (basic1 == null) {
                    log.warn("Basic1에 없는 kboPlayerId={} - Basic2 데이터 스킵", basic2.getPlayerId());
                    return null;
                }
                return BatterStatDto.merge(basic1, basic2, season);
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    /** 주루 기록 수집 → 저장된 타자 기록에 도루·도루 실패 반영. 타자 기록을 먼저 수집한 뒤 호출해야 한다. */
    public int syncRunning(String season, String teamCode) throws IOException, InterruptedException {
        List<RunnerStatDto> runners = crawler.crawlRunner(teamCode, season);
        Integer seasonValue = Integer.parseInt(season);

        int updated = mapper.updateRunningAll(runners, seasonValue);
        log.info("[Running] {} 반영 완료 - {}/{}명 (타자 기록 없는 선수 {}명 제외)",
            teamCode, updated, runners.size(), runners.size() - updated);
        return updated;
    }
}
