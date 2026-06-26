package ru.vtvhw.spring.bgcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.vtvhw.spring.bgcatalog.domain.Genre;
import ru.vtvhw.spring.bgcatalog.service.BoardGameService;
import ru.vtvhw.spring.bgcatalog.service.PublisherService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.UUID;

import static java.util.Objects.nonNull;

@Controller
@RequiredArgsConstructor
@RequestMapping("/boardgames")
public class BoardGameController {
    private final BoardGameService boardGameService;
    private final PublisherService publisherService;

    @GetMapping
    public String listGames(Model model, Authentication authentication) {
        var isAdmin = nonNull(authentication) &&
                authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);

        var games = isAdmin ? boardGameService.findAll() : boardGameService.findAllActive();
        model.addAttribute("games", games);

        var publishers = publisherService.findAllActive();
        model.addAttribute("publishers", publishers);

        model.addAttribute("genres", Genre.values());
        return "games";
    }

    @PostMapping("/add")
    public String addGame(@RequestParam String name,
                          @RequestParam int minPlayers,
                          @RequestParam int maxPlayers,
                          @RequestParam int ageRecommendation,
                          @RequestParam Genre genre,
                          @RequestParam UUID publisherId) {
        boardGameService.create(name, minPlayers, maxPlayers, ageRecommendation, genre, publisherId);
        return "redirect:/boardgames";
    }

    @PostMapping("/delete/{id}")
    public String deleteGame(@PathVariable UUID id) {
        boardGameService.delete(id);
        return "redirect:/boardgames";
    }

    @PostMapping("/restore/{id}")
    public String restoreGame(@PathVariable UUID id) {
        boardGameService.restore(id);
        return "redirect:/boardgames";
    }
}
