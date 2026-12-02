package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.AnnouncementService;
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
        "/api/admin/announcements/list", "/api/admin/announcements/add",
        "/api/admin/announcements/update", "/api/admin/announcements/delete"
})
public class AdminAnnouncementServlet extends BaseServlet
{
    private final AnnouncementService announcementService = new AnnouncementService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            String path = request.getServletPath();
            if ("/api/admin/announcements/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String keyword = getStringParam(request, "keyword", null);

                JsonUtil.sendPage(
                        response,
                        announcementService.findByPage(keyword, page, pageSize),
                        announcementService.countByConditions(keyword),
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

            if ("/api/admin/announcements/add".equals(path))
            {
                String title = jsonNode.get("title").asText();
                String content = jsonNode.get("content").asText();
                announcementService.publishAnnouncement(admin, title, content);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/announcements/update".equals(path))
            {
                int announcementId = jsonNode.get("announcementId").asInt();
                String title = jsonNode.get("title").asText();
                String content = jsonNode.get("content").asText();
                announcementService.updateAnnouncement(admin, announcementId, title, content);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/announcements/delete".equals(path))
            {
                int announcementId = jsonNode.get("announcementId").asInt();
                announcementService.deleteAnnouncement(admin, announcementId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}