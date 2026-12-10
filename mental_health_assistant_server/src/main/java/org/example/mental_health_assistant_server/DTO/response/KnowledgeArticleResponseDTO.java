package org.example.mental_health_assistant_server.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeArticleResponseDTO {
    private String id;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private List<String> tagArray;
    private String authorName;
    private Integer readCount;
    private Integer status;
    private String publishedAt;
    private String createdAt;
    private String updatedAt;
}
