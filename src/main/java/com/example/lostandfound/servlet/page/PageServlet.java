package com.example.lostandfound.servlet.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({
        "/lost/list", "/lost/add", "/found/list", "/my/lost", "/my/found",
        "/my/claims", "/profile", "/feedback", "/messages", "/admin"
})
public class PageServlet extends HttpServlet
{
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        String path = request.getServletPath();
        String jspPath = "";

        switch (path)
        {
            case "/lost/list":
                jspPath = "/WEB-INF/views/lost/list.jsp";
                break;
            case "/lost/add": // 【新增】
                jspPath = "/WEB-INF/views/lost/add.jsp";
                break;
            case "/found/list":
                jspPath = "/WEB-INF/views/found/list.jsp";
                break;
            // ... 其他保持不变 ...
            case "/my/lost":
                jspPath = "/WEB-INF/views/my/lost.jsp";
                break;
            case "/my/found":
                jspPath = "/WEB-INF/views/my/found.jsp";
                break;
            case "/my/claims":
                jspPath = "/WEB-INF/views/my/claims.jsp";
                break;
            case "/profile":
                jspPath = "/WEB-INF/views/profile.jsp";
                break;
            case "/feedback":
                jspPath = "/WEB-INF/views/feedback.jsp";
                break;
            case "/messages":
                jspPath = "/WEB-INF/views/messages.jsp";
                break;
            case "/admin":
                jspPath = "/WEB-INF/views/admin/admin.jsp";
                break;
            default:
                response.sendError(404, "页面不存在");
                return;
        }

        request.getRequestDispatcher(jspPath).forward(request, response);
    }
}