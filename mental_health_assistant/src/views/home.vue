<template>
    <el-container class="main-container">
        <el-main class="main-content">
            <el-space class="left-space">
                <el-text class="left-space-title">
                    一次温暖的对话<br/>
                    <el-text tag="span">化孤独为慰藉</el-text>
                </el-text>

                <el-text tag="p" class="left-space-description">
                    每个深夜，每个焦虑的时刻，我们都在这里。不必独自承受，让心与心的相连温暖您的每一天。
                </el-text>

                <el-space class="actions">
                    <el-button size="large">开始倾诉，获得陪伴</el-button>
                    <el-button size="large" class="ghost-button">记录心情，释放情感</el-button>
                </el-space>
            </el-space>

            <el-space class="right-space">
                <el-image :src="iconUrl" style="width: 150px; height: 150px;"></el-image>
            </el-space>
        </el-main>
    </el-container>
</template>

<script setup lang="ts">

const iconUrl = new URL("@/assets/images/robot_reverse.png", import.meta.url).href;
</script>

<style lang="scss" scoped>
.main-container {
    height: 100%;
    background-color: deepskyblue;
}

.main-content {
    display: flex;
    align-items: center;
    padding: 0;
}

.left-space {
    height: 100%;
    width: 50%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: flex-end !important;
    padding-right: 5%;
}

.left-space-title {
    display: block;
    font-size: 36px;
    font-weight: 700;
    line-height: 1.5;
    color: #333333;
    text-align: right;

    span {
        font-size: 24px;
        color: white;
    }
}

.left-space-description {
    display: block;
    margin-top: 20px;
    font-size: 16px;
    line-height: 1.8;
    color: #333333;
    text-align: right;
    width: 50vh;
}

.actions {
    margin-top: 32px;
}

.ghost-button {
    background-color: transparent;
    border-color: #ffffff;
    color: #ffffff;
}

.ghost-button:hover {
    background-color: #ffffff;
    border-color: #ffffff;
    color: deepskyblue;
}

.right-space {
    width: 50%;
    height: 100%;
    display: flex;
    padding-left: 12%;
}
</style>