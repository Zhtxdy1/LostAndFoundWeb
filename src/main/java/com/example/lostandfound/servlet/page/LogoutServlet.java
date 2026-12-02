package com.example.lostandfound.servlet.page;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.LogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet
{
    private final LogService logService = new LogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        HttpSession session = request.getSession(false);
        if (session != null)
        {
            User user = (User) session.getAttribute("loginUser");
            if (user != null)
            {
                logService.logLogout(user);
            }
            session.invalidate();
        }
        // 【修改点】登出后，重定向到登录 Servlet
        response.sendRedirect(request.getContextPath() + "/login");
    }
}