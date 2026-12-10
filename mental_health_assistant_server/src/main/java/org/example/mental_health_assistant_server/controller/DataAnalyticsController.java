package org.example.mental_health_assistant_server.controller;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.example.mental_health_assistant_server.DTO.response.DataAnalyticsResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.service.DataAnalyticsService;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-analytics")
public class DataAnalyticsController {
    @Resource
    private DataAnalyticsService dataAnalyticsService;

    @GetMapping("/overview")
    public ReturnResult<DataAnalyticsResponseDTO> getOverview(HttpServletRequest request) {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        JwtTokenUtil.TokenVerificationResult tokenVerificationResult = JwtTokenUtil.verifyToken(token);
        if (!tokenVerificationResult.valid()) {
            throw new BusinessException("用户未登录或 token 不合法！");
        }

        if (!UserType.ADMIN.getCode().equals(tokenVerificationResult.userType())) {
            throw new BusinessException("无权访问管理员接口！");
        }

        return ReturnResult.success(dataAnalyticsService.getAnalyticsOverview());
    }
}
