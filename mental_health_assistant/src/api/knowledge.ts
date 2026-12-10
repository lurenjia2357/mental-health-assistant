import service from "@/utils/interceptors";

export interface KnowledgeArticle {
    id: string;
    title: string;
    readCount: number;
    categoryId: number;
    categoryName: string;
    summary: string;
    content: string;
    coverImage: string;
    tagArray: string[];
    authorName: string;
    status: number;
    publishedAt: string;
    createdAt: string;
    updatedAt: string;
}

export interface KnowledgeArticlePage {
    records: KnowledgeArticle[];
    total: number;
    size: number;
    current: number;
    pages: number;
}

export function getKnowledgeArticlePage(
    currentPage: number, size: number, sortBy: string,
    title?: string, categoryId?: number, status?: number
) {
    return service.get<any, KnowledgeArticlePage>("/knowledge/article/page", {
        params: { currentPage, size, sortBy, title, categoryId, status }
    });
}

export function getKnowledgeArticleDetailById(id: string) {
    return service.get<any, KnowledgeArticle>(
        `/knowledge/article/${id}`
    );
}

export interface KnowledgeCategory {
    id: number;
    categoryName: string;
}

export function getKnowledgeCategoryList() {
    return service.get<any, KnowledgeCategory[]>(
        "/knowledge/category/list"
    );
}

export function changeKnowledgeArticleStatus(id: string, status: number) {
    return service.put<any, string>(`/knowledge/article/${id}/status`, null, {
        params: { status }
    });
}

export function deleteKnowledgeArticleById(id: string) {
    return service.delete<any, string>(`/knowledge/article/${id}`);
}

export interface UploadFileResponse {
    filePath: string;
}

export function uploadCoverImage(file: File) {
    const formData = new FormData();
    formData.append("file", file);
    return service.post<any, UploadFileResponse>("/file/upload", formData);
}

export interface KnowledgeArticleCreateCommand {
    title: string;
    categoryId: number;
    summary?: string;
    coverImage?: string;
    tags?: string;
    content: string;
}

export function createKnowledgeArticle(data: KnowledgeArticleCreateCommand) {
    return service.post<any, string>("/knowledge/article", data);
}

export function updateKnowledgeArticle(id: string, data: KnowledgeArticleCreateCommand) {
    return service.put<any, string>(`/knowledge/article/${id}`, data);
}