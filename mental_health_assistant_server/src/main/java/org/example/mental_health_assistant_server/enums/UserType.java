package org.example.mental_health_assistant_server.enums;

import lombok.Getter;

@Getter
public enum UserType {
    USER(1, "普通用户"),
    ADMIN(2, "管理员");

    private final Integer code;
    private final String description;

    UserType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static UserType getUserTypeFromCode(Integer code) {
        if (code == null) {
            return USER;
        }

        for (UserType userType : UserType.values()) {
            if (userType.getCode().equals(code)) {
                return userType;
            }
        }

        return USER;
    }

    public static boolean checkUserType(Integer code) {
        if (code == null) {
            return false;
        }

        for (UserType userType : UserType.values()) {
            if (userType.getCode().equals(code)) {
                return true;
            }
        }

        return false;
    }
}
