package com.example.lostandfound.servlet.upload;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.FoundItemService;
import com.example.lostandfound.util.FileUtil;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/found/publish")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 5,       // 5MB
        maxRequestSize = 1024 * 1024 * 10    // 10MB
)
public class PublishFoundServlet extends HttpServlet
{
    private final FoundItemService foundItemService = new FoundItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        // 转发到发布页面
        request.getRequestDispatcher("/WEB-INF/views/found/publish.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        // 由于是 Multipart，需要设置编码
        request.setCharacterEncoding("UTF-8");

        User loginUser = (User) request.getSession().getAttribute("loginUser");
        if (loginUser == null)
        {
            response.sendError(401, "未登录");
            return;
        }

        try
        {
            // 1. 获取普通表单字段
            Integer categoryId = Integer.parseInt(request.getParameter("categoryId"));
            String itemName = request.getParameter("itemName");
            String foundTimeStr = request.getParameter("foundTime");
            String foundLocation = request.getParameter("foundLocation");
            String storageLocation = request.getParameter("storageLocation");
            String description = request.getParameter("description");
            String contactInfo = request.getParameter("contactInfo");

            // 2. 处理上传的文件
            Part filePart = request.getPart("image");
            if (filePart == null || filePart.getSize() == 0)
            {
                throw new ServiceException(70001, "请上传物品图片");
            }

            String submittedFileName = filePart.getSubmittedFileName();
            if (!FileUtil.isAllowedType(submittedFileName))
            {
                throw new ServiceException(70002, "仅支持 jpg, jpeg, png 格式的图片");
            }
            if (filePart.getSize() > 5 * 1024 * 1024)
            {
                throw new ServiceException(70003, "文件大小不能超过 5MB");
            }

            // 生成唯一文件名并保存
            String newFileName = FileUtil.generateUniqueFileName(submittedFileName);
            String uploadDirPath = request.getServletContext().getRealPath("/uploads");
            File uploadDir = new File(uploadDirPath);
            if (!uploadDir.exists())
            {
                uploadDir.mkdirs();
            }
            File destFile = new File(uploadDir, newFileName);
            filePart.write(destFile.getAbsolutePath());

            // DB 中存相对路径
            String imagePath = "/uploads/" + newFileName;

            // 3. 封装实体并调用 Service
            FoundItem item = new FoundItem();
            item.setUserId(loginUser.getUserId());
            item.setCategoryId(categoryId);
            item.setItemName(itemName);
            // 前端传来的时间可能是 yyyy-MM-ddTHH:mm (datetime-local)
            item.setFoundTime(LocalDateTime.parse(foundTimeStr));
            item.setFoundLocation(foundLocation);
            item.setStorageLocation(storageLocation);
            item.setDescription(description);
            item.setImagePath(imagePath);
            item.setContactInfo(contactInfo);

            foundItemService.publishFound(loginUser, item);

            // 发布成功，重定向到招领大厅 (重定向到 Servlet 或页面，由于是 HTML 表单提交，可以重定向到 /found/list 页面)
            // 注意：如果前端写了 found/list.jsp，可以转发
            request.getRequestDispatcher("/WEB-INF/views/found/list.jsp").forward(request, response);
        }
        catch (ServiceException e)
        {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/found/publish.jsp").forward(request, response);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            request.setAttribute("error", "系统异常：" + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/found/publish.jsp").forward(request, response);
        }
    }
}