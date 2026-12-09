package com.example.kbok.crawler.kbo.service;

import java.io.IOException;

import org.springframework.stereotype.Service;

import com.example.kbok.crawler.kbo.KboPlayerProfileCrawler;
import com.example.kbok.crawler.kbo.mapper.PlayerProfileMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlayerProfileSyncService {

    private final KboPlayerProfileCrawler crawler;
    private final PlayerProfileMapper mapper;

    public int syncTeam(String teamCode) throws IOException, InterruptedException{
        int saved = mapper.upsertAll(crawler.crawlByTeam(teamCode));
        log.info("[PlayerProfile] {} 저장 완료 - {}명", teamCode, saved);

        return saved;
    }

}
