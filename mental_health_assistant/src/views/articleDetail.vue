<template>
    <div class="article-detail-container">
        <div class="header">
            <div class="header-content">
                <el-image :src="bookIconUrl" class="header-icon" />
                <h1>文章详情</h1>
            </div>
        </div>

        <div v-if="articleDetail">
            <section class="article-info">
                <div class="card-title">
                    <h3>文章信息</h3>
                    <el-tag>{{ articleDetail.categoryName }}</el-tag>
                </div>

                <h1>{{ articleDetail.title }}</h1>

                <p v-if="articleDetail.summary" class="summary">
                    {{ articleDetail.summary }}
                </p>

                <div class="article-meta">
                <span>
                    <el-icon><Avatar /></el-icon>
                    {{ articleDetail.authorName }}
                </span>

                    <span>
                    <el-icon><List /></el-icon>
                    {{ articleDetail.updatedAt }}
                </span>

                    <span>
                    <el-icon><Platform /></el-icon>
                    {{ articleDetail.readCount }} 次阅读
                </span>
                </div>
            </section>

            <section class="article-content">
                <div class="card-title">
                    <h3>正文内容</h3>
                </div>

                <div
                    class="content-wrapper"
                    v-html="articleDetail.content"
                ></div>

                <div
                    v-if="articleDetail.tagArray && articleDetail.tagArray.length > 0"
                    class="tags-content"
                >
                    <h4>相关标签</h4>

                    <div class="tags-list">
                        <el-tag
                            v-for="tag in articleDetail.tagArray"
                            :key="tag"
                            type="info"
                        >
                            {{ tag }}
                        </el-tag>
                    </div>
                </div>
            </section>
        </div>

        <p v-else class="loading-text">正在加载文章...</p>
    </div>
</template>

<script setup lang="ts">
import {getKnowledgeArticleDetailById, type KnowledgeArticle} from "@/api/knowledge.ts";
import {onMounted, ref} from "vue";
import {Avatar, List, Platform} from "@element-plus/icons-vue";

const props = defineProps<{
    id: string;
}>();

const articleDetail = ref<KnowledgeArticle>();
const bookIconUrl = new URL("@/assets/images/图书.png", import.meta.url).href;

onMounted(async () => {
    articleDetail.value = await getKnowledgeArticleDetailById(props.id);
})
</script>

<style scoped lang="scss">
.article-detail-container {
    min-height: 100%;
    box-sizing: border-box;
    background-color: #fafafa;
    padding: 24px 0;
}

.header {
    max-width: 860px;
    margin: 0 auto 20px;
}

.header-content {
    display: flex;
    align-items: center;
    gap: 14px;

    h1 {
        margin: 0;
        font-size: 22px;
        font-weight: 700;
        color: #354c55;
    }
}

.header-icon {
    width: 60px;
    height: 60px;
}

.article-info {
    max-width: 860px;
    margin: 0 auto;
    padding: 28px 32px;
    box-sizing: border-box;
    background: #fff;
    border: 1px solid #edf1f2;
    border-radius: 16px;
    box-shadow: 0 0 16px rgba(128, 128, 128, 0.04);

    h1 {
        margin: 20px 0 16px;
        font-size: 24px;
        font-weight: 700;
        line-height: 1.4;
        color: #2c3e44;
        overflow-wrap: anywhere;
    }
}

.summary {
    margin: 0 0 16px;
    padding: 12px 18px;
    border-radius: 8px;
    background: #f8f8f8;
    font-size: 14px;
    line-height: 1.5;
    color: #5c6f74;
}

.article-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 16px 24px;
    margin-top: 20px;
    color: #88999d;
    font-size: 13px;

    span {
        display: inline-flex;
        align-items: center;
        gap: 6px;
    }

    .el-icon {
        font-size: 14px;
    }
}

.card-title {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
        margin: 0;
        border-left: 4px solid #74c4b7;
        padding-left: 12px;
        line-height: 1.5;
    }
}

.article-content {
    max-width: 860px;
    margin: 20px auto 0;
    padding: 28px 32px;
    box-sizing: border-box;
    background: #ffffff;
    border: 1px solid #edf1f2;
    border-radius: 16px;
    box-shadow: 0 0 16px rgba(128, 128, 128, 0.04);
}

.content-wrapper {
    margin-top: 20px;
    font-size: 15px;
    line-height: 1.85;
    color: #3f4f54;
    word-break: break-word;

    :deep(img) {
        max-width: 100%;
        height: auto;
        margin: 12px 0;
        border-radius: 8px;
    }

    :deep(strong) {
        color: #223344;
        font-weight: 600;
    }
}

.tags-content {
    margin-top: 32px;
    border-top: 1px dashed #eeeeee;
}

.tags-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.loading-text {
    display: grid;
    place-items: center;
    height: calc(100vh - 8vh - 48px);
    margin: 0;
}
</style>