package org.example.mental_health_assistant_server.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionDiaryAdminResponseDTO {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String diaryDate;
    private Integer moodScore;
    private String dominantEmotion;
    private Integer sleepQuality;
    private Integer stressLevel;
    private String emotionTriggers;
    private String diaryContent;
    private String aiEmotionAnalysis;
    private String createdAt;
    private String updatedAt;
}
