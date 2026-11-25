package com.office.util;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 用于Controller层统一返回JSON数据格式
 */
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;
    /** 提示消息 */
    private String msg;
    /** 返回数据 */
    private Object data;

    public Result() {}

    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功（无返回数据） */
    public static Result success() {
        return new Result(200, "操作成功", null);
    }

    /** 成功（携带数据） */
    public static Result success(Object data) {
        return new Result(200, "操作成功", data);
    }

    /** 成功（自定义消息和数据） */
    public static Result success(String msg, Object data) {
        return new Result(200, msg, data);
    }

    /** 失败（自定义消息） */
    public static Result error(String msg) {
        return new Result(500, msg, null);
    }

    /** 失败（自定义状态码和消息） */
    public static Result error(int code, String msg) {
        return new Result(code, msg, null);
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
