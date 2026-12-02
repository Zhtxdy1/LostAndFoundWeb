package com.example.lostandfound.util;

/**
 * 业务逻辑异常类（携带错误码，供 Servlet 层捕获并返回 JSON）
 */
public class ServiceException extends RuntimeException
{
    private final int code;

    public ServiceException(int code, String message)
    {
        super(message);
        this.code = code;
    }

    public int getCode()
    {
        return code;
    }
}