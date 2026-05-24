package com.example.demo.service;

import com.example.demo.dto.GeminiRequest;
import com.example.demo.dto.GeminiResponse;
import com.example.demo.entity.UserEntity;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiService {

    private final WebClient webClient;
    private final UserRepository userRepository; // Added to query your database
    
    private final String apiKey = "AIzaSyB2fM7bWAvQ-JsjBbebHs3O662-oj-erIE"; 
    private final String geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=" + apiKey;

    // Inject UserRepository via Constructor
    public AiService(WebClient webClient, UserRepository userRepository) {
        this.webClient = webClient;
        this.userRepository = userRepository;
    }

    public String getAiResponse(String prompt) {
        String finalPrompt = prompt;

        // 1. Intercept the prompt to check if the user is asking about database records
        if (prompt.toLowerCase().contains("all users") || prompt.toLowerCase().contains("list users")) {
            
            // 2. Fetch real-time data directly from your local H2 database
            List<UserEntity> users = userRepository.findAll();
            
            // 3. Format the database records into a readable string format for the AI
            String databaseContext = users.stream()
                    .map(u -> "ID: " + u.getId() + ", Name: " + u.getName() + ", Email: " + u.getEmail())
                    .collect(Collectors.joining("\n"));

            // 4. Augment the prompt by attaching the real database state as a secure anchor
            finalPrompt = "You are an assistant for a User Management system.\n" +
                          "The user is asking a question: '" + prompt + "'\n" +
                          "Here is the live, real-time data currently inside our database:\n" +
                          databaseContext + "\n\n" +
                          "Please answer the user's question accurately using only the data provided above.";
        }

        try {
            GeminiRequest requestPayload = new GeminiRequest(finalPrompt);

            GeminiResponse response = webClient.post()
                    .uri(geminiUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestPayload)
                    .retrieve()
                    .bodyToMono(GeminiResponse.class)
                    .block();

            if (response != null && !response.getCandidates().isEmpty()) {
                return response.getCandidates().get(0).getContent().getParts().get(0).getText();
            }
            return "No text content generated from AI engine.";
            
        } catch (Exception e) {
            throw new RuntimeException("External AI API integration failed: " + e.getMessage());
        }
    }
}