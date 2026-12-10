package org.example.mental_health_assistant_server.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationSessionResponseDTO {
    private Long id;
    private Long sessionId;
    private String sessionTitle;
    private String startedAt;
    private String lastMessageContent;
    private String lastMessageTime;
    private Integer messageCount;
    private String userNickname;
}
