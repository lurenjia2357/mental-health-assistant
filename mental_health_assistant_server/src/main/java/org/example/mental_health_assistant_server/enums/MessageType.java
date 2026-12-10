package org.example.mental_health_assistant_server.enums;

import lombok.Getter;

@Getter
public enum MessageType {
    TEXT(1, "文本");

    private final Integer code;
    private final String description;

    MessageType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static MessageType getMessageTypeFromCode(Integer code) {
        if (code == null) {
            return TEXT;
        }

        for (MessageType messageType : MessageType.values()) {
            if (messageType.getCode().equals(code)) {
                return messageType;
            }
        }

        return TEXT;
    }
}
