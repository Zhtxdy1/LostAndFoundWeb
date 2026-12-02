package com.example.lostandfound.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 全局编码过滤器
 * 解决请求和响应的中文乱码问题
 */
@WebFilter("/*")
public class EncodingFilter implements Filter
{
    @Override
    public void init(FilterConfig filterConfig) throws ServletException
    {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException
    {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 设置请求编码为 UTF-8
        req.setCharacterEncoding("UTF-8");

        // 设置响应编码为 UTF-8
        resp.setCharacterEncoding("UTF-8");

        // 【关键修改】删除 setContentType！让 Tomcat 自动识别静态资源类型，让 JsonUtil / JSP 自行设置具体类型

        chain.doFilter(req, resp);
    }

    @Override
    public void destroy()
    {
    }
}