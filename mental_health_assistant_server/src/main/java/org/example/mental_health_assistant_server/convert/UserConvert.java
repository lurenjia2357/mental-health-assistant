package org.example.mental_health_assistant_server.convert;

import org.example.mental_health_assistant_server.DTO.command.UserRegisterCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.UserResponseDTO;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.enums.UserStatus;

import java.time.LocalDateTime;

public class UserConvert {
    private static String getGenderDisplayName(Integer gender) {
        if (gender == null) {
            return "未知";
        }

        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";

            default -> "未知";
        };
    }

    public static UserResponseDTO.UserInfo entityToUserInfo(User user) {
        return UserResponseDTO.UserInfo
                .builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .gender(user.getGender())
                .genderDescription(getGenderDisplayName(user.getGender()))
                .birthday(user.getBirthday())
                .userType(user.getUserType())
                .userTypeDescription(user.getUserTypeDisplayName())
                .status(user.getStatus())
                .statusDescription(user.getUserStatusDisplayName())
                .displayUsername(user.getDisplayName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static UserResponseDTO userInfoToUserResponseDTO(String token, UserResponseDTO.UserInfo userInfo) {
        return UserResponseDTO
                .builder()
                .token(token)
                .userInfo(userInfo)
                .build();
    }

    public static User userRegisterCommandDTOToEntity(UserRegisterCommandDTO userRegisterCommandDTO) {
        return User
                .builder()
                .username(userRegisterCommandDTO.getUsername())
                .email(userRegisterCommandDTO.getEmail())
                .password(userRegisterCommandDTO.getPassword())
                .nickname(userRegisterCommandDTO.getNickname())
                .phone(userRegisterCommandDTO.getPhone())
                .gender(userRegisterCommandDTO.getGender())
                .birthday(userRegisterCommandDTO.getBirthday())
                .userType(userRegisterCommandDTO.getUserType())
                .status(UserStatus.NORMAL.getCode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
