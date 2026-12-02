package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.CategoryService;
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
        "/api/admin/categories/list", "/api/admin/categories/add",
        "/api/admin/categories/update", "/api/admin/categories/delete"
})
public class AdminCategoryServlet extends BaseServlet
{
    private final CategoryService categoryService = new CategoryService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            String path = request.getServletPath();
            if ("/api/admin/categories/list".equals(path))
            {
                // 分类数据量小，直接返回全部
                JsonUtil.sendSuccess(response, categoryService.findAll());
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

            if ("/api/admin/categories/add".equals(path))
            {
                String categoryName = jsonNode.get("categoryName").asText();
                categoryService.addCategory(admin, categoryName);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/categories/update".equals(path))
            {
                int categoryId = jsonNode.get("categoryId").asInt();
                String categoryName = jsonNode.get("categoryName").asText();
                categoryService.updateCategory(admin, categoryId, categoryName);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/categories/delete".equals(path))
            {
                int categoryId = jsonNode.get("categoryId").asInt();
                categoryService.deleteCategory(admin, categoryId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}