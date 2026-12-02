package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.User;
import com.example.lostandfound.service.BackupService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;

@WebServlet("/api/admin/backup/download")
public class AdminBackupServlet extends BaseServlet
{
    private final BackupService backupService = new BackupService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User admin = getLoginUser(request);
            if (admin == null) throw new ServiceException(20001, "未登录");

            // 获取 webapp/downloads 目录的绝对路径
            String backupDirPath = request.getServletContext().getRealPath("/downloads");

            // 查找最新的 sql 文件
            File latestFile = backupService.getLatestBackupFile(backupDirPath);

            // 记录日志
            backupService.logDownloadBackup(admin, latestFile.getName());

            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + latestFile.getName() + "\"");
            response.setContentLength((int) latestFile.length());

            // 流输出
            try (OutputStream out = response.getOutputStream();
                 var in = Files.newInputStream(latestFile.toPath()))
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