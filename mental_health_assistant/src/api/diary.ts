import service from "@/utils/interceptors.ts";

export interface EmotionDiaryCommandData {
    diaryDate: string;
    moodScore: number;
    dominantEmotion?: string;
    emotionTriggers?: string;
    diaryContent?: string;
    sleepQuality?: number;
    stressLevel?: number;
}

export function submitEmotionDiary(data: EmotionDiaryCommandData) {
    return service.post<any, string>("/emotion-diary/submit", data, { timeout: 30000 });
}

export interface EmotionDiaryAdminData {
    id: number;
    userId: number;
    username: string;
    nickname?: string;
    diaryDate: string;
    moodScore: number;
    dominantEmotion?: string;
    sleepQuality?: number;
    stressLevel?: number;
    emotionTriggers?: string;
    diaryContent?: string;
    aiEmotionAnalysis?: string;
    createdAt: string;
    updatedAt: string;
}

export interface EmotionDiaryAdminPageParams {
    currentPage: number;
    size: number;
    userId?: string | number;
    minMoodScore?: number;
    maxMoodScore?: number;
}

export interface EmotionDiaryAdminPageResult {
    records: EmotionDiaryAdminData[];
    total: number;
    current: number;
    size: number;
    pages: number;
}

export function getEmotionDiaryAdminPage(params: EmotionDiaryAdminPageParams) {
    return service.get<any, EmotionDiaryAdminPageResult>(
        "/emotion-diary/admin/page",
        { params }
    );
}

export function deleteEmotionDiaryAdmin(id: number) {
    return service.delete<any, string>(`/emotion-diary/admin/${id}`);
}

export interface EmotionDiaryAIAnalysisData {
    primaryEmotion: string;
    emotionScore: number;
    riskLevel: string;
    isNegative: boolean;
    riskDescription: string;
    suggestion: string;
    improvementSuggestions: string[];
}