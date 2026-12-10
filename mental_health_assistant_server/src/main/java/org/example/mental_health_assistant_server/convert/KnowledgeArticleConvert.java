package org.example.mental_health_assistant_server.convert;

import org.example.mental_health_assistant_server.DTO.response.KnowledgeArticleResponseDTO;
import org.example.mental_health_assistant_server.entity.KnowledgeArticle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class KnowledgeArticleConvert {
    private static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static KnowledgeArticleResponseDTO entityToArticleResponseDTO(
            KnowledgeArticle article, String categoryName
    ) {
        String tags = article.getTags();
        List<String> tagArray = tags == null
                ? List.of()
                : Arrays
                .stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();

        return KnowledgeArticleResponseDTO
                .builder()
                .id(article.getId())
                .categoryId(article.getCategoryId())
                .categoryName(categoryName)
                .title(article.getTitle())
                .summary(article.getSummary())
                .content(article.getContent())
                .coverImage(article.getCoverImage())
                .tagArray(tagArray)
                .authorName(article.getAuthorName())
                .readCount(article.getReadCount())
                .status(article.getStatus())
                .publishedAt(formatDateTime(article.getPublishedAt()))
                .createdAt(formatDateTime(article.getCreatedAt()))
                .updatedAt(formatDateTime(article.getUpdatedAt()))
                .build();
    }

    private static String formatDateTime(LocalDateTime time) {
        return time == null ? "" : time.format(DATE_TIME_FORMATTER);
    }
}
