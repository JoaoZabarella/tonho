package com.simulador.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ChatModels {

    public record Message(
        @NotBlank String role,
        @NotBlank String content
    ) {}

    public record ChatRequest(
        @NotEmpty @Size(max = 100) List<Message> messages
    ) {}

    public record ChatResponse(
        String content,
        String error
    ) {
        public static ChatResponse success(String content) {
            return new ChatResponse(content, null);
        }
        public static ChatResponse error(String error) {
            return new ChatResponse(null, error);
        }
    }

    // Payload enviado à API da Anthropic
    public record AnthropicRequest(
        String model,
        int max_tokens,
        String system,
        List<Message> messages
    ) {}

    public record AnthropicResponse(
        List<ContentBlock> content,
        String type,
        Error error
    ) {}

    public record ContentBlock(String type, String text) {}

    public record Error(String type, String message) {}
}
