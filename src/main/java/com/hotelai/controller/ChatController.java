package com.hotelai.controller;

import com.hotelai.service.LlmService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final LlmService llmService;

    public ChatController(LlmService llmService) {
        this.llmService = llmService;
    }

    //GET http://localhost:8080/chat?message=Hello

    // Use default from application.yml
    @GetMapping
    public ResponseEntity<String> ask(@RequestParam String message) {
        return ResponseEntity.ok(llmService.ask(message));
    }

    //GET http://localhost:8080/chat/provider?provider=ollama&message=Hello
    //GET http://localhost:8080/chat/provider?provider=openrouter&message=Hello
    //GET http://localhost:8080/chat/provider?provider=gemini&message=Hello

    // Force a particular provider for this call
    @GetMapping("/provider")
    public ResponseEntity<String> askWithProvider(
            @RequestParam String provider,
            @RequestParam String message) {
        return ResponseEntity.ok(llmService.askWithProvider(provider, message));
    }
}

