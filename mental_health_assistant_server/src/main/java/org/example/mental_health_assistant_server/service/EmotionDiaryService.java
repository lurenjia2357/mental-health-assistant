package org.example.mental_health_assistant_server.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.EmotionDiaryCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.EmotionDiaryAIAnalysisResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.EmotionDiaryAdminResponseDTO;
import org.example.mental_health_assistant_server.entity.EmotionDiary;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.mapper.EmotionDiaryMapper;
import org.example.mental_health_assistant_server.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EmotionDiaryService {
    @Resource
    EmotionDiaryMapper emotionDiaryMapper;

    @Resource
    private EmotionDiaryAIAnalysisService emotionDiaryAIAnalysisService;

    @Resource
    private UserMapper userMapper;

    public boolean saveEmotionDiary(Long userId, EmotionDiaryCreateCommandDTO emotionDiaryCreateCommandDTO) {

        EmotionDiaryAIAnalysisResponseDTO emotionDiaryAIAnalysisResponseDTO
                = emotionDiaryAIAnalysisService.analyzeDiary(emotionDiaryCreateCommandDTO);

        String analysisResult = emotionDiaryAIAnalysisResponseDTO != null
                ? JSONUtil.toJsonStr(emotionDiaryAIAnalysisResponseDTO)
                : JSONUtil.toJsonStr(Map.of("error", "AI 分析失败"));

        EmotionDiary emotionDiary = EmotionDiary
                .builder()
                .userId(userId)
                .diaryDate(emotionDiaryCreateCommandDTO.getDiaryDate())
                .moodScore(emotionDiaryCreateCommandDTO.getMoodScore())
                .dominantEmotion(emotionDiaryCreateCommandDTO.getDominantEmotion())
                .sleepQuality(emotionDiaryCreateCommandDTO.getSleepQuality())
                .stressLevel(emotionDiaryCreateCommandDTO.getStressLevel())
                .emotionTriggers(emotionDiaryCreateCommandDTO.getEmotionTriggers())
                .diaryContent(emotionDiaryCreateCommandDTO.getDiaryContent())
                .aiEmotionAnalysis(analysisResult)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return emotionDiaryMapper.insert(emotionDiary) > 0;
    }

    public Page<EmotionDiaryAdminResponseDTO> getAdminEmotionDiaryPage(
            Integer currentPage,
            Integer size,
            Long targetUserId,
            Integer minMoodScore,
            Integer maxMoodScore
    ) {
        int pageNumber = (currentPage != null && currentPage > 0) ? currentPage : 1;
        int pageSize = (size != null && size > 0) ? size : 10;

        LambdaQueryWrapper<EmotionDiary> queryWrapper = new LambdaQueryWrapper<>();

        if (targetUserId != null) {
            queryWrapper.eq(EmotionDiary::getUserId, targetUserId);
        }

        if (minMoodScore != null) {
            queryWrapper.ge(EmotionDiary::getMoodScore, minMoodScore);
        }

        if (maxMoodScore != null) {
            queryWrapper.le(EmotionDiary::getMoodScore, maxMoodScore);
        }

        queryWrapper.orderByDesc(EmotionDiary::getCreatedAt);
        Page<EmotionDiary> emotionDiaryPage =
                emotionDiaryMapper.selectPage(new Page<>(pageNumber, pageSize), queryWrapper);

        List<EmotionDiaryAdminResponseDTO> responseDTOList = new ArrayList<>();

        for (EmotionDiary emotionDiary : emotionDiaryPage.getRecords()) {
            User user = userMapper.selectById(emotionDiary.getUserId());

            String username = "未知用户";
            String nickname = "未知用户";

            if (user != null) {
                username = user.getUsername();
                nickname = user.getDisplayName();
            }

            String createdAt = emotionDiary.getCreatedAt() != null
                    ? DateUtil.format(emotionDiary.getCreatedAt(), "yyyy-MM-dd HH:mm:ss")
                    : "";

            String updatedAt = emotionDiary.getUpdatedAt() != null
                    ? DateUtil.format(emotionDiary.getUpdatedAt(), "yyyy-MM-dd HH:mm:ss")
                    : "";

            EmotionDiaryAdminResponseDTO responseDTO = EmotionDiaryAdminResponseDTO
                    .builder()
                    .id(emotionDiary.getId())
                    .userId(emotionDiary.getUserId())
                    .username(username)
                    .nickname(nickname)
                    .diaryDate(emotionDiary.getDiaryDate())
                    .moodScore(emotionDiary.getMoodScore())
                    .dominantEmotion(emotionDiary.getDominantEmotion())
                    .sleepQuality(emotionDiary.getSleepQuality())
                    .stressLevel(emotionDiary.getStressLevel())
                    .emotionTriggers(emotionDiary.getEmotionTriggers())
                    .diaryContent(emotionDiary.getDiaryContent())
                    .aiEmotionAnalysis(emotionDiary.getAiEmotionAnalysis())
                    .createdAt(createdAt)
                    .updatedAt(updatedAt)
                    .build();

            responseDTOList.add(responseDTO);
        }

        Page<EmotionDiaryAdminResponseDTO> resultPage
                = new Page<>(pageNumber, pageSize, emotionDiaryPage.getTotal());

        resultPage.setRecords(responseDTOList);
        return resultPage;
    }

    public boolean deleteDiary(Long id) {
        return emotionDiaryMapper.deleteById(id) > 0;
    }
}
