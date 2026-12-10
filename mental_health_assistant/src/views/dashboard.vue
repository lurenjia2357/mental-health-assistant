<template>
    <el-container class="dashboard-container">
        <el-row :gutter="20">
            <el-col
                :xs="24"
                :sm="12"
                :lg="6"
                v-for="card in overviewCards"
                :key="card.label"
            >
                <el-card>
                    <div class="card-content">
                        <div class="avatar" :style="{ backgroundColor: card.color }">
                            <el-image style="width: 28px; height: 28px;" :src="card.icon"/>
                        </div>

                        <div class="info">
                            <p class="title">{{ card.label }}</p>
                            <p class="number">{{ card.value }}</p>
                            <p class="subtitle">{{ card.subtitle }}</p>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :xs="24" :lg="12">
                <el-card>
                    <template #header>情绪趋势分析</template>
                    <div ref="emotionChartRef" style="width: 100%; height: 300px; margin-top: 15px;"></div>
                </el-card>
            </el-col>

            <el-col :xs="24" :lg="12">
                <el-card>
                    <template #header>咨询会话统计</template>

                    <div v-if="consultationStatistics" class="statistics-list">
                        <div class="statistics-item">
                            <div class="statistics-label">总会话数</div>
                            <div class="statistics-value">
                                {{ consultationStatistics.totalSessions }}
                            </div>
                        </div>

                        <div class="statistics-item">
                            <div class="statistics-label">活跃用户</div>
                            <div class="statistics-value">
                                {{ overviewData?.systemOverview.activeUsers }}
                            </div>
                        </div>
                    </div>

                    <div ref="consultationChartRef" style="width: 100%; height: 300px;"></div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="24">
                <el-card>
                    <template #header>用户活跃度趋势</template>
                    <div ref="userActivityChartRef" style="width: 100%; height: 400px;"></div>
                </el-card>
            </el-col>
        </el-row>
    </el-container>
</template>

<script setup lang="ts">
import {ref, onMounted, computed, onBeforeUnmount} from "vue";
import * as echarts from "echarts";
import { getDataAnalyticsOverview, type DataAnalysis } from "@/api/analytics";
import usersIcon from "@/assets/images/users.png";
import heartIcon from "@/assets/images/heart.png";
import dialogueIcon from "@/assets/images/dialogue.png";
import smileIcon from "@/assets/images/smile.png";

const overviewData = ref<DataAnalysis | null>(null);
const overviewCards = computed(() => {
    const systemOverview = overviewData.value?.systemOverview;

    return [
        {
            label: "总用户数",
            value: systemOverview?.totalUsers ?? "-",
            subtitle: `活跃用户：${systemOverview?.activeUsers ?? 0}`,
            color: "#a78bfa",
            icon: usersIcon
        },
        {
            label: "情绪日志",
            value: systemOverview?.totalDiaries ?? "-",
            subtitle: `今日新增：${systemOverview?.todayNewDiaries ?? 0}`,
            color: "#d9a06a",
            icon: heartIcon
        },
        {
            label: "咨询会话",
            value: systemOverview?.totalSessions ?? "-",
            subtitle: `今日新增：${systemOverview?.todayNewSessions ?? 0}`,
            color: "#dc2626",
            icon: dialogueIcon
        },
        {
            label: "平均情绪",
            value: systemOverview?.avgMoodScore ?? "-",
            subtitle: "情绪健康指数",
            color: "#38bdf8",
            icon: smileIcon
        },
    ];
});

const emotionChartRef = ref<HTMLDivElement>();
const consultationChartRef = ref<HTMLDivElement>();
const userActivityChartRef = ref<HTMLDivElement>();

let emotionChart: echarts.ECharts | null = null;
let consultationChart: echarts.ECharts | null = null;
let userActivityChart: echarts.ECharts | null = null;

const initChart = (
    container: HTMLDivElement,
    existing: echarts.ECharts | null
)=>{
    existing?.dispose();
    return echarts.init(container);
};

const drawEmotionChart = () => {
    if (!emotionChartRef.value) {
        return;
    }

    emotionChart?.dispose();
    emotionChart = echarts.init(emotionChartRef.value, null, { height: 370 });

    const trend = overviewData.value?.emotionTrendAnalysis ?? [];

    emotionChart.setOption({
        tooltip: { trigger: "axis" },
        legend: { data: ["平均情绪评分", "记录数量"], top: 0 },
        grid: { left: 40, right: 40, top: 0, bottom: 32 },
        xAxis: { type: "category", data: trend.map((item) => item.date) },
        yAxis: [
            { type: "value", name: "评分" },
            { type: "value", name: "记录数" },
        ],
        series: [
            {
                name: "平均情绪评分",
                type: "line",
                smooth: true,
                data: trend.map((item) => item.avgMoodScore),
            },
            {
                name: "记录数量",
                type: "line",
                smooth: true,
                yAxisIndex: 1,
                data: trend.map((item) => item.recordCount),
            },
        ],
    });
};

const consultationStatistics = computed(() => {
    return overviewData.value?.consultationStatistics;
});

const drawConsultationChart = () => {
    if (!consultationChartRef.value) {
        return;
    }

    if (!consultationStatistics.value) {
        return;
    }

    consultationChart = initChart(consultationChartRef.value, consultationChart);

    consultationChart.setOption({
        color: ["#409eff", "#f56c6c"],
        tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
        legend: { data: ["会话数量", "参与用户数"], top: 0 },
        grid: { left: 40, right: 40, top: 40, bottom: 40 },
        xAxis: {
            type: "category",
            data: consultationStatistics.value.sessionStatisticsList.map(
                (item) => item.date,
            ),
        },
        yAxis: { type: "value" },
        series: [
            {
                name: "会话数量",
                type: "bar",
                barWidth: "28%",
                data: consultationStatistics.value.sessionStatisticsList.map(
                    (item) => item.sessionCount,
                ),
            },
            {
                name: "参与用户数",
                type: "bar",
                barWidth: "28%",
                data: consultationStatistics.value.sessionStatisticsList.map(
                    (item) => item.userCount,
                ),
            },
        ],
    });
};

const drawUserActivityChart = () => {
    if (!userActivityChartRef.value) {
        return;
    }

    userActivityChart = initChart(userActivityChartRef.value, userActivityChart);

    const userActivityTrend = overviewData.value?.userActivityTrend ?? [];
    userActivityChart.setOption({
        color: ["#409eff", "#67c23a", "#e6a23c", "#f56c6c"],
        tooltip: { trigger: "axis" },
        legend: {
            data: ["活跃用户", "新增用户", "日记用户", "咨询用户"],
            top: 0,
        },
        grid: { left: 40, right: 40, top: 40, bottom: 40 },
        xAxis: {
            type: "category",
            data: userActivityTrend.map((item) => item.date),
        },
        yAxis: { type: "value" },
        series: [
            {
                name: "活跃用户",
                type: "line",
                smooth: true,
                data: userActivityTrend.map((item) => item.activeUsers),
            },
            {
                name: "新增用户",
                type: "line",
                smooth: true,
                data: userActivityTrend.map((item) => item.newUsers),
            },
            {
                name: "日记用户",
                type: "line",
                smooth: true,
                data: userActivityTrend.map((item) => item.diaryUsers),
            },
            {
                name: "咨询用户",
                type: "line",
                smooth: true,
                data: userActivityTrend.map((item) => item.consultationUsers),
            },
        ],
    });
};

onMounted(async () => {
    try {
        overviewData.value = await getDataAnalyticsOverview();
    } catch {
        overviewData.value = null;
    }

    drawEmotionChart();
    drawConsultationChart();
    drawUserActivityChart();
});

onBeforeUnmount(() => {
    emotionChart?.dispose();
    consultationChart?.dispose();
    userActivityChart?.dispose();

    emotionChart = null;
    consultationChart = null;
    userActivityChart = null;
});
</script>

<style scoped lang="scss">
.dashboard-container {
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    padding: 20px;
    display: flex;
    flex-direction: column;
    overflow-y: auto;
    background-color: white;    // 保留你的设计

    .el-row {
        row-gap: 20px;
    }

    .el-card {
        height: 100%;
        border-color: #ebeef5;
        border-radius: 6px;
    }

    :deep(.el-card__body) {
        height: 100%;
        padding: 0;
        box-sizing: border-box;
    }

    .card-content {
        min-height: 120px;
        padding: 20px;
        display: flex;
        align-items: center;
        gap: 16px;
        box-sizing: border-box;
    }
}

.avatar {
    width: 56px;
    height: 56px;
    flex-shrink: 0;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.info {
    min-width: 0;          // 允许文字被压缩/省略
    text-align: left;

    p { margin: 0; }

    .title {
        color: #606266;
        font-size: 16px;
    }

    .number {
        margin: 6px 0;
        color: #303133;
        font-size: 26px;
        font-weight: 600;
        line-height: 1.2;
    }

    .subtitle {
        color: #909399;
        font-size: 14px;
    }
}

.statistics-list {
    display: flex;
    gap: 12px;
    padding: 12px 20px 0;
    box-sizing: border-box;
}

.statistics-item {
    flex: 1;
    padding: 10px 0;
    text-align: center;
    background-color: #f5f7fa;
    border-radius: 4px;
    height: 80px;
}

.statistics-label {
    color: #909399;
    font-size: 13px;
}

.statistics-value {
    margin-top: 6px;
    color: #303133;
    font-size: 22px;
    font-weight: 600;
}
</style>