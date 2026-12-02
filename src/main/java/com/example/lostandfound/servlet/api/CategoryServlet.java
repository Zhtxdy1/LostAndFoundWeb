package com.example.lostandfound.servlet.api;

import com.example.lostandfound.service.CategoryService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/categories/list")
public class CategoryServlet extends BaseServlet
{
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            JsonUtil.sendSuccess(response, categoryService.findAll());
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}