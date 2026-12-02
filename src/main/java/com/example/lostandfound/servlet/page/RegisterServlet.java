package com.example.lostandfound.servlet.page;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.UserService;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/**
 * 注册表单接口
 * GET: 转发到注册页面
 * POST: 处理注册
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet
{
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        // 设置请求编码，防止中文乱码
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String studentId = request.getParameter("studentid");
        String password = request.getParameter("password");
        String gender = request.getParameter("gender");
        String birthdayStr = request.getParameter("birthday");
        String hobbies = request.getParameter("hobbies");
        String email = request.getParameter("email");
        String bio = request.getParameter("bio");

        // 前端表单可能包含的附加信息
        String department = request.getParameter("department");
        String phone = request.getParameter("phone");

        try
        {
            User user = new User();
            user.setUsername(username);
            user.setStudentId(studentId);
            user.setPassword(password);
            user.setGender(gender);
            user.setHobbies(hobbies);
            user.setEmail(email);
            user.setBio(bio);
            user.setDepartment(department);
            user.setPhone(phone);

            if (birthdayStr != null && !birthdayStr.trim().isEmpty())
            {
                user.setBirthday(LocalDate.parse(birthdayStr));
            }

            // 调用 Service 层注册
            userService.register(user);

            // 注册成功，请求转发到注册成功页面
            request.getRequestDispatcher("/WEB-INF/views/register-success.jsp").forward(request, response);
        }
        catch (ServiceException e)
        {
            // 注册失败，转回注册页并提示错误
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            request.setAttribute("error", "系统异常，请稍后再试");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
    }
}