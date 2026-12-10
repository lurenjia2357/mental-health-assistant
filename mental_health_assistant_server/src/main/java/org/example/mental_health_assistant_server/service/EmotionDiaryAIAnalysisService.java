package org.example.mental_health_assistant_server.service;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.EmotionDiaryCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.EmotionDiaryAIAnalysisResponseDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class EmotionDiaryAIAnalysisService {
    @Resource
    private ChatClient chatClient;

    public EmotionDiaryAIAnalysisResponseDTO analyzeDiary(EmotionDiaryCreateCommandDTO commandDTO) {
        StringBuilder context = new StringBuilder();
        context.append("用户自评情绪打分: ").append(commandDTO.getMoodScore()).append("分(满分10分)\n");

        if (StrUtil.isNotBlank(commandDTO.getDominantEmotion())) {
            context.append("用户自选主导情绪: ").append(commandDTO.getDominantEmotion()).append("\n");
        }
        if (commandDTO.getSleepQuality() != null) {
            context.append("睡眠质量: ").append(commandDTO.getSleepQuality()).append("(1很差 - 5优秀)\n");
        }
        if (commandDTO.getStressLevel() != null) {
            context.append("压力水平: ").append(commandDTO.getStressLevel()).append("(1很低 - 5很高)\n");
        }
        if (StrUtil.isNotBlank(commandDTO.getEmotionTriggers())) {
            context.append("情绪触发因素: ").append(commandDTO.getEmotionTriggers()).append("\n");
        }
        if (StrUtil.isNotBlank(commandDTO.getDiaryContent())) {
            context.append("今日感想: ").append(commandDTO.getDiaryContent()).append("\n");
        }

        try {
            EmotionDiaryAIAnalysisResponseDTO analysis = chatClient
                    .prompt()
                    .system("你是一位温暖、富有同理心的资深心理咨询专家。"
                            + "请阅读用户今日的情绪日志与身心指标，进行客观专业的心理评估。"
                            + "需要输出：primaryEmotion 核心情绪；emotionScore情绪强度(0-100)；"
                            + "riskLevel 风险等级(只能是 正常/关注/预警/危机 之一)；isNegative 是否负面；"
                            + "riskDescription 状态与风险成因描述；"
                            + "suggestion 一句温暖治愈、具备同理心的专业心理寄语；"
                            + "improvementSuggestions 三条具体舒压行动建议。")
                    .user("以下是用户记录的情绪日志：\n" + context)
                    .call()
                    .entity(EmotionDiaryAIAnalysisResponseDTO.class);

            return analysis;
        } catch (Exception e) {
            System.err.println("AI 日记分析失败，分析结果存 null: " + e.getMessage());
            return null;
        }
    }
}
