<template>
    <el-container class="sessions-container" direction="vertical">
        <PageHead title="咨询记录"></PageHead>

        <el-table :data="tableData" style="width: 100%;">
            <el-table-column label="用户" width="160px">
                <template #default="scoped">
                    <el-space :size="8">
                        <el-avatar :size="42">
                            {{ scoped.row.userNickname?.slice(0, 5) }}
                        </el-avatar>

                        <span>{{ scoped.row.userNickname }}</span>
                    </el-space>
                </template>
            </el-table-column>

            <el-table-column label="会话">
                <template #default="scoped">
                    <div class="session-title">{{ scoped.row.sessionTitle }}</div>
                    <div class="session-preview">{{ scoped.row.lastMessageContent }}</div>
                </template>
            </el-table-column>

            <el-table-column
                prop="messageCount"
                label="消息数"
                width="90px"
            ></el-table-column>

            <el-table-column
                prop="lastMessageTime"
                label="时间"
                width="180px"
            ></el-table-column>

            <el-table-column label="操作" width="160px">
                <template #default="scoped">
                    <el-button
                        class="action"
                        type="primary"
                        text
                        @click="openSessionDetailDialog(scoped.row as SessionItemResponseData)"
                    >详情</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-pagination
            class="sessions-pagination"
            layout="prev, pager, next"
            :total="pagination.total"
            :page-size="pagination.size"
            :current-page="pagination.currentPage"
            @current-change="switchSessionPage"
        ></el-pagination>

        <el-dialog
            v-model="showSessionDetailDialog"
            title="咨询会话详情"
            width="70%"
        >
            <div class="dialog-header">
                <span>用户：{{ currentSession?.userNickname }}</span>
                <span>开始时间：{{ currentSession?.startedAt }}</span>
                <span>消息数：{{ currentSession?.messageCount }}</span>
            </div>

            <div v-loading="isLoadingDialogueMessages" class="dialog-body">
                <div class="messages-list" v-if="sessionMessages.length > 0">
                    <div
                        v-for="message in sessionMessages"
                        :key="message.id"
                        class="message-item"
                        :class="message.senderType === 1 ? 'user-message' : 'ai-message'"
                    >
                        <div class="message-header">
                            <span class="sender">{{ message.senderType === 1 ? '用户' : 'AI助手' }}</span>
                            <span class="time">{{ message.createdAt }}</span>
                        </div>

                        <div class="message-content">{{ message.content }}</div>
                    </div>
                </div>

                <el-empty
                    v-else
                    description="该会话暂无消息"
                    :image-size="72"
                ></el-empty>
            </div>
        </el-dialog>
    </el-container>
</template>

<script setup lang="ts">
import PageHead from "@/components/PageHead.vue";
import {
    getSessionList,
    type SessionItemResponseData,
    type ConsultationMessageData,
    getSessionDetail
} from "@/api/consultation.ts";
import {onMounted, reactive, ref} from "vue";

const pagination = reactive({
    currentPage: 1,
    size: 10,
    total: 0
})

const tableData = ref<SessionItemResponseData[]>([]);

const fetchSessionPage = async ()=>{
    const result = await getSessionList(pagination.currentPage, pagination.size);
    tableData.value = result.records;
    pagination.total = result.total ?? 0;
}

const switchSessionPage = async (page: number)=>{
    pagination.currentPage = page;
    await fetchSessionPage();
}

const showSessionDetailDialog = ref<boolean>(false);
const currentSession = ref<SessionItemResponseData>();
const sessionMessages = ref<ConsultationMessageData[]>([]);
const isLoadingDialogueMessages = ref<boolean>(false);
const openSessionDetailDialog = async (session: SessionItemResponseData)=>{
    currentSession.value = session;
    sessionMessages.value = [];
    showSessionDetailDialog.value = true;

    isLoadingDialogueMessages.value = true;
    try {
        sessionMessages.value = await getSessionDetail(session.sessionId);
    } finally {
        isLoadingDialogueMessages.value = false;
    }
};

onMounted(() => {
    fetchSessionPage();
})
</script>

<style scoped lang="scss">
.sessions-container {
    width: 100%;
    height: 100%;
    padding-inline: 24px;
    background: #fff;
}

.session-title {
    font-size: 14px;
    color: #303133;
    font-weight: 500;
}

.session-preview {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.sessions-pagination {
    margin: 15px 0;
    justify-content: center;
}

.dialog-header {
    display: flex;
    gap: 24px;
    padding: 12px 16px;
    margin-bottom: 16px;
    background: #f7f8fa;
    border-radius: 6px;
    font-size: 14px;
    color: #303133;
}

.dialog-body {
    min-height: 120px;
}

.messages-list {
    display: flex;
    flex-direction: column;
    gap: 14px;
    max-height: 52vh;
    overflow-y: auto;
    padding: 4px 8px 4px 2px;
}

.message-item {
    width: fit-content;
    max-width: 78%;
    padding: 12px 14px;
    border: 1px solid transparent;
    border-radius: 8px;
    box-sizing: border-box;
}

.user-message {
    align-self: flex-end;
    background-color: #ecf5ff;
    border-color: #c6e2ff;
}

.ai-message {
    align-self: flex-start;
    background-color: #f5f7fa;
    border-color: #e4e7ed;
}

.message-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
}

.sender {
    color: #606266;
    font-size: 13px;
    font-weight: 600;
}

.time {
    margin-left: auto;
    color: #909399;
    font-size: 12px;
    white-space: nowrap;
}

.message-content {
    color: #303133;
    font-size: 14px;
    line-height: 1.75;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}

.messages-list {
    display: flex;
    flex-direction: column;
    gap: 14px;
    max-height: 52vh;
    overflow-y: auto;
    padding: 4px 8px 4px 2px;
}

.message-item {
    width: fit-content;
    max-width: 78%;
    padding: 12px 14px;
    border: 1px solid transparent;
    border-radius: 8px;
    box-sizing: border-box;
}

.user-message {
    align-self: flex-end;
    background-color: #ecf5ff;
    border-color: #c6e2ff;
}

.ai-message {
    align-self: flex-start;
    background-color: #f5f7fa;
    border-color: #e4e7ed;
}

.message-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
}

.sender {
    color: #606266;
    font-size: 13px;
    font-weight: 600;
}

.time {
    margin-left: auto;
    color: #909399;
    font-size: 12px;
    white-space: nowrap;
}

.message-content {
    color: #303133;
    font-size: 14px;
    line-height: 1.75;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}

.action {
    padding: 0;
    height: auto;
    margin-right: 24px;
}
</style>