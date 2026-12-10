package org.example.mental_health_assistant_server.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserLoginCommandDTO {
    @NotBlank(message = "用户名或邮箱不能为空！")
    @Size(min = 1, max = 50, message = "用户名长度应在1到50个字符之间！")
    private String username;

    @NotBlank(message = "密码不能为空！")
    @Size(min = 6, max = 50, message = "密码长度必须在6-50个字符之间！")
    private String password;
}
