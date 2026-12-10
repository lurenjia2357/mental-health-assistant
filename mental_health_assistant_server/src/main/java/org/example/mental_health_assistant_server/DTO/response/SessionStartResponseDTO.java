package org.example.mental_health_assistant_server.DTO.response;

public record SessionStartResponseDTO(
        Long sessionId,
        String status
) {
}
