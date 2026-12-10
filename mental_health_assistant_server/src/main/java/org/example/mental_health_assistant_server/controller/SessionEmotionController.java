package org.example.mental_health_assistant_server.controller;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.example.mental_health_assistant_server.DTO.response.SessionEmotionResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.ConsultationSessionService;
import org.example.mental_health_assistant_server.service.ai.SessionEmotionService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/psychological-chat/sessions")
public class SessionEmotionController {
    @Resource
    private SessionEmotionService sessionEmotionService;

    @Resource
    private ConsultationSessionService consultationSessionService;

    @GetMapping("/{sessionId}/emotion")
    public ReturnResult<SessionEmotionResponseDTO> getSessionEmotion(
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

        return ReturnResult.success(sessionEmotionService.analyzeSessionEmotion(sessionId));
    }
}
