package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.service.LogService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;

@WebServlet("/api/admin/logs/list")
public class AdminLogServlet extends BaseServlet
{
    private final LogService logService = new LogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            int page = getIntParam(request, "page", 1);
            int pageSize = getIntParam(request, "pageSize", 10);
            Integer userId = getIntParam(request, "userId", 0);
            if (userId == 0) userId = null;

            String action = getStringParam(request, "action", null);
            String startTimeStr = getStringParam(request, "startTime", null);
            String endTimeStr = getStringParam(request, "endTime", null);

            // 前端传 ISO 格式时间，若传了则转换
            LocalDateTime startTime = (startTimeStr != null && !startTimeStr.isEmpty()) ? LocalDateTime.parse(startTimeStr) : null;
            LocalDateTime endTime = (endTimeStr != null && !endTimeStr.isEmpty()) ? LocalDateTime.parse(endTimeStr) : null;

            JsonUtil.sendPage(
                    response,
                    logService.findByPage(userId, action, startTime, endTime, page, pageSize),
                    logService.countByConditions(userId, action, startTime, endTime),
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