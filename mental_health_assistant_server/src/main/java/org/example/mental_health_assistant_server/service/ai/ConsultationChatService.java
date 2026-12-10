package org.example.mental_health_assistant_server.service.ai;

import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.ConsultationSessionCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.SessionStartResponseDTO;
import org.example.mental_health_assistant_server.entity.ConsultationSession;
import org.example.mental_health_assistant_server.enums.SenderType;
import org.example.mental_health_assistant_server.service.ConsultationMessageService;
import org.example.mental_health_assistant_server.service.ConsultationSessionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultationChatService {
    @Resource
    private ConsultationSessionService consultationSessionService;

    @Resource
    private ConsultationMessageService consultationMessageService;

    @Resource
    private ChatClient chatClient;

    @Value("${spring.ai.openai.chat.model}")
    private String aiModel;

    public SessionStartResponseDTO startSession(
            Long userId,
            ConsultationSessionCreateCommandDTO consultationSessionCreateCommandDTO
    ) {
        ConsultationSession consultationSession = consultationSessionService.createSession(
                userId,
                consultationSessionCreateCommandDTO
        );

        return new SessionStartResponseDTO(consultationSession.getId(), "ACTIVE");
    }

    private List<Message> loadHistoryMessages(Long sessionId) {
        List<ConsultationMessageResponseDTO> historyMessagesList = consultationMessageService.getMessagesBySessionId(sessionId);
        List<Message> historyMessages = new ArrayList<>();

        for (ConsultationMessageResponseDTO historyMessageDTO : historyMessagesList) {
            if (SenderType.USER.getCode().equals(historyMessageDTO.getSenderType())) {
                historyMessages.add(new UserMessage(historyMessageDTO.getContent()));
            } else if (
                    SenderType.AI_ASSISTANT.getCode().equals(historyMessageDTO.getSenderType())
            ) {
                historyMessages.add(new AssistantMessage(historyMessageDTO.getContent()));
            }
        }

        return historyMessages;
    }

    private Prompt buildChatPrompt(Long sessionId, String userMessage) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(PromptManager.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT));
        messages.addAll(loadHistoryMessages(sessionId));
        messages.add(new UserMessage(userMessage));

        return new Prompt(messages);
    }

    public Flux<String> streamAssistantResponse(Long sessionId, String userMessage) {
        Prompt prompt = buildChatPrompt(sessionId, userMessage);
        StringBuilder fullResponse = new StringBuilder();

        consultationMessageService.saveUserMessage(sessionId, userMessage, null);
        return chatClient
                .prompt(prompt)
                .stream()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(()->{
                    String completeResponse = fullResponse.toString();

                    consultationMessageService.saveAIMessage(
                            sessionId, completeResponse, aiModel
                    );
                });
    }
}
