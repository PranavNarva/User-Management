package com.example.demo.controller;

import com.example.demo.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    // Example URL target: http://localhost:8080/api/ai/ask?prompt=Hello
    @GetMapping("/ask")
    public ResponseEntity<String> askAi(@RequestParam String prompt) {
        String aiResponse = aiService.getAiResponse(prompt);
        return ResponseEntity.ok(aiResponse);
    }
}