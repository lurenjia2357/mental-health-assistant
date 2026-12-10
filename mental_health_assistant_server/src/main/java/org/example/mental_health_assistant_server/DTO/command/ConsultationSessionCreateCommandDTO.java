package org.example.mental_health_assistant_server.DTO.command;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConsultationSessionCreateCommandDTO {
    @Size(max = 200, message = "会话标题最多200个字符")
    private String sessionTitle;

    @Size(max = 2000, message = "初始消息最多2000个字符")
    private String initialMessage;
}
