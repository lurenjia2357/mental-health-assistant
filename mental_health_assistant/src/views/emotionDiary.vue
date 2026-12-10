<template>
    <div class="diary-container">
        <div class="diary-title">
            <el-image :src="titleIconUrl" class="diary-title-icon"></el-image>

            <h1 class="diary-title-text">情绪日记</h1>
        </div>

        <div class="diary-score-container">
            <div class="diary-box-title">
                <h3 class="diary-box-title-text">今日情绪评分</h3>
            </div>

            <el-text class="diary-score-hint">您今天的整体情绪状态如何？（1-10分）</el-text>

            <div class="diary-score">
                <el-rate
                    v-model="moodScore"
                    :texts="emotionStatus"
                    show-text
                    :max="10"
                    size="large"
                    class="diary-rate"
                >
                </el-rate>
            </div>
        </div>

        <div class="main-emotion">
            <div class="diary-box-title">
                <h3 class="diary-box-title-text">主要情绪</h3>
            </div>

            <div class="emotion-grid">
                <div
                    class="emotion-grid-item"
                    v-for="emotion in emotionOptions"
                    :key="emotion.name"
                    @click="selectedEmotion = emotion.name"
                    :class="{ selected: emotion.name === selectedEmotion }"
                >
                    <el-image :src="emotion.url" class="emotion-icon"></el-image>
                    <span class="emotion-name">{{ emotion.name }}</span>
                </div>
            </div>
        </div>

        <div class="detail-record-container">
            <div class="diary-box-title">
                <h3 class="diary-box-title-text">详细记录</h3>
            </div>

            <div class="detail-record-input" style="margin-top: -24px;">
                <el-text style="align-self: flex-start;">情绪触发因素</el-text>

                <el-input
                    v-model="emotionalTriggers"
                    type="textarea"
                    :rows="5"
                    maxlength="1000"
                    show-word-limit
                    resize="none"
                    placeholder="今天什么事影响了您的情绪？"
                ></el-input>
            </div>

            <div class="detail-record-input">
                <el-text style="align-self: flex-start;">今日感想</el-text>

                <el-input
                    v-model="todayThoughts"
                    type="textarea"
                    :rows="5"
                    maxlength="2000"
                    show-word-limit
                    resize="none"
                    placeholder="写下您今天的感想，体会生活中的趣味..."
                ></el-input>
            </div>

            <div class="detail-record-actions">
                <div class="detail-record-input">
                    <el-text style="align-self: flex-start;">睡眠质量</el-text>

                    <el-select v-model="sleepQuality" placeholder="请选择">
                        <el-option
                            v-for="(label, index) in sleepLevels"
                            :key="label"
                            :label="label"
                            :value="index + 1"
                        ></el-option>
                    </el-select>
                </div>

                <div class="detail-record-input">
                    <el-text style="align-self: flex-start;">压力水平</el-text>

                    <el-select v-model="stressLevel" placeholder="请选择">
                        <el-option
                            v-for="(label, index) in stressLevels"
                            :key="label"
                            :label="label"
                            :value="index + 1"
                        ></el-option>
                    </el-select>
                </div>

                <div class="detail-action-buttons">
                    <el-button @click="resetDetailRecord">重置</el-button>
                    <el-button type="primary" @click="submit" :loading="isSubmitting">提交</el-button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {type EmotionDiaryCommandData, submitEmotionDiary} from "@/api/diary.ts";
import {dayjs, ElMessage} from "element-plus";

const titleIconUrl = new URL("@/assets/images/heart.png", import.meta.url).href;

const moodScore = ref(0);
const emotionStatus = [
    '绝望崩溃', '消极抑郁', '焦虑烦躁', '低落不悦', '平静淡然',
    '轻松惬意', '愉悦舒心', '欢欣满足', '兴奋欣喜', '极致幸福'
];

const selectedEmotion = ref('');
const emotionOptions = [
    { name: '开心', url: new URL('@/assets/images/开心.png', import.meta.url).href },
    { name: '平静', url: new URL('@/assets/images/平静.png', import.meta.url).href },
    { name: '悲伤', url: new URL('@/assets/images/悲伤.png', import.meta.url).href },
    { name: '焦虑', url: new URL('@/assets/images/焦虑.png', import.meta.url).href },
    { name: '惊讶', url: new URL('@/assets/images/惊讶.png', import.meta.url).href },
    { name: '困惑', url: new URL('@/assets/images/困惑.png', import.meta.url).href },
    { name: '疲劳', url: new URL('@/assets/images/疲劳.png', import.meta.url).href },
    { name: '兴奋', url: new URL('@/assets/images/兴奋.png', import.meta.url).href }
];

const emotionalTriggers = ref("");
const todayThoughts = ref("")

const sleepLevels = ['很差', '较差', '一般', '良好', '优秀'];
const stressLevels = ['很低', '较低', '中等', '较高', '很高'];

const sleepQuality = ref<number>();
const stressLevel = ref<number>();

const resetDetailRecord = ()=>{
    emotionalTriggers.value = '';
    todayThoughts.value = '';
    sleepQuality.value = undefined;
    stressLevel.value = undefined;
}

const EmotionDiaryCommandDataPayload = computed<EmotionDiaryCommandData>(()=>({
    diaryDate: dayjs().format('YYYY-MM-DD'),
    moodScore: moodScore.value,
    dominantEmotion: selectedEmotion.value,
    emotionTriggers: emotionalTriggers.value,
    diaryContent: todayThoughts.value,
    sleepQuality: sleepQuality.value,
    stressLevel: stressLevel.value,
}))

const isSubmitting = ref(false);
const resetAll = ()=>{
    moodScore.value = 0;
    selectedEmotion.value = '';
    resetDetailRecord();
}

const submit = async () => {
    if (!moodScore.value || !selectedEmotion.value) {
        ElMessage.error('请选择情绪评分与主要情绪');
        return;
    }

    isSubmitting.value = true;

    try {
        const submitResult = await submitEmotionDiary(EmotionDiaryCommandDataPayload.value)
        ElMessage.success(submitResult);
        resetAll();
    } finally {
        isSubmitting.value = false;
    }
}
</script>

<style scoped lang="scss">
.diary-container {
    width: 100%;
    min-height: 100%;
    background-color: #f8f8f8;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 24px;
}

.diary-title {
    width: 50%;
    height: 100px;
    display: flex;
    align-items: center;
}

.diary-title-icon {
    width: 48px;
    height: 48px;
    margin-right: 24px;
}

.diary-title-text {
    color: #333333;
}

.diary-score-container {
    background-color: white;
    display: flex;
    flex-direction: column;
    height: 200px;
    width: 50%;
    padding-inline: 24px;
    border-radius: 12px;
    box-shadow: 0 0 24px rgba(33, 33, 33, 0.04);
}

.diary-box-title {
    width: 100%;
    height: auto;
    display: flex;
    align-items: center;
}

.diary-box-title-text {
    color: #333333;

    &::before {
        display: inline-block;
        content: '';
        width: 4px;
        border-radius: 2px;
        background-color: limegreen;
        height: 20px;
        margin-right: 10px;
        vertical-align: middle;
    }
}

.diary-score-hint {
    align-self: flex-start;
}

.diary-score {
    flex: 1;
    width: 100%;
    display: flex;
    align-items: center;
}

.diary-rate {
    --el-rate-icon-size: 24px;
    --el-rate-icon-margin: 8px;
}

.main-emotion {
    width: 50%;
    height: auto;
    background-color: white;
    padding-inline: 24px;
    border-radius: 12px;
    box-shadow: 0 0 24px rgba(33, 33, 33, 0.04);
}

.emotion-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 24px;
}

.emotion-grid-item:hover {
    background-color: #ffffff;
    box-shadow: 0 8px 18px rgba(80, 80, 80, 0.08);
    transform: translateY(-2px);
}

.emotion-grid-item {
    width: 100%;
    background-color: #f8f8f8;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 16px 8px;
    cursor: pointer;
    border-radius: 12px;
    transition: box-shadow 0.25s ease, background-color 0.25s ease, transform 0.25s ease;
    border: 2px solid #dddddd;

    &.selected {
        background-color: #e7f3f3;
        box-shadow: 0 0 0 2px #74c4b7;
        border-color: transparent;
    }
}

.emotion-icon {
    width: 64px;
    height: 64px;
}

.emotion-name {
    font-size: 14px;
    color: #666666;
}

.detail-record-container {
    display: flex;
    flex-direction: column;
    width: 50%;
    height: auto;
    background-color: white;
    padding-inline: 24px;
    padding-bottom: 24px;
    margin-bottom: 24px;
    border-radius: 12px;
    box-shadow: 0 0 24px rgba(33, 33, 33, 0.04);
    gap: 24px;
}

.detail-record-input {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.detail-record-actions {
    border-top: 1px solid #edf1f3;
    padding-top: 20px;
    display: flex;
    gap: 24px;
    align-items: flex-end;

    .detail-record-input {
        flex: 1;
    }

    .el-select {
        width: 100%;
    }
}

.detail-action-buttons {
    display: flex;
    gap: 12px;
    margin-left: auto;
}

.detail-action-buttons .el-button {
    border-radius: 10px;
    padding: 10px 24px;
    font-weight: 500;
}
</style>