package com.example.lostandfound.servlet.api;

import com.example.lostandfound.service.AnnouncementService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/announcements/list")
public class AnnouncementServlet extends BaseServlet
{
    private final AnnouncementService announcementService = new AnnouncementService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            // 这里虽然前端可能只展示最新几条，但为了规范，给分页参数
            int page = getIntParam(request, "page", 1);
            int pageSize = getIntParam(request, "pageSize", 10);
            String keyword = getStringParam(request, "keyword", null);

            // 由于 API 文档中普通用户查看的是公告列表，直接复用后端的 findByPage
            // 前端可以自行通过 pageSize 控制展示数量
            JsonUtil.sendPage(
                    response,
                    announcementService.findByPage(keyword, page, pageSize),
                    announcementService.countByConditions(keyword),
                    page,
                    pageSize
            );
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}