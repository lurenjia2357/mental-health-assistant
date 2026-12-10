package org.example.mental_health_assistant_server.convert;

import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.entity.ConsultationMessage;
import org.example.mental_health_assistant_server.enums.MessageType;
import org.example.mental_health_assistant_server.enums.SenderType;

public class ConsultationMessageConvert {
    public static ConsultationMessageResponseDTO entityToConsultationMessageResponseDTO(ConsultationMessage consultationMessage) {
        if (consultationMessage == null) {
            return null;
        }

        ConsultationMessageResponseDTO consultationMessageResponseDTO
                = ConsultationMessageResponseDTO
                .builder()
                .id(consultationMessage.getId())
                .sessionId(consultationMessage.getSessionId())
                .senderType(consultationMessage.getSenderType())
                .senderTypeDescription(SenderType.getSenderTypeFromCode(consultationMessage.getSenderType()).getDescription())
                .messageType(consultationMessage.getMessageType())
                .messageTypeDescription(MessageType.getMessageTypeFromCode(consultationMessage.getMessageType()).getDescription())
                .content(consultationMessage.getContent())
                .emotionTag(consultationMessage.getEmotionTag())
                .aiModel(consultationMessage.getAiModel())
                .createdAt(consultationMessage.getCreatedAt())
                .build();

        consultationMessageResponseDTO.calculateContentLength();

        return consultationMessageResponseDTO;
    }
}
