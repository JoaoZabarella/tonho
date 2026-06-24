package com.simulador.controller;

import com.simulador.model.ChatModels.*;
import com.simulador.service.AnthropicService;
import com.simulador.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AnthropicService anthropicService;
    private final RateLimiterService rateLimiterService;

    public ChatController(AnthropicService anthropicService,
                          RateLimiterService rateLimiterService) {
        this.anthropicService = anthropicService;
        this.rateLimiterService = rateLimiterService;
    }

    @PostMapping
    public Mono<ResponseEntity<ChatResponse>> chat(
            @Valid @RequestBody ChatRequest request,
            HttpServletRequest httpRequest) {

        String ip = getClientIp(httpRequest);

        if (!rateLimiterService.isAllowed(ip)) {
            return Mono.just(ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(ChatResponse.error("Muitas requisições. Aguarde um momento.")));
        }

        return anthropicService.chat(request.messages())
                .map(text -> ResponseEntity.ok(ChatResponse.success(text)))
                .onErrorResume(ex -> Mono.just(ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ChatResponse.error("Erro interno: " + ex.getMessage()))));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
