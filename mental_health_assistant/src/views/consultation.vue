<template>
    <el-container class="consultation-container">
        <el-aside class="consultation-aside">
            <div class="ai-assistant-info">
                <div class="circle-container">
                    <el-image :src="iconUrl" style="width: 25px; height: 25px;"></el-image>
                </div>

                <h3 class="assistant-name">AI助手</h3>

                <div class="online-status">
                    <div class="status-dot"></div>
                    在线服务中
                </div>
            </div>

            <div class="emotion-garden" v-loading="isLoadingEmotion">
                <div class="garden-header">
                    <div class="garden-title">情绪花园</div>
                </div>

                <div class="emotion-info">
                    <div class="emotion-name">{{ currentEmotion?.primaryEmotion || "暂无数据" }}</div>
                    <div class="emotion-score">{{ currentEmotion?.emotionScore ?? "--" }} /</div>
                </div>

                <div class="warm-tips">
                    <div class="emotion-status-text">
                        <span class="status-label">今天感觉</span>
                        <span class="status-emotion">{{ currentEmotion ? (currentEmotion.isNegative ? "消极" : "积极") : "待分析" }}</span>
                    </div>
                </div>

                <div class="emotion-risk">
                    <span class="risk-dots">
                        <span v-for="dot in 3" :key="dot" class="dot" :class="{ active: getRiskDotAmount(currentEmotion?.emotionScore) >= dot }"></span>
                    </span>

                    <span class="risk-text">{{ getRiskText(currentEmotion?.riskLevel) }}</span>
                </div>

                <div class="warm-suggestion" v-if="currentEmotion?.suggestion">
                    <div class="suggestion-icon">❤️</div>

                    <div class="suggestion-content">
                        <div class="suggestion-title">给你的小建议</div>
                        <div class="suggestion-text">{{ currentEmotion.suggestion }}</div>
                    </div>
                </div>

                <div
                    class="healing-actions"
                    v-if="currentEmotion?.improvementSuggestions"
                >
                    <div class="actions-title">治愈行动</div>

                    <div class="actions-list">
                        <div
                            v-for="action in currentEmotion?.improvementSuggestions"
                            :key="action"
                            class="action-item"
                        >
                            <div class="action-icon">⭐</div>
                            <div class="action-text">{{ action }}</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="session-history">
                <h4 class="section-title">会话列表</h4>

                <div
                    class="session-list"
                    v-infinite-scroll="loadMoreSessions"
                    :infinite-scroll-distance="20"
                >
                    <div v-if="sessionList.length === 0" class="session-empty">暂无会话</div>

                    <div
                        class="session-item"
                        v-for="session in sessionList"
                        :key="session.id"
                        @click="loadSessionHistory(session)"
                    >
                        <div class="session-title">
                            <span>{{ session.sessionTitle }}</span>

                            <div class="session-meta">
                                <span class="session-time">{{ session.startedAt }}</span>
                            </div>
                        </div>

                        <div class="session-preview">{{ session.lastMessageContent }}</div>

                        <div class="session-statistics">
                            <span>
                                <el-icon><ChatRound></ChatRound></el-icon>
                                {{ session.messageCount }}
                            </span>

                            <span>
                                <el-icon><Clock></Clock></el-icon>
                                {{ session.lastMessageTime }}
                            </span>
                        </div>

                        <div class="session-actions">
                            <el-button
                                text
                                type="danger"
                                size="small"
                                @click.stop="confirmDeleteSession(session.sessionId)"
                            >删除会话</el-button>
                        </div>
                    </div>
                </div>
            </div>
        </el-aside>

        <el-main class="consultation-main">
            <div class="chat-header">
                <div class="header-left">
                    <span class="chat-title">AI助手</span>
                </div>

                <el-button circle @click="startNewSession()">
                    <el-icon><Plus></Plus></el-icon>
                </el-button>
            </div>

            <div class="chat-messages" ref="chatMessagesRef">
                <div class="message-item">
                    <div class="message-avatar">
                        <el-image :src="iconUrl" style="width: 18px; height: 18px;"></el-image>
                    </div>

                    <div class="message-content">
                        <div class="message-bubble">
                            <MarkdownRender content="您好！我是您的AI助手，很高兴为您服务。请问您有什么想聊的吗？"></MarkdownRender>
                        </div>

                        <div class="message-time">刚刚</div>
                    </div>
                </div>

                <div
                    v-for="dialogueMessage in dialogueMessages"
                    :key="dialogueMessage.id"
                    :class="['message-item', dialogueMessage.senderType === 1 ? 'user-message' : '']"
                >
                    <div class="message-avatar">
                        <el-image
                            :src="dialogueMessage.senderType === 1 ? userAvatarUrl : iconUrl"
                            style="width: 18px; height: 18px;"
                        ></el-image>
                    </div>

                    <div class="message-content">
                        <div class="message-bubble">
                            {{ dialogueMessage.content }}
                        </div>

                        <div class="message-time">
                            {{ dialogueMessage.createdAt }}
                        </div>
                    </div>
                </div>
            </div>

            <div class="chat-input">
                <div class="input-container">
                    <el-input
                        v-model="userMessage"
                        placeholder="请输入您想分享的内容..."
                        type="textarea"
                        :rows="4"
                        maxlength="500"
                        show-word-limit
                        :disabled="isAITyping"
                    ></el-input>

                    <div class="input-footer">
                        <span>按 Enter 发送，Shift + Enter 换行</span>
                    </div>
                </div>

                <el-button
                    type="primary"
                    class="send-button"
                    @click="sendUserMessage"
                    :disabled="isAITyping"
                >发送</el-button>
            </div>
        </el-main>
    </el-container>
</template>

<script setup lang="ts">
import MarkdownRender from "@/components/MarkdownRender.vue";
import {ChatRound, Clock, Plus} from "@element-plus/icons-vue";
import {
    type ConsultationMessageData,
    createSession,
    getSessionList,
    getSessionDetail,
    type SessionItemResponseData, deleteSession, type SessionEmotionData, getSessionEmotion
} from "@/api/consultation.ts";
import {fetchEventSource} from "@microsoft/fetch-event-source";
import {computed, nextTick, onMounted, ref} from "vue";
import {useUserStore} from "@/stores/user.ts";
import {ElMessage, ElMessageBox} from "element-plus";

const iconUrl = new URL("@/assets/images/robot_reverse.png", import.meta.url).href;
const userAvatarUrl = new URL("@/assets/images/user.png", import.meta.url).href;
const userStore = useUserStore();

const sessionList = ref<SessionItemResponseData[]>([]);
const currentPage = ref(1);
const pageSize = 10;
const isLoadingSessions = ref(false);
const totalSessions = ref<number | null>(null);
const hasMoreSessions = computed(
    () => totalSessions.value === null || sessionList.value.length < totalSessions.value
);
const currentSessionId = ref<number | null>(null);

const userMessage = ref("");
const dialogueMessages = ref<ConsultationMessageData[]>([]);
const isAITyping = ref(false);
const chatMessagesRef = ref<HTMLElement | null>(null);
const sendUserMessage = async ()=>{
    const trimmedUserMessage = userMessage.value.trim();

    if (!trimmedUserMessage) {
        return;
    }

    if (currentSessionId.value === null) {
        const createdSession = await createSession({
            sessionTitle: trimmedUserMessage.slice(0, 200),
            initialMessage: trimmedUserMessage,
        });

        currentSessionId.value = createdSession.sessionId;
    }

    dialogueMessages.value.push({
        id: Date.now(),
        sessionId: currentSessionId.value as number,
        senderType: 1,
        content: trimmedUserMessage,
        createdAt: new Date().toLocaleString()
    })

    userMessage.value = "";
    await scrollToBottom();
    startOutputAIMessageStream();
    requestStreamingDialogue(currentSessionId.value as number, trimmedUserMessage);
    await refreshSessionList();
}

const scrollToBottom = async () => {
    await nextTick();

    if (!chatMessagesRef.value) {
        return;
    }

    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight;
}

const appendToLastAIMessage = (text: string) => {
    const lastAIMessage = dialogueMessages.value[dialogueMessages.value.length - 1];

    if (!lastAIMessage) {
        return;
    }

    lastAIMessage.content += text;
    scrollToBottom();
}

const startOutputAIMessageStream = ()=>{
    dialogueMessages.value.push({
        id: Date.now(),
        sessionId: currentSessionId.value as number,
        senderType: 2,
        content: "",
        createdAt: new Date().toLocaleString()
    })

    isAITyping.value = true;

}

const requestStreamingDialogue = (sessionId: number, content: string)=>{
    fetchEventSource("/api/psychological-chat/stream", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${userStore.token}`
        },
        body: JSON.stringify({
            sessionId: sessionId,
            userMessage: content
        }),
        openWhenHidden: true,
        onmessage(event) {
            if (event.event === "done") {
                isAITyping.value = false;
                refreshSessionList();

                if (currentSessionId.value !== null) {
                    loadSessionEmotion(currentSessionId.value);
                }

                return;
            }

            if (!event.data) {
                return;
            }

            appendToLastAIMessage(event.data);
        },
        onclose() {
            isAITyping.value = false;
        },
        onerror(error) {
            isAITyping.value = false;
            ElMessage.error("AI 回复失败，请稍后重试。");
            throw error;
        }
    });
}

const startNewSession = ()=>{
    currentSessionId.value = null;
    dialogueMessages.value = [];
    currentEmotion.value = null;
}

const loadSessionHistory = async (session: SessionItemResponseData) => {
    if (isAITyping.value) {
        return;
    }

    currentSessionId.value = session.sessionId;
    dialogueMessages.value = await getSessionDetail(session.sessionId);
    await scrollToBottom();
    await loadSessionEmotion(session.sessionId);
}

const confirmDeleteSession = async (sessionId: number)=>{
    try {
        await ElMessageBox.confirm(
            "删除后聊天记录将无法恢复，确定删除这个会话吗？",
            "删除会话",
            {
                type: "warning",
                confirmButtonText: "删除",
                cancelButtonText: "取消"
            }
        );
    } catch {
        return;
    }

    try {
        await deleteSession(sessionId);
        ElMessage.success("会话已删除");

        if (currentSessionId.value === sessionId) {
            startNewSession();
        }

        await refreshSessionList();
    } catch (error) {
        console.error("删除会话失败：", error);
    }
}

const loadMoreSessions = async ()=>{
    if (isLoadingSessions.value || !hasMoreSessions.value) {
        return;
    }

    isLoadingSessions.value = true;

    try {
        const loadSessionsResponse = await getSessionList(currentPage.value, pageSize);
        sessionList.value.push(...loadSessionsResponse.records);
        currentPage.value++;
        totalSessions.value = loadSessionsResponse.total ?? null;
    } finally {
        isLoadingSessions.value = false;
    }
}

const refreshSessionList = async () => {
    if (isLoadingSessions.value) {
        return;
    }

    currentPage.value = 1;
    sessionList.value = [];

    await loadMoreSessions();
}

const currentEmotion = ref<SessionEmotionData | null>(null);
const isLoadingEmotion = ref(false);
const loadSessionEmotion = async (sessionId: number) => {
    isLoadingEmotion.value = true;

    try {
        currentEmotion.value = await getSessionEmotion(sessionId);
    } catch (error) {
        console.error("加载情绪分析失败", error);
    } finally {
        isLoadingEmotion.value = false;
    }
};

const getRiskDotAmount = (score: number | undefined) => {
    if (score === undefined) {
        return 0;
    }

    if (score >= 61) {
        return 1;
    }

    if (score >= 31) {
        return 2;
    }

    return 3;
};

const getRiskText = (level: number | undefined) => {
    switch (level) {
        case 1:
            return "需关注";
        case 2:
            return "预警";
        case 3:
            return "危机";
        default:
            return "低风险";
    }
};

onMounted(() => {
    loadMoreSessions();
});
</script>

<style scoped lang="scss">
.consultation-container {
    width: 100%;
    height: 100%;
    overflow: hidden;
}

.consultation-aside {
    flex: 0 0 320px;
    display: flex;
    flex-direction: column;
}

.ai-assistant-info {
    padding: 32px 24px 20px;
    flex-shrink: 0;
    text-align: center;
}

.circle-container {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    margin: 0 auto 12px;
    background: linear-gradient(145deg, #d9f3ee, #b8e4dd);
    border: 6px solid rgba(255, 255, 255, 0.8);
    border-radius: 50%;
    box-shadow: 0 8px 20px rgba(83, 151, 145, 0.16);
}

.assistant-name {
    margin: 0;
    color: #294b54;
    font-size: 20px;
    font-weight: 700;
    letter-spacing: 1px;
}

.online-status {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    margin-top: 8px;
    color: #6d858b;
    font-size: 12px;
}

.status-dot {
    width: 7px;
    height: 7px;
    background: #58bd91;
    border-radius: 50%;
    box-shadow: 0 0 0 4px rgba(88, 189, 145, 0.14);
}

.emotion-garden {
    flex: 1;
    min-height: 0;
    margin-top: 24px;
    padding: 20px;
    text-align: left;
    background: rgba(250, 250, 250, 0.85);
    border: 1px solid rgba(232, 232, 232, 0.9);
    border-radius: 20px;
    box-shadow: 0 10px 28px rgba(78, 123, 133, 0.08);
    overflow-y: auto;
}

.garden-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
}

.garden-title {
    color: #35616a;
    font-size: 14px;
    font-weight: 700;
}

.emotion-info {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    padding-bottom: 16px;
    border-bottom: 1px solid #edf3f3;
}

.emotion-name {
    color: #315b63;
    font-size: 24px;
    font-weight: 700;
}

.emotion-score {
    color: #70b9ad;
    font-size: 24px;
    font-weight: 700;
}

.emotion-score::after {
    margin-left: 2px;
    color: #9bb2b4;
    font-size: 12px;
    font-weight: 400;
    content: "100";
}

.warm-tips {
    padding: 14px 0 10px;
}

.emotion-status-text {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.status-label {
    color: #91a5a8;
    font-size: 12px;
}

.status-emotion {
    padding: 4px 9px;
    color: #57988d;
    font-size: 12px;
    background: #e6f5f0;
    border-radius: 12px;
}

.emotion-risk {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.risk-dots {
    display: inline-flex;
    gap: 5px;
}

.dot {
    width: 8px;
    height: 8px;
    background: #dcdcdc;
    border-radius: 50%;
}

.dot.active {
    background: #78c7b8;
    box-shadow: 0 0 0 2px rgba(120, 199, 184, 0.12);
}

.risk-text {
    color: #91a5a8;
    font-size: 12px;
}

.session-history {
    flex:0 0 300px;
    padding: 4px 18px 20px;
    overflow: hidden;
    text-align: left;
    background-color: #fafafa;
    border: 1px solid rgba(232, 232, 232, 0.9);
    border-radius: 20px;
}

.section-title {
    margin: 0 6px 12px;
    color: #526c72;
    font-size: 14px;
    font-weight: 700;
}

.session-list {
    height: 90%;
    padding: 0 4px;
    overflow-y: auto;
}

.session-empty {
    padding: 32px 8px;
    color: #a8babe;
    font-size: 12px;
    text-align: center;
}

.session-item {
    position: relative;
    margin-bottom: 8px;
    padding: 12px 10px;
    cursor: pointer;
    border: 1px solid transparent;
    border-radius: 12px;
    transition: 0.2s ease;
    background-color: #f8f8f8;
}

.session-item:hover {
    background: rgba(255, 255, 255, 0.75);
    border-color: #d7e9e7;
}

.session-title {
    color: #45636a;
    font-size: 12px;
    font-weight: 600;
    padding-right: 24px;

    span {
        display: block;
        max-width: 100%;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;
    }
}

.session-meta {
    margin-top: 4px;
}

.session-time {
    color: #9baeb0;
    font-size: 10px;
}

.session-preview {
    margin-top: 7px;
    overflow: hidden;
    color: #8da0a3;
    font-size: 11px;
    line-height: 1.5;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.session-statistics {
    display: flex;
    gap: 12px;
    margin-top: 9px;
    color: #9baeb0;
    font-size: 10px;
}

.session-statistics span {
    display: inline-flex;
    align-items: center;
    gap: 3px;
}

.session-actions {
    position: absolute;
    top: 8px;
    right: 4px;
    opacity: 0;
    transition: opacity 0.2s ease;
}

.session-item:hover .session-actions {
    opacity: 1;
}

.consultation-main {
    flex: 1;
    display: flex;
    flex-direction: column;
    padding: 0;
    overflow: hidden;
}

.chat-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 80px;
    padding: 16px 32px;
    background: rgba(255, 255, 255, 0.95);
    border-bottom: 1px solid #edf1f3;
    border-left: 1px solid #edf1f3;
}

.chat-title {
    color: #2f4a51;
    font-size: 16px;
    font-weight: 700;
}

.chat-messages {
    flex: 1;
    min-height: 0;
    padding: 30px 40px;
    overflow-y: auto;
    border-left: 1px solid #edf1f3;
}

.chat-input {
    padding: 16px 40px 24px;
    background: #fff;
    border-top: 1px solid #edf1f3;
    display: flex;
    align-items: flex-end;
    gap: 13px;
    border-left: 1px solid #edf1f3;
}

.input-footer {
    display: flex;
    margin-top: 6px;
    color: #aab7ba;
    font-size: 12px;
}

.input-container {
    flex: 1;
}

.send-button {
    width: 56px;
    height: 56px;
    margin-bottom: 24px;
}

.message-item {
    display: flex;
    gap: 11px;
    max-width: 820px;
    margin-bottom: 22px;
}

.user-message {
    flex-direction: row-reverse;
    margin-left: auto;

    .message-content {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
    }
}

.message-avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 36px;
    height: 36px;
    margin-top: 2px;
    background: #e0e0e0;
    border-radius: 50%;
}

.message-content {
    min-width: 0;
    max-width: min(75%, 680px);
}

.message-bubble {
    padding: 13px 16px;
    color: #53656a;
    font-size: 14px;
    line-height: 1.75;
    background-color: #f8f8f8;
    border: 1px solid #edf1f2;
    border-radius: 16px 16px 16px 16px;
    box-shadow: 0 5px 18px rgba(70, 91, 103, 0.05);
    overflow-wrap: anywhere;
    width: fit-content;
}

.message-time {
    margin-top: 6px;
    color: #aab7ba;
    font-size: 10px;
}

.warm-suggestion {
    display: flex;
    gap: 10px;
    margin-top: 18px;
    padding: 12px;
    background: #fff9ed;
    border: 1px solid #f6ecd5;
    border-radius: 12px;
}

.suggestion-icon,
.action-icon {
    flex: 0 0 auto;
    font-size: 17px;
    line-height: 1.4;
}

.suggestion-content {
    min-width: 0;
}

.suggestion-title,
.actions-title {
    margin-bottom: 4px;
    font-size: 12px;
    font-weight: 700;
}

.suggestion-title {
    color: #887451;
}

.suggestion-text {
    color: #8d8170;
    font-size: 12px;
    line-height: 1.6;
    word-break: break-word;
}

.healing-actions {
    margin-top: 18px;
}

.actions-title {
    color: #5c8182;
}

.actions-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.action-item {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 8px 10px;
    background: #f5fbfa;
    border-radius: 9px;
}

.action-text {
    color: #688284;
    font-size: 12px;
    line-height: 1.6;
    word-break: break-word;
}
</style>