import service from "@/utils/interceptors.ts";

export interface CreateSessionCommandData {
    sessionTitle: string;
    initialMessage: string;
}

export interface CreateSessionResponseData {
    sessionId: number;
    status: string;
}

export function createSession(data: CreateSessionCommandData) {
    return service.post<any, CreateSessionResponseData>(
        "/psychological-chat/session/start",
        data
    )
}

export interface SessionItemResponseData {
    id: number;
    sessionId: number;
    sessionTitle: string;
    userNickname?: string;
    startedAt: string;
    lastMessageContent?: string;
    lastMessageTime?: string;
    messageCount?: number;
}

export interface SessionListResponseData {
    records: SessionItemResponseData[];
    total?: number;
}

export function getSessionList(
    pageNumber?: number,
    pageSize?: number
) {
    return service.get<any, SessionListResponseData>(
        "/psychological-chat/sessions",
        {
            params: {
                pageNumber,
                pageSize,
            }
        }
    );
}

export interface ConsultationMessageData {
    id: number;
    sessionId: number;
    senderType: number;
    content: string;
    createdAt: string;
}

export function getSessionDetail(sessionId: number) {
    return service.get<any, ConsultationMessageData[]>(
        `/psychological-chat/sessions/${sessionId}/messages`
    )
}

export function deleteSession(sessionId: number) {
    return service.delete<any, string>(
        `/psychological-chat/sessions/${sessionId}`
    )
}

export interface SessionEmotionData {
    primaryEmotion: string;
    emotionScore: number;
    isNegative: boolean | null;
    riskLevel: number;
    suggestion: string;
    improvementSuggestions: string[];
}

export function getSessionEmotion(sessionId: number) {
    return service.get<any, SessionEmotionData>(
        `/psychological-chat/sessions/${sessionId}/emotion`,
        { timeout: 30000 }
    );
}
