package org.example.mental_health_assistant_server.DTO.command;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EmotionDiaryCreateCommandDTO {
    @NotBlank(message = "日记日期不能为空")
    private String diaryDate;

    @NotNull(message = "请选择情绪评分")
    @Min(value = 1, message = "情绪评分最小为1")
    @Max(value = 10, message = "情绪评分最大为10")
    private Integer moodScore;

    private String dominantEmotion;

    @Size(max = 1000, message = "情绪触发因素最多输入1000个字符")
    private String emotionTriggers;

    @Size(max = 2000, message = "今日感想最多输入2000个字符")
    private String diaryContent;

    @Min(value = 1, message = "睡眠质量最小为1")
    @Max(value = 5, message = "睡眠质量最大为5")
    private Integer sleepQuality;

    @Min(value = 1, message = "压力水平最小为1")
    @Max(value = 5, message = "压力水平最大为5")
    private Integer stressLevel;
}
