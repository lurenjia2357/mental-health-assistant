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
public class SessionEmotionResponseDTO {
    private String primaryEmotion;
    private Integer emotionScore;
    private Boolean isNegative;
    private Integer riskLevel;
    private String suggestion;
    private List<String> improvementSuggestions;
}
