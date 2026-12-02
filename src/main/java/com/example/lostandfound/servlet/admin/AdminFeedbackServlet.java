package com.example.lostandfound.servlet.admin;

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

@WebServlet({
        "/api/admin/feedbacks/list", "/api/admin/feedbacks/reply", "/api/admin/feedbacks/delete"
})
public class AdminFeedbackServlet extends BaseServlet
{
    private final FeedbackService feedbackService = new FeedbackService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            String path = request.getServletPath();
            if ("/api/admin/feedbacks/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String status = getStringParam(request, "status", null);
                String keyword = getStringParam(request, "keyword", null);

                JsonUtil.sendPage(
                        response,
                        feedbackService.findByPage(null, status, keyword, page, pageSize),
                        feedbackService.countByConditions(null, status, keyword),
                        page,
                        pageSize
                );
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

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            if ("/api/admin/feedbacks/reply".equals(path))
            {
                int feedbackId = jsonNode.get("feedbackId").asInt();
                String replyContent = jsonNode.get("replyContent").asText();
                feedbackService.replyFeedback(admin, feedbackId, replyContent);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/feedbacks/delete".equals(path))
            {
                int feedbackId = jsonNode.get("feedbackId").asInt();
                feedbackService.deleteFeedback(admin, feedbackId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}