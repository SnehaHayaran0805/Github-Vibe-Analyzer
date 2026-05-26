package com.analyzer.githubvibe;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

    private final VibeAnalyzerService service;

    public WebController(VibeAnalyzerService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/analyze")
    public String analyze(@RequestParam String username, Model model) {
        try {
            CommitLog result = service.analyzeUser(username);
            model.addAttribute("result", result);
        } catch (Exception e) {
            model.addAttribute("error", "Error processing request: " + e.getMessage());
        }
        return "index";
    }
}