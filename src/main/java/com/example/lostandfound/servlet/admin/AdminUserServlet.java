package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.UserService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet({
        "/api/admin/users/list", "/api/admin/users/status",
        "/api/admin/users/resetPassword", "/api/admin/users/delete"
})
public class AdminUserServlet extends BaseServlet
{
    private final UserService userService = new UserService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User admin = getLoginUser(request);
            if (admin == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/admin/users/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String keyword = getStringParam(request, "keyword", null);
                String role = getStringParam(request, "role", null);
                String status = getStringParam(request, "status", null);

                List<User> list = userService.findByPage(keyword, role, status, page, pageSize);
                int total = userService.countByConditions(keyword, role, status);

                // 数据脱敏，移除密码
                for (User u : list)
                {
                    u.setPassword(null);
                }

                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User admin = getLoginUser(request);
            if (admin == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            // 解析 JSON
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            if ("/api/admin/users/status".equals(path))
            {
                int userId = jsonNode.get("userId").asInt();
                String status = jsonNode.get("status").asText(); // active / disabled

                if ("disabled".equals(status))
                {
                    userService.disableUser(admin, userId);
                }
                else
                {
                    userService.enableUser(admin, userId);
                }
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/users/resetPassword".equals(path))
            {
                int userId = jsonNode.get("userId").asInt();
                // 默认重置为 123456
                userService.resetPassword(admin, userId, "123456");

                Map<String, Object> data = new HashMap<>();
                data.put("message", "密码已重置为 123456");
                JsonUtil.sendSuccess(response, data);
            }
            else if ("/api/admin/users/delete".equals(path))
            {
                int userId = jsonNode.get("userId").asInt();
                userService.deleteUser(admin, userId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}