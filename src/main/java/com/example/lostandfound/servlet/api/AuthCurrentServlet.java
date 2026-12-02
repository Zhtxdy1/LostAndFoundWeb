package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.User;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 获取当前登录用户信息 API
 * 根据 api.md 要求返回 {userId, studentId, username, role}
 */
@WebServlet("/api/auth/current")
public class AuthCurrentServlet extends BaseServlet
{
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        try
        {
            User user = getLoginUser(request);
            if (user == null)
            {
                throw new ServiceException(20001, "未登录");
            }

            // 脱敏，只返回必要的字段
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("studentId", user.getStudentId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());

            JsonUtil.sendSuccess(response, data);
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}