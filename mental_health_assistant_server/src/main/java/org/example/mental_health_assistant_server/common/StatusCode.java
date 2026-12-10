package org.example.mental_health_assistant_server.common;

import lombok.Getter;

@Getter
public enum StatusCode {
    SUCCESS("200", "操作成功"),
    ERROR("-1", "操作失败"),
    UNAUTHORIZED("401", "暂未登录或token已过期"),

    SYSTEM_ERROR("500", "系统错误"),

    PARAM_ERROR("400", "参数错误"),
    PARAM_MISSING("4001", "参数缺失"),
    PARAM_INVALID("4002", "参数格式不正确"),

    ACCOUNT_EXIST("6001", "账户已存在"),
    ACCOUNT_NOT_EXIST("6002", "账户不存在");

    private final String code;
    private final String message;
    StatusCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
