package com.example.lostandfound.servlet.page;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.UserService;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet
{
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        String studentId = request.getParameter("studentid");
        String password = request.getParameter("password");

        try
        {
            User user = userService.login(studentId, password);

            // 登录成功，存 Session
            HttpSession session = request.getSession();
            session.setAttribute("loginUser", user);

            // 【修改点】重定向到 /home（让浏览器重新发 GET 请求）
            response.sendRedirect(request.getContextPath() + "/home");
        }
        catch (ServiceException e)
        {
            // 登录失败，带上错误信息转回登录页
            request.setAttribute("error", e.getMessage());
            request.setAttribute("studentid", studentId);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}