<template>
    <el-space class="page-head">
        <el-text class="page-title">{{ props.title }}</el-text>

        <el-space class="action-button">
            <slot name="buttons"></slot>
        </el-space>
    </el-space>
</template>

<script setup lang="ts">
const props = defineProps({
    title: {
        type: String,
        default: '页面标题'
    }
})
</script>

<style scoped lang="scss">
.page-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 50px;
    width: 100%;

    .page-title {
        font-family: '微软雅黑', sans-serif;
        font-size: 24px;
        color: #444444;
    }
}
</style>