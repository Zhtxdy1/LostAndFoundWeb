package com.example.lostandfound.filter;

import com.example.lostandfound.model.User;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

public class PermissionFilter implements Filter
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

        HttpSession session = req.getSession(false);
        User loginUser = (session != null) ? (User) session.getAttribute("loginUser") : null;

        if (loginUser == null || !"admin".equals(loginUser.getRole()))
        {
            String path = req.getRequestURI().substring(req.getContextPath().length());
            if (path.startsWith("/api/admin/"))
            {
                resp.setStatus(403);
                JsonUtil.sendJson(resp, 30001, "无权限，请使用管理员账号", null);
            }
            else
            {

                req.getRequestDispatcher("/WEB-INF/views/403.jsp").forward(req, resp);
            }
            return;
        }

        chain.doFilter(req, resp);
    }

    @Override
    public void destroy()
    {
    }
}