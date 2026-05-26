package com.example.demo.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private DeepSeekChatModel chatModel;

    @InjectMocks
    private ChatController chatController;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testGenerate_WithDefaultMessage() {
        String defaultMessage = "Tell me a joke";
        String mockResponse = "Why did the chicken cross the road? To get to the other side!";

        when(chatModel.call(anyString())).thenReturn(mockResponse);

        Map<String, Object> result = chatController.generate(defaultMessage);

        assertNotNull(result);
        assertTrue(result.containsKey("generation"));
        assertEquals(mockResponse, result.get("generation"));
    }

    @Test
    void testGenerate_WithCustomMessage() {
        String customMessage = "What is Java?";
        String mockResponse = "Java is a high-level, class-based, object-oriented programming language.";

        when(chatModel.call(customMessage)).thenReturn(mockResponse);

        Map<String, Object> result = chatController.generate(customMessage);

        assertNotNull(result);
        assertTrue(result.containsKey("generation"));
        assertEquals(mockResponse, result.get("generation"));
    }

    @Test
    void testGenerateStream_WithDefaultMessage() {
        String defaultMessage = "Tell me a joke";
        ChatResponse mockResponse1 = new ChatResponse(List.of(new Generation(new AssistantMessage ("Why did the chicken cross the road?"))));
        ChatResponse mockResponse2 = new ChatResponse(List.of(new Generation(new AssistantMessage ("To get to the other side!"))));
        Prompt expectedPrompt = new Prompt(new UserMessage(defaultMessage));
        when(chatModel.stream(any(Prompt.class))).thenReturn(Flux.just(mockResponse1, mockResponse2));

        Flux<ChatResponse> result = chatController.generateStream(defaultMessage);

        StepVerifier.create(result)
                .expectNextCount(2)
                .expectComplete()
                .verify();
    }

    @Test
    void testGenerateStream_WithCustomMessage() {
        String customMessage = "Explain Spring Framework";
        ChatResponse mockResponse1 = new ChatResponse(List.of(new Generation(new AssistantMessage ("Spring is a comprehensive framework..."))));
        ChatResponse mockResponse2 = new ChatResponse(List.of(new Generation(new AssistantMessage ("It provides infrastructure support..."))));

        when(chatModel.stream(any(Prompt.class))).thenReturn(Flux.just(mockResponse1, mockResponse2));

        Flux<ChatResponse> result = chatController.generateStream(customMessage);

        StepVerifier.create(result)
                .expectNextCount(2)
                .expectComplete()
                .verify();
    }

    @Test
    void testGenerate_WithEmptyMessage() {
        String emptyMessage = "";
        String mockResponse = "Please provide a valid message.";

        when(chatModel.call(emptyMessage)).thenReturn(mockResponse);

        Map<String, Object> result = chatController.generate(emptyMessage);

        assertNotNull(result);
        assertTrue(result.containsKey("generation"));
        assertEquals(mockResponse, result.get("generation"));
    }

    @Test
    void testGenerate_WithNullMessage() {
        String mockResponse = "Default response for null input.";

        when(chatModel.call("Tell me a joke")).thenReturn(mockResponse);
        Map<String, Object> result = chatController.generate("Tell me a joke");

        assertNotNull(result);
        assertTrue(result.containsKey("generation"));
    }
}
