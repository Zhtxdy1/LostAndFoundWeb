package com.example.lostandfound.filter;

import com.example.lostandfound.model.User;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 登录过滤器（拦截未登录访问）
 * 注意：此过滤器通过 web.xml 配置，不在类上加 @WebFilter
 */
public class LoginFilter implements Filter
{
    // 白名单（放行路径，不需要登录）
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/login", "/register", "/css/", "/js/", "/images/", "/favicon.ico"
    );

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

        // 获取请求路径（相对于项目根路径）
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        // 1. 白名单放行
        for (String white : WHITE_LIST)
        {
            if (path.startsWith(white))
            {
                chain.doFilter(req, resp);
                return;
            }
        }

        // 2. 检查 Session
        HttpSession session = req.getSession(false);
        User loginUser = (session != null) ? (User) session.getAttribute("loginUser") : null;

        if (loginUser == null)
        {
            // 未登录
            // API 请求返回 JSON
            if (path.startsWith("/api/"))
            {
                resp.setStatus(401); // HTTP 401
                JsonUtil.sendJson(resp, 20001, "未登录", null);
            }
            // 页面请求重定向到登录页
            else
            {
                resp.sendRedirect(contextPath + "/login");
            }
            return;
        }

        // 已登录，放行
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy()
    {
    }
}