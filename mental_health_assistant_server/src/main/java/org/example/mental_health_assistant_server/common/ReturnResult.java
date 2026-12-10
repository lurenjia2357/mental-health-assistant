package org.example.mental_health_assistant_server.common;

import lombok.Data;

@Data
public class ReturnResult<T> {
    private String code;
    private String message;
    private T data;

    // 1. 成功且不携带业务数据
    public static <T> ReturnResult<T> success() {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(StatusCode.SUCCESS.getCode());
        returnResult.setMessage(StatusCode.SUCCESS.getMessage());

        return returnResult;
    }

    // 2. 成功且携带业务数据
    public static <T> ReturnResult<T> success(T data) {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(StatusCode.SUCCESS.getCode());
        returnResult.setMessage(StatusCode.SUCCESS.getMessage());
        returnResult.setData(data);

        return returnResult;
    }

    // 3. 失败且不携带业务数据
    public static <T> ReturnResult<T> error() {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(StatusCode.ERROR.getCode());
        returnResult.setMessage(StatusCode.ERROR.getMessage());

        return returnResult;
    }

    // 4. 失败且携带业务数据
    public static <T> ReturnResult<T> error(T data) {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(StatusCode.ERROR.getCode());
        returnResult.setMessage(StatusCode.ERROR.getMessage());
        returnResult.setData(data);

        return returnResult;
    }

    // 5. 失败，自定义状态码且不携带业务数据
    public static <T> ReturnResult<T> error(StatusCode statusCode) {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(statusCode.getCode());
        returnResult.setMessage(statusCode.getMessage());

        return returnResult;
    }

    // 6. 失败，自定义消息且业务数据为空
    public static <T> ReturnResult<T> error(String message) {
        ReturnResult<T> returnResult = new ReturnResult<T>();
        returnResult.setCode(StatusCode.ERROR.getCode());
        returnResult.setMessage(message);

        return returnResult;
    }
}
