package org.example.mental_health_assistant_server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.response.DataAnalyticsResponseDTO;
import org.example.mental_health_assistant_server.entity.ConsultationSession;
import org.example.mental_health_assistant_server.entity.EmotionDiary;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.mapper.ConsultationSessionMapper;
import org.example.mental_health_assistant_server.mapper.EmotionDiaryMapper;
import org.example.mental_health_assistant_server.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DataAnalyticsService {
    @Resource
    private UserMapper userMapper;

    @Resource
    private EmotionDiaryMapper emotionDiaryMapper;

    @Resource
    private ConsultationSessionMapper consultationSessionMapper;

    public DataAnalyticsResponseDTO getAnalyticsOverview() {
        Long totalUsers = userMapper.selectCount(null);
        Long totalDiaries = emotionDiaryMapper.selectCount(null);
        Long totalSessions = consultationSessionMapper.selectCount(null);

        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<EmotionDiary> todayDiaryQuery = new LambdaQueryWrapper<>();
        todayDiaryQuery.eq(EmotionDiary::getDiaryDate, today.toString());
        Long todayNewDiaries = emotionDiaryMapper.selectCount(todayDiaryQuery);

        LambdaQueryWrapper<ConsultationSession> todaySessionQuery = new LambdaQueryWrapper<>();
        todaySessionQuery.ge(ConsultationSession::getStartedAt, LocalDateTime.of(today, LocalTime.MIN));
        Long todayNewSessions = consultationSessionMapper.selectCount(todaySessionQuery);

        LambdaQueryWrapper<EmotionDiary> recentDiaryQuery = new LambdaQueryWrapper<>();
        recentDiaryQuery.ge(EmotionDiary::getDiaryDate, today.minusDays(6).toString());
        Long activeUsers = emotionDiaryMapper
                .selectList(recentDiaryQuery)
                .stream()
                .map(EmotionDiary::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        double avg = emotionDiaryMapper.selectList(null)
                .stream()
                .map(EmotionDiary::getMoodScore)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        Double avgMoodScore = Double.parseDouble(String.format("%.1f", avg));

        List<DataAnalyticsResponseDTO.EmotionTrendAnalysisDTO> emotionTrendAnalysis = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);
            LambdaQueryWrapper<EmotionDiary> diaryQueryWrapper = new LambdaQueryWrapper<>();
            diaryQueryWrapper.eq(EmotionDiary::getDiaryDate, targetDate.toString());
            List<EmotionDiary> emotionDiaries = emotionDiaryMapper.selectList(diaryQueryWrapper);

            double averageMoodScore = emotionDiaries.stream()
                    .map(EmotionDiary::getMoodScore)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);

            emotionTrendAnalysis.add(
                    DataAnalyticsResponseDTO.EmotionTrendAnalysisDTO
                            .builder()
                            .date(targetDate.toString())
                            .avgMoodScore(Double.parseDouble(String.format("%.1f", averageMoodScore)))
                            .recordCount((long) emotionDiaries.size())
                            .build()
            );
        }

        DataAnalyticsResponseDTO.SystemOverviewDTO systemOverview =
                DataAnalyticsResponseDTO.SystemOverviewDTO
                        .builder()
                        .totalUsers(totalUsers)
                        .activeUsers(activeUsers)
                        .totalDiaries(totalDiaries)
                        .todayNewDiaries(todayNewDiaries)
                        .totalSessions(totalSessions)
                        .todayNewSessions(todayNewSessions)
                        .avgMoodScore(avgMoodScore)
                        .build();


        List<DataAnalyticsResponseDTO.ConsultationSessionStatisticsDTO> sessionStatisticsList
                = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate statisticsDate = today.minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(statisticsDate, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(statisticsDate, LocalTime.MAX);

            LambdaQueryWrapper<ConsultationSession> daySessionQuery = new LambdaQueryWrapper<>();
            daySessionQuery.between(ConsultationSession::getStartedAt, dayStart, dayEnd);
            List<ConsultationSession> consultationSessions =
                    consultationSessionMapper.selectList(daySessionQuery);

            sessionStatisticsList.add(
                    DataAnalyticsResponseDTO.ConsultationSessionStatisticsDTO
                            .builder()
                            .date(statisticsDate.toString())
                            .sessionCount((long) consultationSessions.size())
                            .userCount(consultationSessions
                                    .stream()
                                    .map(ConsultationSession::getUserId)
                                    .filter(Objects::nonNull)
                                    .distinct()
                                    .count())
                            .build()
            );
        }

        DataAnalyticsResponseDTO.ConsultationStatisticsDTO consultationStatistics
                = DataAnalyticsResponseDTO.ConsultationStatisticsDTO
                        .builder()
                        .totalSessions(totalSessions)
                        .sessionStatisticsList(sessionStatisticsList)
                        .build();

        List<DataAnalyticsResponseDTO.UserActivityDTO> userActivityTrend = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate statisticsDate = today.minusDays(i);

            LambdaQueryWrapper<EmotionDiary> dayDiaryQuery = new LambdaQueryWrapper<>();
            dayDiaryQuery.eq(EmotionDiary::getDiaryDate, statisticsDate.toString());
            List<EmotionDiary> emotionDiaries = emotionDiaryMapper.selectList(dayDiaryQuery);
            Set<Long> diaryUserIds = emotionDiaries
                    .stream()
                    .map(EmotionDiary::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            LocalDateTime dayStart = LocalDateTime.of(statisticsDate, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(statisticsDate, LocalTime.MAX);
            LambdaQueryWrapper<ConsultationSession> daySessionQuery = new LambdaQueryWrapper<>();
            daySessionQuery.between(ConsultationSession::getStartedAt, dayStart, dayEnd);
            List<ConsultationSession> consultationSessions
                    = consultationSessionMapper.selectList(daySessionQuery);
            Set<Long> consultationUserIds = consultationSessions
                    .stream()
                    .map(ConsultationSession::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            LambdaQueryWrapper<User> newUserQuery = new LambdaQueryWrapper<>();
            newUserQuery.between(User::getCreatedAt, dayStart, dayEnd);
            Long newUsers = userMapper.selectCount(newUserQuery);
            Set<Long> activeUserIds = new HashSet<>(diaryUserIds);
            activeUserIds.addAll(consultationUserIds);

            userActivityTrend.add(DataAnalyticsResponseDTO.UserActivityDTO
                    .builder()
                    .date(statisticsDate.toString())
                    .activeUsers((long) activeUserIds.size())
                    .newUsers(newUsers)
                    .diaryUsers((long) diaryUserIds.size())
                    .consultationUsers((long) consultationUserIds.size())
                    .build()
            );
        }

        return DataAnalyticsResponseDTO.builder()
                .systemOverview(systemOverview)
                .emotionTrendAnalysis(emotionTrendAnalysis)
                .consultationStatistics(consultationStatistics)
                .userActivityTrend(userActivityTrend)
                .build();
    }
}
