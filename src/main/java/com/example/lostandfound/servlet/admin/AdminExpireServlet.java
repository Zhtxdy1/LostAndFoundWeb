package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.service.FoundItemService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/admin/expire/check")
public class AdminExpireServlet extends BaseServlet
{
    private final FoundItemService foundItemService = new FoundItemService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            // 执行过期检查逻辑
            int expiredCount = foundItemService.checkAndExpireItems();

            Map<String, Object> data = new HashMap<>();
            data.put("expiredCount", expiredCount);

            JsonUtil.sendSuccess(response, data);
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}