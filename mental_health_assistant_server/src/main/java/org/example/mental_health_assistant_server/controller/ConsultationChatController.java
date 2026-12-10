package org.example.mental_health_assistant_server.controller;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.mental_health_assistant_server.DTO.command.ConsultationMessageSendCommandDTO;
import org.example.mental_health_assistant_server.DTO.command.ConsultationSessionCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.SessionStartResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.ConsultationMessageService;
import org.example.mental_health_assistant_server.service.ConsultationSessionService;
import org.example.mental_health_assistant_server.service.ai.ConsultationChatService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/psychological-chat")
public class ConsultationChatController {
    @Resource
    private ConsultationChatService consultationChatService;

    @Resource
    private ConsultationMessageService consultationMessageService;

    @Resource
    private ConsultationSessionService consultationSessionService;

    @PostMapping("/session/start")
    public ReturnResult<SessionStartResponseDTO> startSession(
            @Valid @RequestBody
            ConsultationSessionCreateCommandDTO createCommandDTO,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        return ReturnResult.success(
                consultationChatService.startSession(
                        tokenVerificationResult.userId(),
                        createCommandDTO
                )
        );
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamAssistantResponse(
            @Valid @RequestBody ConsultationMessageSendCommandDTO
                    consultationMessageSendCommandDTO,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        consultationSessionService.checkSessionAccess(
                consultationMessageSendCommandDTO.getSessionId(),
                tokenVerificationResult.userId(),
                tokenVerificationResult.userType()
        );

        return consultationChatService.streamAssistantResponse(
                consultationMessageSendCommandDTO.getSessionId(),
                consultationMessageSendCommandDTO.getUserMessage()
        ).map(fragment-> ServerSentEvent.<String>builder()
                .event("message")
                .data(fragment)
                .build()
        ).concatWith(
                Flux.just(ServerSentEvent.<String>builder()
                .event("done")
                .data("")
                .build()
        ));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ReturnResult<List<ConsultationMessageResponseDTO>> getSessionMessages(
            @PathVariable Long sessionId,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        consultationSessionService.checkSessionAccess(
                sessionId, tokenVerificationResult.userId(),
                tokenVerificationResult.userType()
        );

        List<ConsultationMessageResponseDTO> messages
                = consultationMessageService.getMessagesBySessionId(sessionId);

        return ReturnResult.success(messages);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ReturnResult<String> deleteSession(
            @PathVariable Long sessionId,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        boolean deleted = consultationSessionService.deleteSession(
                sessionId, tokenVerificationResult.userId(), tokenVerificationResult.userType()
        );

        if (!deleted) {
            throw new BusinessException("会话删除失败！");
        }

        return ReturnResult.success("会话删除成功");
    }

    @GetMapping("/sessions")
    public ReturnResult<Map<String, Object>> getSessionList(
        Integer pageNumber,
        Integer pageSize,
        HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult
                = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        Map<String, Object> sessionList = consultationSessionService.getSessionList(
                tokenVerificationResult.userId(),
                tokenVerificationResult.userType(),
                pageNumber,
                pageSize
        );

        return ReturnResult.success(sessionList);
    }
}












