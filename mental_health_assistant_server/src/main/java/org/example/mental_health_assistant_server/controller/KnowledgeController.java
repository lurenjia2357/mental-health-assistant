package org.example.mental_health_assistant_server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.mental_health_assistant_server.DTO.command.KnowledgeArticleCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.KnowledgeArticleResponseDTO;
import org.example.mental_health_assistant_server.DTO.response.KnowledgeCategoryResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.KnowledgeService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
    @Resource
    private KnowledgeService knowledgeService;

    @GetMapping("/article/page")
    public ReturnResult<Page<KnowledgeArticleResponseDTO>> getArticlePage(
            @RequestParam(required = false) Integer currentPage,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        boolean isUser = !"updatedAt".equals(sortBy);
        if (!isUser && (!tokenVerificationResult.valid()
                || !UserType.ADMIN.getCode().equals(tokenVerificationResult.userType()))
        ) {
            throw new BusinessException("无权访问管理员接口！");
        }

        Page<KnowledgeArticleResponseDTO> articlePage =
                knowledgeService.getArticlePage(
                        currentPage, size, title, categoryId, status, sortBy, isUser
                );

        return ReturnResult.success(articlePage);
    }

    @GetMapping("/article/{id}")
    public ReturnResult<KnowledgeArticleResponseDTO> getArticleDetail(
            @PathVariable String id,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult
                = JwtTokenUtil.verifyToken(token);
        boolean isAdministrator = tokenVerificationResult.valid()
                && UserType.ADMIN.getCode().equals(tokenVerificationResult.userType());

        KnowledgeArticleResponseDTO article = knowledgeService.getArticleDetailById(id, isAdministrator);

        return ReturnResult.success(article);
    }

    @GetMapping("/category/list")
    public ReturnResult<List<KnowledgeCategoryResponseDTO>>
    getKnowledgeCategoryList() {
        List<KnowledgeCategoryResponseDTO> categoryList = knowledgeService.getKnowledgeCategoryList();

        return ReturnResult.success(categoryList);
    }

    @PutMapping("/article/{id}/status")
    public ReturnResult<String> changeKnowledgeArticleStatus(
            @PathVariable String id,
            @RequestParam Integer status,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(tokenVerificationResult.userType())) {
            throw new BusinessException("无权访问管理员接口！");
        }

        if (!knowledgeService.changeKnowledgeArticleStatus(id, status)) {
            throw new BusinessException("文章状态修改失败！");
        }

        return ReturnResult.success("文章状态修改成功");
    }

    @DeleteMapping("/article/{id}")
    public ReturnResult<String> deleteKnowledgeArticleById(
            @PathVariable String id,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(tokenVerificationResult.userType())) {
            throw new BusinessException("无权访问管理员接口！");
        }

        if (knowledgeService.deleteKnowledgeArticleById(id)) {
            return ReturnResult.success("文章删除成功！");
        }

        return ReturnResult.error("文章删除失败！");
    }

    @PostMapping("/article")
    public ReturnResult<String> createKnowledgeArticle(
            @Valid @RequestBody KnowledgeArticleCreateCommandDTO knowledgeArticleCreateCommandDTO,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);
        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(tokenVerificationResult.userType())) {
            throw new BusinessException("无权创建文章！");
        }

        boolean created = knowledgeService.createKnowledgeArticle(
                knowledgeArticleCreateCommandDTO,
                tokenVerificationResult.userId(),
                tokenVerificationResult.userName()
        );

        if (!created) {
            throw new BusinessException("文章创建失败！");
        }

        return ReturnResult.success("文章创建成功");
    }

    @PutMapping("/article/{id}")
    public ReturnResult<String> updateKnowledgeArticle(
            @PathVariable String id,
            @Valid @RequestBody KnowledgeArticleCreateCommandDTO knowledgeArticleCreateCommandDTO,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(tokenVerificationResult.userType())) {
            throw new BusinessException("无权修改文章！");
        }

        boolean updated = knowledgeService.updateKnowledgeArticle(id, knowledgeArticleCreateCommandDTO);

        if (!updated) {
            throw new BusinessException("文章修改失败！");
        }

        return ReturnResult.success("文章修改成功");
    }
}
