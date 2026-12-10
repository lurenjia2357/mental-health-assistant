package org.example.mental_health_assistant_server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.mental_health_assistant_server.enums.UserStatus;
import org.example.mental_health_assistant_server.enums.UserType;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    @Size(min = 1, max = 50, message = "用户名长度应在1到50个字符之间！")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能由字母、数字、下划线组成！")
    private String username;

    @NotBlank(message = "邮箱不能为空！")
    @Email(message = "邮箱格式不正确！")
    @Size(max = 100, message = "邮箱长度不超过100个字符！")
    private String email;

    @NotBlank(message = "密码不能为空！")
    @Size(min = 6, max = 50, message = "密码长度应该在6-50个字符之间！")
    private String password;

    @Size(max = 50, message = "昵称长度不能超过50个字符！")
    private String nickname;

    @Size(max = 255, message = "头像地址长度不能超过255个字符！")
    private String avatar;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确！")
    private String phone;

    private Integer gender;

    private LocalDate birthday;

    @TableField("user_type")
    private Integer userType;

    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    public String getDisplayName() {
        return (nickname != null && !nickname.trim().isEmpty()) ? nickname : username;
    }

    public String getUserTypeDisplayName() {
        return UserType.getUserTypeFromCode(userType).getDescription();
    }

    public String getUserStatusDisplayName() {
        return UserStatus.getUserStatusFromCode(status).getDescription();
    }
}
