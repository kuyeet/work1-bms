package com.example.demo.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;
    private int code;
    private String msg;
    private Object data;
    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public static Result success(Object data) {
        return new Result(200, "success", data);
    }

    public static Result fail(int code,String msg) {
        return new Result(code, msg, null);
    }

    public static Result success() {
        return new Result(200, "success",0);
    }

    public static Result fail() {
        return new Result(400, "fail",0);
    }

}