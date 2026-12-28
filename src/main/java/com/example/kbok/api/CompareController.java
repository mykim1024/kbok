package com.example.kbok.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.kbok.domain.player.compare.BatterCompareResponse;
import com.example.kbok.domain.player.compare.BatterCompareService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/compare")
public class CompareController {
    
    private final BatterCompareService batterCompareService;

    @GetMapping("/batters")
    public BatterCompareResponse compareBatters(@RequestParam String first, @RequestParam String second, @RequestParam Integer season) {
        return batterCompareService.compare(first, second, season);
    }
    
}
