<template>
    <div class="knowledge-container">
        <div class="header">
            <div class="header-content">
                <el-image :src="bookIconUrl" class="header-icon" />
                <h1>知识库</h1>
            </div>
        </div>

        <div class="content">
            <section class="recommend-section">
                <h2 class="section-title">推荐阅读</h2>

                <div class="recommend-list">
                    <div
                        v-for="article in recommendList"
                        :key="article.id"
                        class="recommend-item"
                        @click="goArticleDetail(article.id)"
                    >
                        <h3>{{ article.title }}</h3>
                        <p class="read-count">
                            <el-icon><Histogram></Histogram></el-icon>
                            阅读量 {{ article.readCount }}
                        </p>
                    </div>
                </div>
            </section>

            <section class="article-list">
                <div
                    v-for="article in articleList"
                    :key="article.id"
                    class="article-item"
                    @click="goArticleDetail(article.id)"
                >
                    <el-image
                        :src="getCoverImage(article.coverImage)"
                        class="article-cover"
                        fit="cover"
                    />

                    <div class="article-info">
                        <div class="article-title">
                            <h3>{{ article.title }}</h3>
                            <el-tag type="primary">
                                {{ article.categoryName }}
                            </el-tag>
                        </div>

                        <div class="article-meta">
                           <span class="meta-item">
                               <el-icon><Avatar /></el-icon>
                               {{ article.authorName }}
                           </span>

                            <span class="meta-item">
                               <el-icon><List /></el-icon>
                               {{ article.publishedAt }}
                           </span>
                        </div>

                        <div class="article-meta">
                           <span class="meta-item">
                               <el-icon><Platform /></el-icon>
                               阅读量 {{ article.readCount }}
                           </span>
                        </div>
                    </div>
                </div>
            </section>
        </div>

        <div class="pagination-wrapper">
            <el-pagination
                layout="prev, pager, next"
                :total="totalArticles"
                :page-size="pageSize"
                :current-page="currentPage"
                @current-change="handlePageChange"
            />
        </div>
    </div>
</template>

<script setup lang="ts">
import {Avatar, Histogram, List, Platform} from "@element-plus/icons-vue";
import {getKnowledgeArticlePage, type KnowledgeArticle} from "@/api/knowledge.ts";
import {onMounted, ref} from "vue";
import { useRouter } from "vue-router";

const router = useRouter();
const bookIconUrl = new URL("@/assets/images/图书.png", import.meta.url).href;
const recommendList = ref<KnowledgeArticle[]>([]);
const articleList = ref<KnowledgeArticle[]>([]);

const defaultCoverUrl = new URL("@/assets/images/心理科普.png", import.meta.url).href;

const getCoverImage = (coverImage?: string) => {
    return coverImage || defaultCoverUrl;
};

const currentPage = ref(1);
const pageSize = 10;
const totalArticles = ref(0);

const loadArticlePage = async () => {
    const response = await getKnowledgeArticlePage(currentPage.value, pageSize, "publishedAt");
    articleList.value = response.records;
    totalArticles.value = response.total;
}

const handlePageChange = async (page: number) => {
    currentPage.value = page;
    await loadArticlePage();
};

const goArticleDetail = (id: string)=>{
    router.push(`/knowledge/article/${id}`);
}

onMounted(async () => {
    const recommendResponse = await getKnowledgeArticlePage(1, 5, "readCount");
    recommendList.value = recommendResponse.records;

    await loadArticlePage();
});
</script>

<style scoped lang="scss">
.knowledge-container {
    min-height: 100%;
    padding: 30px clamp(20px, 5vw, 60px) 50px;
    box-sizing: border-box;
    background-color: #fafafa;
}

.header {
    max-width: 1140px;
    margin: 0 auto 24px;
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
        letter-spacing: 0.5px;
    }
}

.header-icon {
    width: 60px;
    height: 60px;
}

.content {
    max-width: 1140px;
    margin: 0 auto;
    display: flex;
    align-items: flex-start;
    gap: 24px;
}

.recommend-section {
    width: 270px;
    padding: 20px;
    box-sizing: border-box;
    background: #fff;
    border: 1px solid #edf1f2;
    border-radius: 16px;
    box-shadow: 0 0 18px rgba(128, 128, 128, 0.08);
}

.section-title {
    margin: 0 0 16px;
    padding-left: 10px;
    border-left: 4px solid #74c4b7;
    font-size: 15px;
    line-height: 1;
    color: #354c55;
}

.recommend-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.recommend-item {
    padding: 10px 12px;
    background: #fbfdfd;
    border: 1px solid #edf1f3;
    border-radius: 10px;
    cursor: pointer;

    h3 {
        margin: 0 0 6px;
        font-size: 13px;
        font-weight: 500;
        line-height: 1.5;
        color: #53656a;
    }

    &:hover {
        background: #e6f5f2;
        border-color: #74c4b7;
    }
}

.read-count {
    margin: 0;
    font-size: 12px;
    color: #9aa9ad;
    display: flex;
    align-items: center;
    gap: 5px;
}

.article-list {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.article-item {
    display: flex;
    gap: 20px;
    padding: 18px 20px;
    box-sizing: border-box;
    background: #fff;
    border: 1px solid #edf1f2;
    border-radius: 16px;
    box-shadow: 0 0 18px rgba(128, 128, 128, 0.08);
    cursor: pointer;

    &:hover {
        background: #eeeeee;
    }
}

.article-cover {
    width: 170px;
    height: 115px;
    flex-shrink: 0;
    border-radius: 10px;
    overflow: hidden;
}

.article-info {
    flex: 1;
    min-width: 0;
}

.article-title {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;

    h3 {
        margin: 0;
        font-size: 16px;
        color: #354c55;
    }
}

.article-meta {
    display: flex;
    gap: 16px;
    margin-top: 24px;
    font-size: 14px;
    color: #aaaaaa;
}

.meta-item {
    display: inline-flex;
    align-items: center;
    gap: 6px;
}

.pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 30px;

    :deep(.el-pager li.is-active) {
        background-color: #74c4b7;
        color: white;
        border-radius: 4px;
    }
}
</style>