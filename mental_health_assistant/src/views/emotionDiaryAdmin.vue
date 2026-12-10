<template>
    <el-container class="emotion-diary-admin" direction="vertical">
        <PageHead title="情绪日记" class="emotion-diary-admin-page-head"></PageHead>

        <TableSearch
            :formItem="formItem"
            @search="searchByFormData"
        ></TableSearch>

        <el-table :data="tableData" style="width: 100%;">
            <el-table-column label="用户ID" width="100px" prop="userId"></el-table-column>

            <el-table-column label="记录日期" width="120px" prop="diaryDate"></el-table-column>

            <el-table-column label="情绪评分" width="280px">
                <template #default="scoped">
                    <el-rate :model-value="scoped.row.moodScore" :max="10" disabled />
                </template>
            </el-table-column>

            <el-table-column label="生活指标" width="120px">
                <template #default="scoped">
                    <div>
                        <p>睡眠：{{ scoped.row.sleepQuality ?? "-" }} / 5</p>
                        <p>压力：{{ scoped.row.stressLevel ?? "-" }} / 5</p>
                    </div>
                </template>
            </el-table-column>

            <el-table-column label="情绪触发因素" prop="emotionTriggers" show-overflow-tooltip></el-table-column>

            <el-table-column label="今日感想" prop="diaryContent" show-overflow-tooltip></el-table-column>

            <el-table-column label="操作" width="160px">
                <template #default="scoped">
                    <el-button
                        class="action"
                        text
                        type="primary"
                        @click="openDetail(scoped.row as EmotionDiaryAdminData)"
                    >详情</el-button>

                    <el-button
                        class="action"
                        text
                        type="danger"
                        @click="deleteEmotionDiary(scoped.row.id)"
                    >删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-pagination
            class="emotion-diary-admin-pagination"
            layout="prev, pager, next"
            :total="pageResult?.total"
            :page-size="pageResult?.size"
            :current-page="pageResult?.current"
            @current-change="switchPage"
        ></el-pagination>

        <el-dialog
            v-model="detailDialogVisible"
            title="情绪日记详情"
            width="800px"
        >
            <div v-if="currentDetail">
                <div class="detail-section">
                    <h4>用户信息</h4>

                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="用户名">
                            {{ currentDetail.username }}
                        </el-descriptions-item>
                        <el-descriptions-item label="昵称">
                            {{ currentDetail.nickname }}
                        </el-descriptions-item>
                        <el-descriptions-item label="用户ID">
                            {{ currentDetail.userId }}
                        </el-descriptions-item>
                        <el-descriptions-item label="记录日期">
                            {{ currentDetail.diaryDate }}
                        </el-descriptions-item>
                    </el-descriptions>
                </div>

                <div class="detail-section">
                    <h4>情绪状态</h4>

                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="情绪评分">
                            <el-rate :model-value="currentDetail.moodScore" :max="10" disabled
                            />
                        </el-descriptions-item>
                        <el-descriptions-item label="主要情绪">
                            <el-tag type="info">{{ currentDetail.dominantEmotion || "-"
                                }}</el-tag>
                        </el-descriptions-item>
                        <el-descriptions-item label="睡眠质量">
                            {{ currentDetail.sleepQuality ?? "-" }} / 5
                        </el-descriptions-item>
                        <el-descriptions-item label="压力水平">
                            {{ currentDetail.stressLevel ?? "-" }} / 5
                        </el-descriptions-item>
                    </el-descriptions>
                </div>

                <div class="detail-section">
                    <h4>日记内容</h4>

                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="情绪触发因素">
                            {{ currentDetail.emotionTriggers || "无" }}
                        </el-descriptions-item>
                        <el-descriptions-item label="今日感想">
                            {{ currentDetail.diaryContent || "无" }}
                        </el-descriptions-item>
                    </el-descriptions>
                </div>

                <div class="detail-section">
                    <h4>AI 情绪分析结果</h4>

                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="主要情绪">
                            <el-tag type="info">
                                {{ aiAnalysisData?.primaryEmotion || "暂无" }}
                            </el-tag>
                        </el-descriptions-item>

                        <el-descriptions-item label="情绪强度">
                            <el-progress
                                v-if="aiAnalysisData?.emotionScore != null"
                                :percentage="aiAnalysisData.emotionScore"
                                color="#888888"
                                :stroke-width="8"
                            />

                            <span v-else>暂无</span>
                        </el-descriptions-item>

                        <el-descriptions-item label="风险等级">
                            <el-tag type="info">
                                {{ aiAnalysisData?.riskLevel || "暂无" }}
                            </el-tag>
                        </el-descriptions-item>

                        <el-descriptions-item label="情绪性质">
                            <el-tag type="info">
                                {{
                                    aiAnalysisData == null
                                        ? "暂无"
                                        : aiAnalysisData.isNegative
                                            ? "负面情绪"
                                            : "正面情绪"
                                }}
                            </el-tag>
                        </el-descriptions-item>
                    </el-descriptions>
                </div>

                <div class="ai-suggestion-section">
                    <h5>专业建议</h5>

                    <div class="suggestion-content">
                        {{ aiAnalysisData?.suggestion || "暂无" }}
                    </div>
                </div>

                <div class="ai-risk-section">
                    <h5>风险描述</h5>

                    <div class="suggestion-content">
                        {{ aiAnalysisData?.riskDescription || "暂无" }}
                    </div>
                </div>
            </div>

            <div class="ai-improvements-section">
                <h5>改善建议</h5>

                <ul v-if="aiAnalysisData?.improvementSuggestions" class="improvement-list">
                    <li
                        v-for="item in aiAnalysisData?.improvementSuggestions ?? []"
                        :key="item"
                    >
                        {{ item }}
                    </li>
                </ul>

                <div v-else style="margin-top: 12px; margin-bottom: 4px;">暂无</div>
            </div>
        </el-dialog>
    </el-container>
</template>

<script setup lang="ts">
import PageHead from "@/components/PageHead.vue";
import TableSearch from "@/components/TableSearch.vue";
import {onMounted, ref} from "vue";
import {
    deleteEmotionDiaryAdmin,
    type EmotionDiaryAdminData, type EmotionDiaryAdminPageParams,
    type EmotionDiaryAdminPageResult, type EmotionDiaryAIAnalysisData, getEmotionDiaryAdminPage
} from "@/api/diary.ts";
import {ElMessageBox} from "element-plus";

const formItem = [
    { prop: "userId", component: "el-input", label: "用户ID", placeholder: "请输入用户ID" },
    { prop: "moodScoreRange", component: "el-select", label: "情绪评分范围", placeholder: "请选择情绪评分范围", options: [
            { label: "低分（1-3）", value: "1-3" },
            { label: "中分（4-6）", value: "4-6" },
            { label: "高分（7-10）", value: "7-10" },
        ],
    },
]

const tableData = ref<EmotionDiaryAdminData[]>([]);
const pageResult = ref<EmotionDiaryAdminPageResult>();

const emotionDiaryAdminPageParams: EmotionDiaryAdminPageParams = {
    currentPage: 1,
    size: 10
}

const loadPage = async ()=>{
    pageResult.value = await getEmotionDiaryAdminPage(emotionDiaryAdminPageParams);
    tableData.value = pageResult.value.records;
}

const switchPage = async (page: number)=>{
    emotionDiaryAdminPageParams.currentPage = page;
    return loadPage();
}

const searchByFormData = async (formData: Record<string, string | number>)=>{
    emotionDiaryAdminPageParams.userId = formData.userId ? formData.userId : "";
    emotionDiaryAdminPageParams.currentPage = 1;
    emotionDiaryAdminPageParams.minMoodScore = undefined;
    emotionDiaryAdminPageParams.maxMoodScore = undefined;
    const range = formData.moodScoreRange;

    if (range) {
        const [min, max] = String(range).split("-").map(Number);
        emotionDiaryAdminPageParams.minMoodScore = min;
        emotionDiaryAdminPageParams.maxMoodScore = max;
    }

    await loadPage();
}

const deleteEmotionDiary = async (id: number)=>{
    await ElMessageBox.confirm("确认删除该条记录吗？", "删除确认", {
        confirmButtonText: "确认",
        cancelButtonText: "取消",
        type: "error",
    });

    await deleteEmotionDiaryAdmin(id);
    await loadPage();
}

const detailDialogVisible = ref(false);
const currentDetail = ref<EmotionDiaryAdminData | null>(null);
const aiAnalysisData = ref<EmotionDiaryAIAnalysisData | null>(null);
const openDetail = (row: EmotionDiaryAdminData) => {
    currentDetail.value = row;
    aiAnalysisData.value = row.aiEmotionAnalysis
        ? JSON.parse(row.aiEmotionAnalysis)
        : null;
    detailDialogVisible.value = true;
};

onMounted(() => {
    loadPage();
})
</script>

<style scoped lang="scss">
.emotion-diary-admin {
    background-color: white;
    height: 100%;
    width: 100%;
    padding-inline: 24px;
}

.emotion-diary-admin-pagination {
    margin: 15px 0;
    justify-content: center;
}

.emotion-diary-admin-page-head {
    flex-shrink: 0;
}

.action {
    padding: 0;
    height: auto;
    margin-right: 24px;
}

.detail-section {
    margin-bottom: 24px;

    h4 {
        margin: 0 0 12px;
        color: #303133;
        font-size: 16px;
        font-weight: 600;
    }
}

.ai-suggestion-section,
.ai-risk-section,
.ai-improvements-section {
    margin-top: 16px;
    padding: 16px;
    background-color: #f5f7fa;
    border: 1px solid #e4e7ed;
    border-radius: 6px;
    text-align: left;

    h5 {
        margin: 0 0 10px;
        color: #555555;
        font-size: 15px;
        font-weight: 600;
    }
}

.suggestion-content {
    color: #606266;
    font-size: 14px;
    line-height: 1.8;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}

.improvement-list {
    margin: 0;
    padding: 0;
    list-style: none;

    li {
        padding: 4px 0;
        color: #606266;
        font-size: 14px;
        line-height: 1.8;
        overflow-wrap: anywhere;
    }
}
</style>