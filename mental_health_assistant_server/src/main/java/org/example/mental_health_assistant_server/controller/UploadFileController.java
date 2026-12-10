package org.example.mental_health_assistant_server.controller;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.example.mental_health_assistant_server.DTO.response.UploadFileResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.UploadFileService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/file")
public class UploadFileController {
    @Resource
    private UploadFileService uploadFileService;

    @PostMapping("/upload")
    public ReturnResult<UploadFileResponseDTO> uploadCover(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult result = JwtTokenUtil.verifyToken(token);
        if (!result.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }
        if (!UserType.ADMIN.getCode().equals(result.userType())) {
            throw new BusinessException("无权上传封面！");
        }

        String filePath = uploadFileService.uploadCover(file);
        return ReturnResult.success(UploadFileResponseDTO
                .builder()
                .filePath(filePath)
                .build()
        );
    }
}
