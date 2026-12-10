package org.example.mental_health_assistant_server.service.ai;

import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.SessionEmotionResponseDTO;
import org.example.mental_health_assistant_server.service.ConsultationMessageService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SessionEmotionService {
    @Resource
    private ConsultationMessageService consultationMessageService;

    @Resource
    private ChatClient chatClient;

    private SessionEmotionResponseDTO getDefaultEmotion() {
        return SessionEmotionResponseDTO.builder()
                .primaryEmotion("平静")
                .emotionScore(60)
                .isNegative(false)
                .riskLevel(0)
                .suggestion("情绪状态处于平和区间，心态稳定，继续保持积极健康的生活节奏。")
                .improvementSuggestions(
                        List.of("保持规律的作息与健康饮食",
                                "听一首轻柔的纯音乐",
                                "适度进行有氧伸展运动"
                        ))
                .build();
    }

    public SessionEmotionResponseDTO analyzeSessionEmotion(Long sessionId) {
        List<ConsultationMessageResponseDTO> messages =
                consultationMessageService.getMessagesBySessionId(sessionId);

        if (messages == null || messages.isEmpty()) {
            return getDefaultEmotion();
        }

        StringBuilder chatContext = new StringBuilder();
        for (ConsultationMessageResponseDTO message : messages) {
            chatContext.append(message.getSenderTypeDescription())
                    .append(": ")
                    .append(message.getContent())
                    .append("\n");
        }

        try {
            SessionEmotionResponseDTO emotionAnalysis
                    = chatClient
                    .prompt()
                    .system("你是一位资深心理评估专家。请仔细阅读用户与助手的对话记录，客观分析用户当前的情绪状态。"
                                    + "你需要评估：主要情绪名称(如平静/焦虑/喜悦/低落)、情绪综合得分(1-100)、是否为负向情绪(true/false)、"
                                    + "风险等级(0:正常, 1:关注, 2:预警, 3:危机)、一句温暖贴心的疏导寄语(suggestion)、"
                                    + "以及3条具体的治愈放松行动建议(improvementSuggestions)。")
                    .user("以下是用户的对话记录，请进行专业心理情绪评估：\n" + chatContext)
                    .call()
                    .entity(SessionEmotionResponseDTO.class);

            return emotionAnalysis != null ? emotionAnalysis : getDefaultEmotion();
        } catch (Exception e) {
            System.err.println("AI 情绪分析失败，降级为平静基准: " + e.getMessage());
            return getDefaultEmotion();
        }
    }
}
