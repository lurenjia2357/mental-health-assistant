package org.example.mental_health_assistant_server.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConsultationMessageSendCommandDTO {
    @NotNull(message = "会话ID不能为空！")
    private Long sessionId;

    @NotBlank(message = "消息内容不能为空！")
    @Size(max = 2000, message = "消息内容不能超过2000个字符！")
    private String userMessage;
}
