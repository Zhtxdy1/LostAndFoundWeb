package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.Message;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.MessageService;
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

@WebServlet({"/api/messages/list", "/api/messages/unreadCount", "/api/messages/read", "/api/messages/readAll"})
public class MessageServlet extends BaseServlet
{
    private final MessageService messageService = new MessageService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/messages/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String isReadStr = getStringParam(request, "isRead", null);
                Boolean isRead = isReadStr == null ? null : Boolean.parseBoolean(isReadStr);

                List<Message> list = messageService.findByPage(loginUser.getUserId(), isRead, null, page, pageSize);
                int total = messageService.countByConditions(loginUser.getUserId(), isRead, null);

                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/messages/unreadCount".equals(path))
            {
                int count = messageService.countUnread(loginUser.getUserId());
                Map<String, Object> data = new HashMap<>();
                data.put("count", count);
                JsonUtil.sendSuccess(response, data);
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
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/messages/read".equals(path))
            {
                // 读取 JSON
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = request.getReader())
                {
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                }
                JsonNode jsonNode = MAPPER.readTree(sb.toString());

                if (!jsonNode.has("messageId"))
                {
                    throw new ServiceException(10001, "参数 messageId 不能为空");
                }

                int messageId = jsonNode.get("messageId").asInt();
                messageService.markAsRead(messageId);

                Map<String, Object> data = new HashMap<>();
                data.put("message", "标记成功");
                JsonUtil.sendSuccess(response, data);
            }
            else if ("/api/messages/readAll".equals(path))
            {
                messageService.markAllAsRead(loginUser.getUserId());
                Map<String, Object> data = new HashMap<>();
                data.put("message", "全部标记已读");
                JsonUtil.sendSuccess(response, data);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}