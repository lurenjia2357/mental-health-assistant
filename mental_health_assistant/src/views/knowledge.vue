<!--suppress SpellCheckingInspection -->
<template>
    <el-container class="knowledge-container" direction="vertical">
        <PageHead title="知识文章">
            <template #buttons>
                <el-button type="primary" @click="dialogVisible = true">新增</el-button>
            </template>
        </PageHead>

        <TableSearch
            :formItem="formItem"
            @search="submitSearchRequest"
        ></TableSearch>

        <el-table class="knowledge-table" :data="articleList">
            <el-table-column label="文章标题" width="400px" fixed="left">
                <template #default="{ row }">
                    <div class="knowledge-cell">
                        <el-icon>
                            <Timer/>
                        </el-icon>
                        <span>{{ row.title }}</span>
                    </div>
                </template>
            </el-table-column>

            <el-table-column label="分类" width="200px">
                <template #default="{ row }">
                    <div class="knowledge-cell">
                        <el-icon>
                            <Timer/>
                        </el-icon>
                        <span>{{ row.categoryName }}</span>
                    </div>
                </template>
            </el-table-column>

            <el-table-column prop="authorName" label="作者" width="135"/>
            <el-table-column prop="readCount" label="阅读量" width="135"/>
            <el-table-column prop="publishedAt" label="发布时间" width="200"/>

            <el-table-column label="操作">
                <template #default="scoped">
                    <el-button
                        text
                        type="primary"
                        class="action"
                        @click="editArticle(scoped.row.id)"
                    >编辑</el-button>

                    <el-button
                        v-if="scoped.row.status === 0 || scoped.row.status === 2"
                        text
                        type="success"
                        class="action"
                        @click="changeStatus(scoped.row.id, 1)"
                    >发布</el-button>

                    <el-button
                        v-if="scoped.row.status === 1"
                        text
                        type="warning"
                        class="action"
                        @click="changeStatus(scoped.row.id, 2)"
                    >下线</el-button>

                    <el-button
                        text
                        type="danger"
                        class="action"
                        @click="deleteArticle(scoped.row.id, scoped.row.title)"
                    >删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-pagination
            :current-page="pagination.currentPage"
            :page-size="pagination.size"
            :total="pagination.total"
            layout="prev, pager, next"
            @current-change="switchArticlePage"
            class="knowledge-pagination"
        ></el-pagination>

        <el-dialog
            v-model="dialogVisible"
            :title="editingArticleId ? '编辑文章' : '新增文章'"
            width="700px"
            @closed="resetArticleForm"
        >
            <el-form
                label-width="90px"
                :model="articleForm"
                :rules="articleRules"
                ref="articleFormRef"
            >
                <el-form-item label="文章标题" prop="title">
                    <el-input
                        v-model="articleForm.title"
                        placeholder="请输入文章标题"
                        maxlength="200"
                        show-word-limit
                    />
                </el-form-item>

                <el-form-item label="所属分类" prop="categoryId">
                    <el-select v-model="articleForm.categoryId" placeholder="请选择分类">
                        <el-option
                            v-for="option in formItem[1].options"
                            :key="option.value"
                            :label="option.label"
                            :value="option.value"
                        ></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="文章摘要">
                    <el-input
                        type="textarea"
                        maxlength="1000"
                        show-word-limit
                        :rows="4"
                        placeholder="请输入文案摘要"
                        v-model="articleForm.summary"
                    />
                </el-form-item>

                <el-form-item label="标签">
                    <el-select
                        multiple
                        filterable
                        allow-create
                        placeholder="请输入标签"
                        v-model="articleForm.tagArray"
                    >
                        <el-option
                            v-for="tag in commonTags"
                            :key="tag"
                            :label="tag"
                            :value="tag"
                        ></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="封面图片">
                    <el-upload :http-request="uploadArticleCover" accept="image/*" :show-file-list="false">
                        <img
                            v-if="articleForm.coverImage"
                            :src="articleForm.coverImage"
                            class="cover-image"
                            alt="封面图片"
                        />

                        <div v-else class="cover-placeholder">点击上传封面</div>
                    </el-upload>
                </el-form-item>

                <el-form-item label="文章内容" prop="content">
                    <div v-if="editor" class="editor-container">
                        <button
                            type="button"
                            aria-label="加粗"
                            @click="editor.chain().focus().toggleBold().run()"
                        ><strong>B</strong></button>

                        <button
                            type="button"
                            aria-label="斜体"
                            @click="editor.chain().focus().toggleItalic().run()"
                        ><em>I</em></button>

                        <button
                            type="button"
                            aria-label="无序列表"
                            @click="editor.chain().focus().toggleBulletList().run()"
                        >
                            <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                                <circle cx="4" cy="6" r="1"/>
                                <circle cx="4" cy="12" r="1"/>
                                <circle cx="4" cy="18" r="1"/>
                                <path d="M9 6h12M9 12h12M9 18h12" fill="none" stroke="currentColor" stroke-width="2"/>
                            </svg>
                        </button>

                        <button
                            type="button"
                            aria-label="有序列表"
                            @click="editor.chain().focus().toggleOrderedList().run()"
                        >
                            <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                                <text x="2" y="7" font-size="6" font-weight="bold">1.</text>
                                <text x="2" y="13" font-size="6" font-weight="bold">2.</text>
                                <text x="2" y="19.5" font-size="6" font-weight="bold">3.</text>
                                <path d="M10 6h12M10 12h12M10 18h12" fill="none" stroke="currentColor" stroke-width="2"/>
                            </svg>
                        </button>

                        <select aria-label="字体" @change="setFontFamily">
                            <option value="">默认字体</option>
                            <option value="Arial">Arial</option>
                            <option value="SimSun">宋体</option>
                            <option value="Microsoft YaHei">微软雅黑</option>
                        </select>

                        <select aria-label="字号" @change="setFontSize">
                            <option value="">默认字号</option>
                            <option value="14px">14</option>
                            <option value="16px">16</option>
                            <option value="18px">18</option>
                            <option value="24px">24</option>
                        </select>

                        <select aria-label="行高" @change="setLineHeight">
                            <option value="">默认行高</option>
                            <option value="1">1</option>
                            <option value="1.5">1.5</option>
                            <option value="2">2</option>
                            <option value="2.5">2.5</option>
                            <option value="3">3</option>
                        </select>

                        <el-upload :http-request="insertImage" accept="image/*" :show-file-list="false" style="margin-left: 12px;">
                            <button type="button" aria-label="插入图片">
                                <el-icon size="medium"><Picture/></el-icon>
                            </button>
                        </el-upload>

                        <EditorContent :editor="editor" class="editor-content"/>
                    </div>
                </el-form-item>
            </el-form>

            <template #footer>
                <el-button type="primary" @click="submitArticle">{{ editingArticleId ? "保存修改" : "创建文章" }}</el-button>
            </template>
        </el-dialog>
    </el-container>
</template>

<script setup lang="ts">
import PageHead from "@/components/PageHead.vue";
import TableSearch from "@/components/TableSearch.vue";
import {onMounted, reactive, ref} from "vue";
import {
    changeKnowledgeArticleStatus, createKnowledgeArticle, deleteKnowledgeArticleById, getKnowledgeArticleDetailById,
    getKnowledgeArticlePage,
    getKnowledgeCategoryList,
    type KnowledgeArticle,
    type KnowledgeCategory, updateKnowledgeArticle, uploadCoverImage
} from "@/api/knowledge.ts";
import {Picture, Timer} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox, type FormInstance, type UploadRequestOptions} from "element-plus";
import {EditorContent, useEditor} from "@tiptap/vue-3";
import StarterKit from "@tiptap/starter-kit";
import Placeholder from "@tiptap/extension-placeholder";
import {TextStyleKit} from "@tiptap/extension-text-style";
import {Image} from "@tiptap/extension-image";

const formItem = [
    {prop: "title", component: "el-input", label: "文章标题", placeholder: "请输入文章标题"},
    {prop: "categoryId", component: "el-select", label: "文章分类", placeholder: "请选择文章分类"},
    {
        prop: "status", component: "el-select", label: "文章状态", placeholder: "请选择文章状态", options: [
            {label: "已发布", value: 1},
            {label: "已下线", value: 2}
        ]
    }
]

const pagination = reactive({
    currentPage: 1,
    size: 10,
    total: 0
})

const searchForm = ref<Record<string, string | number>>({});

const submitSearchRequest = async (formData: Record<string, string | number>) => {
    searchForm.value = {...formData};
    pagination.currentPage = 1;
    await loadArticlePage();
}

const articleList = ref<KnowledgeArticle[]>([]);
const loadArticlePage = async () => {
    const result = await getKnowledgeArticlePage(
        pagination.currentPage,
        pagination.size,
        "updatedAt",
        searchForm.value.title as string | undefined,
        searchForm.value.categoryId as number | undefined,
        searchForm.value.status as number | undefined
    );

    articleList.value = result.records;
    pagination.total = result.total;
};

const changeStatus = async (id: string, status: number) => {
    try {
        await changeKnowledgeArticleStatus(id, status);
        await loadArticlePage();
        ElMessage.success("文章状态修改成功");
    } catch (error) {
        console.error("文章状态修改失败：", error);
    }
}

const deleteArticle = async (id: string, title: string) => {
    try {
        await ElMessageBox.confirm(`确认删除文章《${title}》吗？`, "确认删除", {
            confirmButtonText: "确认",
            cancelButtonText: "取消",
            type: "error",
        });
    } catch {
        return;
    }
    await deleteKnowledgeArticleById(id);
    await loadArticlePage();
    ElMessage.success("文章删除成功");
};

const switchArticlePage = async (page: number) => {
    pagination.currentPage = page;
    await loadArticlePage();
}

const articleForm = reactive({
    title: "",
    categoryId: null as number | null,
    summary: "",
    tagArray: [] as string[],
    coverImage: "",
    content: ""
});

const articleRules = {
    title: [{ required: true, message: "请输入文章标题", trigger: "blur" }],
    categoryId: [{ required: true, message: "请选择分类", trigger: "change" }],
    content: [{ required: true, message: "请输入文章内容", trigger: "blur" }]
};

const articleFormRef = ref<FormInstance>();
const editingArticleId = ref<string | null>(null);

const editArticle = async (id: string) => {
    const article = await getKnowledgeArticleDetailById(id);
    editingArticleId.value = id;
    articleForm.title = article.title;
    articleForm.categoryId = article.categoryId;
    articleForm.summary = article.summary;
    articleForm.tagArray = article.tagArray;
    articleForm.coverImage = article.coverImage;
    editor.value?.commands.setContent(article.content);
    dialogVisible.value = true;
};

const submitArticle = async ()=>{
    try {
        await articleFormRef.value?.validate();
        const payload = {
            title: articleForm.title,
            categoryId: articleForm.categoryId as number,
            summary: articleForm.summary,
            coverImage: articleForm.coverImage,
            tags: articleForm.tagArray.join(","),
            content: editor.value?.getHTML() ?? "",
        };
        const result = editingArticleId.value
            ? await updateKnowledgeArticle(editingArticleId.value, payload)
            : await createKnowledgeArticle(payload);

        dialogVisible.value = false;
        await loadArticlePage();
        ElMessage.success(result);
    } catch {
        return;
    }
}

const resetArticleForm = () => {
    articleForm.title = "";
    articleForm.categoryId = null;
    articleForm.summary = "";
    articleForm.tagArray = [];
    articleForm.coverImage = "";
    articleForm.content = "";
    editor.value?.commands.clearContent();
    editingArticleId.value = null;
};

const commonTags = [
    "精神内耗", "高敏感人格", "低电量模式", "情绪感冒", "心理亚健康",
    "焦虑自助指南", "抑郁情绪识别", "强迫思维", "双向情感障碍科普",
    "正念饮食", "身体扫描", "瑜伽疗愈", "五感安抚法"
];

const dialogVisible = ref(false);

const uploadArticleCover = async (options: UploadRequestOptions) => {
    const file = options.file;
    const result = await uploadCoverImage(file);
    articleForm.coverImage = result.filePath;
    ElMessage.success("上传封面成功");
};

const editor = useEditor({
    extensions: [
        StarterKit,
        Placeholder.configure({placeholder: "请输入文章内容..."}),
        TextStyleKit,
        Image
    ],
    content: "",
    onUpdate: ({editor}) => {
        articleForm.content = editor.getHTML();
    }
});

const setFontFamily = (event: Event) => {
    const select = event.target as HTMLSelectElement;
    editor.value?.chain().focus().setFontFamily(select.value).run();
};

const setFontSize = (event: Event) => {
    const select = event.target as HTMLSelectElement;
    editor.value?.chain().focus().setFontSize(select.value).run();
};

const setLineHeight = (event: Event) => {
    const select = event.target as HTMLSelectElement;
    editor.value?.chain().focus().setLineHeight(select.value).run();
};

const insertImage = async (options: UploadRequestOptions) => {
    const result = await uploadCoverImage(options.file);
    editor.value?.chain().focus().setImage({ src: result.filePath }).run();
};

onMounted(async () => {
    const categories = await getKnowledgeCategoryList();

    formItem[1].options = categories.map((category: KnowledgeCategory) => ({
        label: category.categoryName,
        value: category.id
    }));

    await loadArticlePage();
});
</script>

<style scoped lang="scss">
.knowledge-container {
    background-color: white;
    width: 100%;
    height: 100%;
    padding-inline: 24px;
    overflow-y: auto;
    font-family: "微软雅黑", serif, sans-serif;
}

.knowledge-table {
    width: 100%;
    margin-top: 24px;
    flex-shrink: 0;
}

.knowledge-cell {
    display: flex;
    align-items: center;
    gap: 10px;
}

.action {
    padding: 0;
    height: auto;
    margin-right: 24px;
}

.cover-placeholder {
    width: 270px;
    height: 160px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #888;
    background-color: #eee;
    cursor: pointer;
}

.cover-image {
    width: 270px;
    height: 160px;
    display: block;
    object-fit: cover;
}

.knowledge-pagination {
    margin: 15px 0;
    justify-content: center;
}

.editor-container {
    width: 100%;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;
    display: flex;
    flex-wrap: wrap;
    align-items: center;

    button {
        padding: 8px 12px;
        border: 0;
        cursor: pointer;
        height: 50px;
        display: inline-flex;
        align-items: center;
        vertical-align: top;
        box-sizing: border-box;
        background-color: white;
    }

    select {
        height: 50px;
        vertical-align: top;
        box-sizing: border-box;
        border: none;
        margin-left: 16px;
        appearance: none;
        width: auto;
    }

    select:focus {
        outline: none;
        box-shadow: none;
    }

    :deep(.el-upload) {
        display: inline-flex;
        vertical-align: top;
    }
}

.editor-content {
    flex-basis: 100%;
}

:deep(.tiptap) {
    border: 0;
    border-top: 1px solid #dcdfe6;
    min-height: 200px;
    width: 100%;
    padding: 12px;
    box-sizing: border-box;
}

:deep(.tiptap:focus) {
    outline: none;
}

:deep(.tiptap p:first-child) {
    margin-block-start: 0;
}
</style>