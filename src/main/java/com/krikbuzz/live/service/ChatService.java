package com.krikbuzz.live.service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.ChatMessageRequest;
import com.krikbuzz.live.dto.ChatMessageResponse;
import com.krikbuzz.live.entity.AppUser;
import com.krikbuzz.live.entity.ChatMessage;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.repository.ChatMessageRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.repository.UserRepository;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final GroqModerationService groqModerationService;

    private final Map<Long, ArrayDeque<Instant>> userMessageTimes =
            new ConcurrentHashMap<>();

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            MatchRepository matchRepository,
            UserRepository userRepository,
            GroqModerationService groqModerationService) {

        this.chatMessageRepository = chatMessageRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.groqModerationService = groqModerationService;
    }

    @Transactional
    public ChatMessageResponse sendMessage(
            String email,
            String matchId,
            ChatMessageRequest request) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"));

        String message = request.getMessage().trim();

        checkRateLimit(user.getId());

        boolean allowed =
                groqModerationService.isMessageAllowed(message);

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Your message violates chat guidelines");
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setUser(user);
        chatMessage.setMatch(match);
        chatMessage.setMessage(message);

        ChatMessage saved = chatMessageRepository.save(chatMessage);

        return convertToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(String matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found");
        }

        return chatMessageRepository
                .findByMatchIdOrderByCreatedAtDesc(matchId)
                .stream()
                .limit(50)
                .map(this::convertToResponse)
                .toList();
    }

    private void checkRateLimit(Long userId) {

        Instant now = Instant.now();
        Instant tenSecondsAgo = now.minusSeconds(10);

        ArrayDeque<Instant> timestamps =
                userMessageTimes.computeIfAbsent(
                        userId, key -> new ArrayDeque<>());

        synchronized (timestamps) {

            while (!timestamps.isEmpty()
                    && !timestamps.peekFirst().isAfter(tenSecondsAgo)) {

                timestamps.removeFirst();
            }

            if (timestamps.size() >= 5) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "You can send only 5 messages in 10 seconds");
            }

            timestamps.addLast(now);
        }
    }

    private ChatMessageResponse convertToResponse(
            ChatMessage chatMessage) {

        return new ChatMessageResponse(
                chatMessage.getId(),
                chatMessage.getMatch().getId(),
                chatMessage.getUser().getId(),
                chatMessage.getUser().getName(),
                chatMessage.getMessage(),
                chatMessage.getCreatedAt()
        );
    }
}