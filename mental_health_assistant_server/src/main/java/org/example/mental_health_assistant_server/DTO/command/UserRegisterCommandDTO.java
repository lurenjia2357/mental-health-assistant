package org.example.mental_health_assistant_server.DTO.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserRegisterCommandDTO {
    @NotBlank(message = "用户名邮箱不能为空！")
    @Size(min = 1, max = 50, message = "用户名长度应在1到50个字符之间！")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能由字母、数字、下划线组成！")
    private String username;

    @Size(min = 1, max = 50, message = "昵称长度应在1到50个字符之间！")
    private String nickname;

    @NotBlank(message = "邮箱不能为空！")
    @Email(message = "邮箱格式不正确！")
    @Size(max = 100, message = "邮箱长度不能超过100个字符！")
    private String email;

    @NotBlank(message = "密码不能为空！")
    @Size(min = 6, max = 50, message = "密码长度必须在6到50个字符之间！")
    private String password;

    @NotBlank(message = "确认密码不能为空！")
    @Size(min = 6, max = 50, message = "确认密码长度必须在6到50个字符之间！")
    private String confirmPassword;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确！")
    private String phone;

    private Integer gender = 0;
    private Integer userType = 1;

    private LocalDate birthday;
}
