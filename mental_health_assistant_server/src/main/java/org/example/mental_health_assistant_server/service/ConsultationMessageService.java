package org.example.mental_health_assistant_server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.convert.ConsultationMessageConvert;
import org.example.mental_health_assistant_server.entity.ConsultationMessage;
import org.example.mental_health_assistant_server.enums.MessageType;
import org.example.mental_health_assistant_server.enums.SenderType;
import org.example.mental_health_assistant_server.mapper.ConsultationMessageMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultationMessageService {
    @Resource
    private ConsultationMessageMapper consultationMessageMapper;

    public ConsultationMessage saveUserMessage(Long sessionId, String content, String emotionTag) {
        ConsultationMessage consultationMessage = ConsultationMessage
                .builder()
                .sessionId(sessionId)
                .senderType(SenderType.USER.getCode())
                .messageType(MessageType.TEXT.getCode())
                .content(content)
                .emotionTag(emotionTag)
                .createdAt(LocalDateTime.now())
                .build();

        consultationMessageMapper.insert(consultationMessage);
        return consultationMessage;
    }

    public ConsultationMessage saveAIMessage(Long sessionId, String content, String aiModel) {
        ConsultationMessage consultationMessage = ConsultationMessage
                .builder()
                .sessionId(sessionId)
                .senderType(SenderType.AI_ASSISTANT.getCode())
                .messageType(MessageType.TEXT.getCode())
                .content(content)
                .aiModel(aiModel)
                .createdAt(LocalDateTime.now())
                .build();

        consultationMessageMapper.insert(consultationMessage);
        return consultationMessage;
    }

    public Integer getMessageCountBySessionId(Long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId);
        Long count = consultationMessageMapper.selectCount(queryWrapper);

        return count.intValue();
    }

    public ConsultationMessageResponseDTO getLastMessageBySessionId(Long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId)
                .orderByDesc(ConsultationMessage::getCreatedAt)
                .last("limit 1");

        ConsultationMessage lastConsultationMessage = consultationMessageMapper.selectOne(queryWrapper);

        return lastConsultationMessage != null
                ? ConsultationMessageConvert.entityToConsultationMessageResponseDTO(lastConsultationMessage)
                : null;
    }

    public List<ConsultationMessageResponseDTO> getMessagesBySessionId(Long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId)
                .orderByAsc(ConsultationMessage::getCreatedAt);

        List<ConsultationMessage> consultationMessageList = consultationMessageMapper.selectList(queryWrapper);
        List<ConsultationMessageResponseDTO> consultationMessageResponseDTOList = new ArrayList<>();
        for (ConsultationMessage consultationMessage : consultationMessageList) {
            consultationMessageResponseDTOList.add(
                    ConsultationMessageConvert.entityToConsultationMessageResponseDTO(consultationMessage)
            );
        }

        return consultationMessageResponseDTOList;
    }
}