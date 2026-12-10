package org.example.mental_health_assistant_server.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionDiaryAIAnalysisResponseDTO {
    private String primaryEmotion;
    private Integer emotionScore;
    private String riskLevel;
    private Boolean isNegative;
    private String riskDescription;
    private String suggestion;
    private List<String> improvementSuggestions;
}
