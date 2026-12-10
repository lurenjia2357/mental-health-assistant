package org.example.mental_health_assistant_server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.mental_health_assistant_server.DTO.command.EmotionDiaryCreateCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.EmotionDiaryAdminResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.EmotionDiaryService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emotion-diary")
public class EmotionDiaryController {
    @Resource
    private EmotionDiaryService emotionDiaryService;

    @PostMapping("/submit")
    public ReturnResult<String> submitEmotionDiary(
            @Valid @RequestBody EmotionDiaryCreateCommandDTO emotionDiaryCreateCommandDTO,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);

        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        boolean isSaved = emotionDiaryService.saveEmotionDiary(tokenVerificationResult.userId(), emotionDiaryCreateCommandDTO);

        if (!isSaved) {
            throw new BusinessException("日记提交失败，请稍后重试！");
        }

        return ReturnResult.success("提交成功");
    }

    @GetMapping("/admin/page")
    public ReturnResult<Page<EmotionDiaryAdminResponseDTO>> getAdminEmotionDiaryPage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer minMoodScore,
            @RequestParam(required = false) Integer maxMoodScore,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult result = JwtTokenUtil.verifyToken(token);

        if (!result.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(result.userType())) {
            throw new BusinessException("无权访问管理员接口！");
        }

        Page<EmotionDiaryAdminResponseDTO> page
                = emotionDiaryService
                .getAdminEmotionDiaryPage(currentPage, size, userId, minMoodScore, maxMoodScore);

        return ReturnResult.success(page);
    }

    @DeleteMapping("/admin/{id}")
    public ReturnResult<String> deleteEmotionDiary(
            @PathVariable Long id,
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

        boolean deleted = emotionDiaryService.deleteDiary(id);

        if (!deleted) {
            throw new BusinessException("删除失败或记录不存在！");
        }

        return ReturnResult.success("删除成功");
    }
}
