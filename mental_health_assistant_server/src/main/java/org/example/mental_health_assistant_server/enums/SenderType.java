package org.example.mental_health_assistant_server.enums;

import lombok.Getter;

@Getter
public enum SenderType {
    USER(1, "用户"),
    AI_ASSISTANT(2, "AI助手");

    private final Integer code;
    private final String description;

    SenderType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static SenderType getSenderTypeFromCode(Integer code) {
        if (code == null) {
            return USER;
        }

        for (SenderType senderType : SenderType.values()) {
            if (senderType.getCode().equals(code)) {
                return senderType;
            }
        }

        return USER;
    }
}
