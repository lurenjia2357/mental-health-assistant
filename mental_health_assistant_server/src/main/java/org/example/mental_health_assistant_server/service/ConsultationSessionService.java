package org.example.mental_health_assistant_server.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.ConsultationSessionCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.ConsultationMessageResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.ConsultationSessionResponseDTO;
import org.example.mental_health_assistant_server.entity.ConsultationMessage;
import org.example.mental_health_assistant_server.entity.ConsultationSession;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.mapper.ConsultationMessageMapper;
import org.example.mental_health_assistant_server.mapper.ConsultationSessionMapper;
import org.example.mental_health_assistant_server.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConsultationSessionService {
    @Resource
    private UserMapper userMapper;

    @Resource
    private ConsultationSessionMapper consultationSessionMapper;

    @Resource
    private ConsultationMessageMapper consultationMessageMapper;

    @Resource
    private ConsultationMessageService consultationMessageService;

    public ConsultationSession createSession(
            Long userId,
            ConsultationSessionCreateCommandDTO consultationSessionCreateCommandDTO
    ) {
        User user = userMapper.selectById(userId);

        if (user == null) {
            throw new BusinessException("用户不存在，无法创建会话！");
        }

        ConsultationSession consultationSession
                = ConsultationSession
                .builder()
                .userId(userId)
                .sessionTitle(consultationSessionCreateCommandDTO.getSessionTitle())
                .startedAt(LocalDateTime.now())
                .build();

        if (StrUtil.isBlank(consultationSession.getSessionTitle())) {
            consultationSession.setSessionTitle(
                    "AI助手 - " + DateUtil.format(LocalDateTime.now(), "MM-dd HH:mm")
            );
        }

        consultationSessionMapper.insert(consultationSession);

        return consultationSession;
    }

    public Map<String, Object> getSessionList(
            Long userId,
            Integer userType,
            Integer pageNumber,
            Integer pageSize
    ) {
        int current = (pageNumber != null && pageNumber > 0) ? pageNumber : 1;
        int size = (pageSize != null && pageSize > 0) ? pageSize : 10;

        Page<ConsultationSession> page = new Page<>(current, size);

        LambdaQueryWrapper<ConsultationSession> queryWrapper = new LambdaQueryWrapper<>();
        boolean isAdmin = UserType.ADMIN.getCode().equals(userType);
        if (!isAdmin) {
            queryWrapper.eq(ConsultationSession::getUserId, userId);
        }
        queryWrapper.orderByDesc(ConsultationSession::getStartedAt);

        Page<ConsultationSession> consultationSessionCurrentPage = consultationSessionMapper.selectPage(page, queryWrapper);

        List<ConsultationSessionResponseDTO> responseDTOList = new ArrayList<>();

        for (ConsultationSession consultationSession : consultationSessionCurrentPage.getRecords()) {
            String startedAt = consultationSession.getStartedAt() != null
                    ? DateUtil.format(consultationSession.getStartedAt(), "yyyy-MM-dd HH:mm:ss")
                    : "";

            Integer messageCount = consultationMessageService.getMessageCountBySessionId(consultationSession.getId());
            ConsultationMessageResponseDTO lastMessageDTO = consultationMessageService.getLastMessageBySessionId(consultationSession.getId());
            String lastMessageContent = lastMessageDTO != null ? lastMessageDTO.getContent() : "暂无消息";
            String lastMessageTime = (lastMessageDTO != null && lastMessageDTO.getCreatedAt() != null)
                    ? DateUtil.format(lastMessageDTO.getCreatedAt(), "yyyy-MM-dd HH:mm:ss")
                    : startedAt;

            String userNickname = "匿名用户";
            if (consultationSession.getUserId() != null) {
                User currentSessionUser = userMapper.selectById(consultationSession.getUserId());

                if (currentSessionUser != null) {
                    userNickname = StrUtil.isNotBlank(currentSessionUser.getNickname())
                            ? currentSessionUser.getNickname()
                            : currentSessionUser.getUsername();
                }
            }

            ConsultationSessionResponseDTO consultationSessionResponseDTO
                    = ConsultationSessionResponseDTO
                    .builder()
                    .id(consultationSession.getId())
                    .sessionId(consultationSession.getId())
                    .sessionTitle(consultationSession.getSessionTitle())
                    .startedAt(startedAt)
                    .messageCount(messageCount)
                    .lastMessageContent(lastMessageContent)
                    .lastMessageTime(lastMessageTime)
                    .userNickname(userNickname)
                    .build();

            responseDTOList.add(consultationSessionResponseDTO);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", responseDTOList);
        result.put("total", consultationSessionCurrentPage.getTotal());

        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSession(Long sessionId, Long userId, Integer userType) {
        ConsultationSession consultationSession = consultationSessionMapper.selectById(sessionId);

        if (consultationSession == null) {
            throw new BusinessException("会话不存在！");
        }

        boolean isAdmin = UserType.ADMIN.getCode().equals(userType);
        boolean isOwner = consultationSession.getUserId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new BusinessException("无权删除他人的会话！");
        }

        LambdaQueryWrapper<ConsultationMessage> messageQueryWrapper = new LambdaQueryWrapper<>();
        messageQueryWrapper.eq(ConsultationMessage::getSessionId, sessionId);
        consultationMessageMapper.delete(messageQueryWrapper);

        int affectedRows = consultationSessionMapper.deleteById(sessionId);
        return affectedRows > 0;
    }

    public void checkSessionAccess(Long sessionId, Long userId, Integer userType) {
        ConsultationSession consultationSession =
                consultationSessionMapper.selectById(sessionId);

        if (consultationSession == null) {
            throw new BusinessException("会话不存在！");
        }

        boolean isAdmin = UserType.ADMIN.getCode().equals(userType);
        boolean isOwner = consultationSession.getUserId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new BusinessException("无权访问他人的会话！");
        }
    }
}
