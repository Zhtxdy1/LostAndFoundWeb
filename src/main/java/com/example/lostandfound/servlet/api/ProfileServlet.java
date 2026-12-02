package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.UserService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@WebServlet({"/api/profile", "/api/profile/update", "/api/profile/changePassword"})
public class ProfileServlet extends BaseServlet
{
    private final UserService userService = new UserService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            User user = userService.findById(loginUser.getUserId());

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            data.put("studentId", user.getStudentId());
            data.put("department", user.getDepartment());
            data.put("phone", user.getPhone());
            data.put("email", user.getEmail());
            data.put("gender", user.getGender());
            data.put("birthday", user.getBirthday());
            data.put("hobbies", user.getHobbies());
            data.put("bio", user.getBio());
            data.put("role", user.getRole());

            JsonUtil.sendSuccess(response, data);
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
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            // 读取 JSON
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            if ("/api/profile/update".equals(path))
            {
                Map<String, Object> data = new HashMap<>();
                User user = new User();
                user.setUserId(loginUser.getUserId());
                user.setUsername(jsonNode.has("username") ? jsonNode.get("username").asText() : null);
                user.setGender(jsonNode.has("gender") ? jsonNode.get("gender").asText() : null);
                user.setDepartment(jsonNode.has("department") ? jsonNode.get("department").asText() : null);
                user.setPhone(jsonNode.has("phone") ? jsonNode.get("phone").asText() : null);
                user.setEmail(jsonNode.has("email") ? jsonNode.get("email").asText() : null);
                user.setHobbies(jsonNode.has("hobbies") ? jsonNode.get("hobbies").asText() : null);
                user.setBio(jsonNode.has("bio") ? jsonNode.get("bio").asText() : null);

                String birthdayStr = jsonNode.has("birthday") ? jsonNode.get("birthday").asText() : null;
                if (birthdayStr != null && !birthdayStr.isEmpty())
                {
                    user.setBirthday(LocalDate.parse(birthdayStr));
                }



                userService.updateProfile(user);
                data.put("message", "修改成功");
                JsonUtil.sendSuccess(response, data);
            }
            else if ("/api/profile/changePassword".equals(path))
            {
                String oldPassword = jsonNode.has("oldPassword") ? jsonNode.get("oldPassword").asText() : null;
                String newPassword = jsonNode.has("newPassword") ? jsonNode.get("newPassword").asText() : null;
                String confirmPassword = jsonNode.has("confirmPassword") ? jsonNode.get("confirmPassword").asText() : null;

                if (oldPassword == null || newPassword == null || confirmPassword == null)
                {
                    throw new ServiceException(10001, "参数缺失");
                }
                if (!newPassword.equals(confirmPassword))
                {
                    throw new ServiceException(40003, "两次输入的密码不一致");
                }

                userService.changePassword(loginUser.getUserId(), oldPassword, newPassword);
                Map<String, Object> data = new HashMap<>();
                data.put("message", "密码修改成功");
                JsonUtil.sendSuccess(response, data);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}