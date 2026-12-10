package org.example.mental_health_assistant_server;

import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.mapper.UserMapper;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@SpringBootTest
class MentalHealthAssistantServerApplicationTests {
    @Resource
    private PasswordEncoder passwordEncoder;

    @Test
    void testPasswordEncoder() {
        String password = "123456";
        String encodedPassword1 = passwordEncoder.encode(password);
        String encodedPassword2 = passwordEncoder.encode(password);
        System.out.println(password);
        System.out.println(encodedPassword1);
        System.out.println(encodedPassword2);
        // 比对测试
        boolean match1 = passwordEncoder.matches(password, encodedPassword1);
        boolean match2 = passwordEncoder.matches(password, encodedPassword2);
        boolean matchWrong = passwordEncoder.matches("wrongPassword", encodedPassword1);

        System.out.println("第 1 次比对结果: " + match1);
        System.out.println("第 2 次比对结果: " + match2);
        System.out.println("错误密码比对结果: " + matchWrong);
    }

    @Test
    void testJwtToken() {
        String username = "doctor_zhang";

        // 1. 生成 Token（发牌）
        String token = JwtTokenUtil.generateToken(1L, username, 1);

        System.out.println("=== JWT 令牌实验 ===");
        System.out.println("用户身份: " + username);
        System.out.println("生成的 Token: " + token);

        // 2. 校验与解析 Token（验牌）
        JwtTokenUtil.TokenVerificationResult result =
                JwtTokenUtil.verifyToken(token);

        System.out.println("Token 是否合法: " + result.valid());
        System.out.println("解析出的用户名: " + result.userName());
    }
}
