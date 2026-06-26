package ru.vtvhw.spring.bgcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.vtvhw.spring.bgcatalog.domain.Publisher;
import ru.vtvhw.spring.bgcatalog.service.PublisherService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/publishers")
public class PublisherController {
    private final PublisherService publisherService;

    @GetMapping
    public String listPublishers(Model model, Authentication authentication) {
        var isAdmin = authentication != null &&
                authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);

        var publishers = isAdmin ? publisherService.findAll() : publisherService.findAllActive();
        model.addAttribute("publishers", publishers);
        return "publishers";
    }

    @PostMapping("/add")
    public String addPublisher(@RequestParam String name,
                               @RequestParam String website) {
        var publisher = Publisher.builder()
                .name(name)
                .website(website)
                .deleted(false)
                .build();
        publisherService.save(publisher);
        return "redirect:/publishers";
    }

    @PostMapping("/delete/{id}")
    public String deletePublisher(@PathVariable UUID id) {
        publisherService.delete(id);
        return "redirect:/publishers";
    }

    @PostMapping("/restore/{id}")
    public String restorePublisher(@PathVariable UUID id) {
        publisherService.restore(id);
        return "redirect:/publishers";
    }
}
