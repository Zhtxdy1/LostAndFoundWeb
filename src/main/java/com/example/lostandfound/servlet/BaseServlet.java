package com.example.lostandfound.servlet;

import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 所有 API Servlet 的基类
 * 负责统一异常处理、JSON 输出封装
 */
public abstract class BaseServlet extends HttpServlet
{
    /**
     * 统一处理异常
     * 子类在 doGet/doPost 中调用具体的业务方法，如果抛出异常，此方法自动捕获并返回 JSON
     */
    protected void handleException(HttpServletResponse response, Exception e)
    {
        if (e instanceof ServiceException)
        {
            ServiceException se = (ServiceException) e;
            JsonUtil.sendError(response, se.getCode(), se.getMessage());
        }
        else
        {
            e.printStackTrace();
            JsonUtil.sendError(response, 80002, "系统异常：" + e.getMessage());
        }
    }

    /**
     * 获取整数参数（默认值）
     */
    protected int getIntParam(HttpServletRequest request, String name, int defaultValue)
    {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty())
        {
            return defaultValue;
        }
        try
        {
            return Integer.parseInt(value);
        }
        catch (NumberFormatException e)
        {
            return defaultValue;
        }
    }

    /**
     * 获取整数参数（必填，缺失抛异常）
     */
    protected int getIntParamRequired(HttpServletRequest request, String name) throws ServiceException
    {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty())
        {
            throw new ServiceException(10001, "参数 " + name + " 不能为空");
        }
        try
        {
            return Integer.parseInt(value);
        }
        catch (NumberFormatException e)
        {
            throw new ServiceException(10001, "参数 " + name + " 格式错误");
        }
    }

    /**
     * 获取字符串参数（带默认值）
     */
    protected String getStringParam(HttpServletRequest request, String name, String defaultValue)
    {
        String value = request.getParameter(name);
        return (value == null) ? defaultValue : value.trim();
    }

    /**
     * 获取字符串参数（必填，缺失抛异常）
     */
    protected String getStringParamRequired(HttpServletRequest request, String name) throws ServiceException
    {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty())
        {
            throw new ServiceException(10001, "参数 " + name + " 不能为空");
        }
        return value.trim();
    }

    /**
     * 获取当前登录用户（Session中获取）
     */
    protected com.example.lostandfound.model.User getLoginUser(HttpServletRequest request)
    {
        return (com.example.lostandfound.model.User) request.getSession().getAttribute("loginUser");
    }
}