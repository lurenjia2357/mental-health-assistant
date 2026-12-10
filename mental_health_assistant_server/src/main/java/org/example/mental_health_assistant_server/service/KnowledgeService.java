package org.example.mental_health_assistant_server.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.KnowledgeArticleCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.KnowledgeArticleResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.KnowledgeCategoryResponseDTO;
import org.example.mental_health_assistant_server.convert.KnowledgeArticleConvert;
import org.example.mental_health_assistant_server.entity.KnowledgeArticle;
import org.example.mental_health_assistant_server.entity.KnowledgeCategory;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.mapper.KnowledgeArticleMapper;
import org.example.mental_health_assistant_server.mapper.KnowledgeCategoryMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgeService {
    @Resource
    private KnowledgeArticleMapper knowledgeArticleMapper;

    @Resource
    private KnowledgeCategoryMapper knowledgeCategoryMapper;

    public Page<KnowledgeArticleResponseDTO> getArticlePage(
            Integer currentPage,
            Integer size,
            String title,
            Long categoryId,
            Integer status,
            String sortBy,
            boolean isUser
    ) {
        int pageNumber = currentPage != null && currentPage > 0 ? currentPage : 1;
        int pageSize = size != null && size > 0 ? size : 10;

        LambdaQueryWrapper<KnowledgeArticle> queryWrapper = new LambdaQueryWrapper<>();

        if (isUser) {
            queryWrapper.eq(KnowledgeArticle::getStatus, 1);
        } else if (status != null) {
            queryWrapper.eq(KnowledgeArticle::getStatus, status);
        }

        if (title != null && !title.isBlank()) {
            queryWrapper.like(KnowledgeArticle::getTitle, title.trim());
        }

        if (categoryId != null) {
            queryWrapper.eq(KnowledgeArticle::getCategoryId, categoryId);
        }

        if (isUser && "readCount".equals(sortBy)) {
            queryWrapper.orderByDesc(KnowledgeArticle::getReadCount);
        } else if (isUser) {
            queryWrapper.orderByDesc(KnowledgeArticle::getPublishedAt);
        } else {
            queryWrapper.orderByDesc(KnowledgeArticle::getUpdatedAt);
        }

        Page<KnowledgeArticle> articlePage = knowledgeArticleMapper.selectPage(
                new Page<>(pageNumber, pageSize),
                queryWrapper
        );

        Map<Long, String> categoryNameMap = knowledgeCategoryMapper
                .selectList(null)
                .stream()
                .collect(Collectors.toMap(
                        KnowledgeCategory::getId,
                        KnowledgeCategory::getCategoryName
                ));

        List<KnowledgeArticleResponseDTO> articleDTOList = articlePage.getRecords()
                .stream()
                .map(article -> KnowledgeArticleConvert.entityToArticleResponseDTO(
                        article,
                        categoryNameMap.getOrDefault(article.getCategoryId(), "未知分类")
                ))
                .toList();

        Page<KnowledgeArticleResponseDTO> resultPage = new Page<>(
                articlePage.getCurrent(),
                articlePage.getSize(),
                articlePage.getTotal()
        );

        resultPage.setRecords(articleDTOList);

        return resultPage;
    }

    public KnowledgeArticleResponseDTO getArticleDetailById(String id, boolean isAdministrator) {
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);

        if (
                article == null ||
                (!isAdministrator && !Integer.valueOf(1).equals(article.getStatus()))
        ) {
            throw new BusinessException("文章不存在或未发布");
        }

        article.setReadCount(article.getReadCount() + 1);
        knowledgeArticleMapper.updateById(article);
        KnowledgeCategory category = knowledgeCategoryMapper.selectById(article.getCategoryId());
        String categoryName = category == null
                ? "未知分类"
                : category.getCategoryName();

        KnowledgeArticleResponseDTO knowledgeArticleResponseDTO
                = KnowledgeArticleConvert.entityToArticleResponseDTO(article, categoryName);

        return knowledgeArticleResponseDTO;
    }

    public List<KnowledgeCategoryResponseDTO> getKnowledgeCategoryList() {
        LambdaQueryWrapper<KnowledgeCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(KnowledgeCategory::getSortOrder);
        List<KnowledgeCategory> knowledgeCategoryList = knowledgeCategoryMapper.selectList(queryWrapper);

        return knowledgeCategoryList
                .stream()
                .map(knowledgeCategory
                        -> KnowledgeCategoryResponseDTO
                        .builder()
                        .id(knowledgeCategory.getId())
                        .categoryName(knowledgeCategory.getCategoryName())
                        .build()
                )
                .toList();
    }

    public boolean changeKnowledgeArticleStatus(String id, Integer status) {
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);

        if (article == null) {
            throw new BusinessException("文章不存在！");
        }

        LambdaUpdateWrapper<KnowledgeArticle> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper
                .eq(KnowledgeArticle::getId, id)
                .set(KnowledgeArticle::getStatus, status);

        if (Integer.valueOf(1).equals(status)) {
            updateWrapper.set(KnowledgeArticle::getPublishedAt, LocalDateTime.now());
        }

        return knowledgeArticleMapper.update(null, updateWrapper) > 0;
    }

    public boolean deleteKnowledgeArticleById(String id) {
        return knowledgeArticleMapper.deleteById(id) > 0;
    }

    public boolean createKnowledgeArticle(
            KnowledgeArticleCreateCommandDTO createCommandDTO,
            Long authorId,
            String authorName
    ) {
        KnowledgeArticle article = KnowledgeArticle
                .builder()
                .id(IdUtil.fastSimpleUUID())
                .categoryId(createCommandDTO.getCategoryId())
                .title(createCommandDTO.getTitle())
                .summary(createCommandDTO.getSummary())
                .content(createCommandDTO.getContent())
                .coverImage(createCommandDTO.getCoverImage())
                .tags(createCommandDTO.getTags())
                .authorId(authorId)
                .authorName(authorName)
                .status(1)
                .publishedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return knowledgeArticleMapper.insert(article) > 0;
    }

    public boolean updateKnowledgeArticle(String id, KnowledgeArticleCreateCommandDTO updateCommandDTO) {
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);

        if (article == null) {
            throw new BusinessException("文章不存在！");
        }

        article.setTitle(updateCommandDTO.getTitle());
        article.setSummary(updateCommandDTO.getSummary());
        article.setContent(updateCommandDTO.getContent());
        article.setCoverImage(updateCommandDTO.getCoverImage());
        article.setTags(updateCommandDTO.getTags());
        article.setCategoryId(updateCommandDTO.getCategoryId());
        article.setUpdatedAt(LocalDateTime.now());

        return knowledgeArticleMapper.updateById(article) > 0;
    }
}
