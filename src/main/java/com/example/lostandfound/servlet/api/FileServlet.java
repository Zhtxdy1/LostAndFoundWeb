package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.service.FoundItemService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

@WebServlet("/api/file/download")
public class FileServlet extends BaseServlet
{
    private final FoundItemService foundItemService = new FoundItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            int foundId = getIntParamRequired(request, "foundId");
            FoundItem item = foundItemService.findById(foundId);
            if (item == null)
            {
                throw new ServiceException(50001, "招领不存在");
            }

            String imagePath = item.getImagePath();
            if (imagePath == null || imagePath.trim().isEmpty())
            {
                throw new ServiceException(50005, "招领图片缺失");
            }

            // 防路径穿越校验
            if (!imagePath.startsWith("/uploads/") || imagePath.contains("../") || imagePath.contains("..\\"))
            {
                throw new ServiceException(70006, "非法文件名或路径");
            }

            // 查找物理文件
            String fileName = imagePath.substring("/uploads/".length());
            String filePath = request.getServletContext().getRealPath("/uploads/" + fileName);
            File file = new File(filePath);
            if (!file.exists())
            {
                throw new ServiceException(70004, "文件不存在");
            }

            // 设置响应头并流式输出
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            response.setContentLength((int) file.length());

            try (OutputStream out = response.getOutputStream();
                 var in = Files.newInputStream(file.toPath()))
            {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1)
                {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }
        }
        catch (Exception e)
        {
            // 如果是流输出前报错，可以返回 JSON；如果是流输出中报错，会抛 IOException，浏览器下载会中断
            try
            {
                if (!response.isCommitted())
                {
                    handleException(response, e);
                }
            }
            catch (Exception ex)
            {
                ex.printStackTrace();
            }
        }
    }
}