package org.example.mental_health_assistant_server.enums;

import lombok.Getter;

@Getter
public enum UserStatus {
    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final Integer code;
    private final String description;

    UserStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static UserStatus getUserStatusFromCode(Integer code) {
        if (code == null) {
            return DISABLED;
        }

        for (UserStatus status : UserStatus.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }

        return DISABLED;
    }
}
