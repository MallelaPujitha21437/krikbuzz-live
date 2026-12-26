package com.krikbuzz.live.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.krikbuzz.live.dto.ChatMessageRequest;
import com.krikbuzz.live.dto.ChatMessageResponse;
import com.krikbuzz.live.service.ChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessageResponse sendMessage(
            @PathVariable String matchId,
            @Valid @RequestBody ChatMessageRequest request,
            Authentication authentication) {

        return chatService.sendMessage(
                authentication.getName(),
                matchId,
                request
        );
    }

    @GetMapping
    public List<ChatMessageResponse> getMessages(
            @PathVariable String matchId) {

        return chatService.getMessages(matchId);
    }
}