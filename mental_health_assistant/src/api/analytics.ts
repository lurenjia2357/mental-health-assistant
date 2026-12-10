import service from "@/utils/interceptors";

export interface SystemOverview {
    totalUsers: number;
    activeUsers: number;
    totalDiaries: number;
    todayNewDiaries: number;
    totalSessions: number;
    todayNewSessions: number;
    avgMoodScore: number;
}

export interface EmotionTrendAnalysis {
    date: string;
    avgMoodScore: number;
    recordCount: number;
}

export interface ConsultationSessionStatistics {
    date: string;
    sessionCount: number;
    userCount: number;
}

export interface ConsultationStatistics {
    totalSessions: number;
    sessionStatisticsList: ConsultationSessionStatistics[];
}

export interface UserActivity {
    date: string;
    activeUsers: number;
    newUsers: number;
    diaryUsers: number;
    consultationUsers: number;
}

export interface DataAnalysis {
    systemOverview: SystemOverview;
    emotionTrendAnalysis: EmotionTrendAnalysis[];
    consultationStatistics: ConsultationStatistics;
    userActivityTrend: UserActivity[];
}

export function getDataAnalyticsOverview() {
    return service.get<any, DataAnalysis>("/data-analytics/overview");
}