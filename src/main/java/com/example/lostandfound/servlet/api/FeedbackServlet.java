package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.Feedback;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.FeedbackService;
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

@WebServlet({"/api/feedback/add", "/api/feedback/my"})
public class FeedbackServlet extends BaseServlet
{
    private final FeedbackService feedbackService = new FeedbackService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/feedback/my".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);

                List<Feedback> list = feedbackService.findByPage(loginUser.getUserId(), null, null, page, pageSize);
                int total = feedbackService.countByConditions(loginUser.getUserId(), null, null);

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
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            // 读取 JSON
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            String content = jsonNode.has("content") ? jsonNode.get("content").asText() : null;
            if (content == null || content.trim().isEmpty())
            {
                throw new ServiceException(10001, "反馈内容不能为空");
            }

            feedbackService.submitFeedback(loginUser, content);

            Map<String, Object> data = new HashMap<>();
            data.put("message", "提交成功");
            JsonUtil.sendSuccess(response, data);
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}