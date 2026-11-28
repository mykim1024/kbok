package com.example.kbok.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.example.kbok.domain.player.popular.PopularPlayer;
import com.example.kbok.domain.player.popular.PopularPlayerService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;


@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PopularPlayerService popularPlayerService;

    @GetMapping("/")
    public String home(Model model) {
        List<PopularPlayer> popular = List.of();
        boolean popularError = false;
        try {
            popular = popularPlayerService.findTodayTop();
        } catch (ResponseStatusException e) {
            popularError = true;
        }

        model.addAttribute("season", WebDefaults.CURRENT_SEASON);
        model.addAttribute("popular", popular);
        model.addAttribute("popularError", popularError);

        return "home";

    }
    
}
