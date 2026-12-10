<template>
    <el-space class="markdown-content">{{ content }}</el-space>
</template>

<script setup lang="ts">
defineProps({
    content: {
        type: String,
        required: true
    },
    isAIMessage: {
        type: Boolean,
        default: false
    }
})
</script>

<style scoped lang="scss">

</style>