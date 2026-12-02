package com.example.lostandfound.service;

import com.example.lostandfound.dao.LogDao;
import com.example.lostandfound.model.Log;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.ServiceException;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 数据库备份服务
 * 说明：按照变更单 CR-20261023-009，不再实时执行 mysqldump。
 * 系统直接从预生成的目录中获取 .sql 文件供下载。
 */
public class BackupService
{
    private final LogDao logDao = new LogDao();

    /**
     * 获取指定目录下所有 SQL 备份文件列表
     * @param backupDirPath 备份文件所在的物理绝对路径 (由 Servlet 层通过 getRealPath 获取)
     * @return 文件列表
     */
    public List<File> getBackupFiles(String backupDirPath)
    {
        File dir = new File(backupDirPath);
        if (!dir.exists() || !dir.isDirectory())
        {
            return new ArrayList<>();
        }

        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".sql"));
        if (files == null || files.length == 0)
        {
            return new ArrayList<>();
        }

        // 按最后修改时间降序排序，最新的排前面
        List<File> fileList = new ArrayList<>(Arrays.asList(files));
        fileList.sort(Comparator.comparingLong(File::lastModified).reversed());
        return fileList;
    }

    /**
     * 获取最新的备份文件
     * @param backupDirPath 备份文件所在的物理绝对路径
     * @return 最新的备份文件，如果不存在返回 null
     */
    public File getLatestBackupFile(String backupDirPath)
    {
        List<File> files = getBackupFiles(backupDirPath);
        if (files.isEmpty())
        {
            throw new ServiceException(70004, "文件不存在，暂无备份文件");
        }
        return files.get(0);
    }

    /**
     * 记录管理员下载备份的日志
     */
    public void logDownloadBackup(User admin, String fileName)
    {
        if (admin != null)
        {
            String content = "管理员 " + admin.getUsername() + " 下载了数据库备份文件：" + fileName;
            logDao.log(admin.getUserId(), Log.ACTION_BACKUP_DB, content);
        }
        else
        {
            logDao.logSystem(Log.ACTION_BACKUP_DB, "系统下载了数据库备份文件：" + fileName);
        }
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        BackupService service = new BackupService();

        // 模拟 webapp/downloads 绝对路径 (请根据你的实际项目路径修改)
        // 假设是在当前项目的 webapp/downloads 目录
        String testDirPath = "src/main/webapp/downloads";

        System.out.println("=== 测试备份目录扫描 ===");
        System.out.println("目标目录: " + new File(testDirPath).getAbsolutePath());

        // 确保目录存在用于测试
        File dir = new File(testDirPath);
        if (!dir.exists())
        {
            dir.mkdirs();
        }

        // 创建一个模拟的 sql 文件用于测试
        File testFile = new File(dir, "lost_and_found_db_20261027.sql");
        try
        {
            if (!testFile.exists())
            {
                testFile.createNewFile();
                System.out.println("✅ 已创建测试文件: " + testFile.getName());
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        // 1. 测试获取文件列表
        List<File> files = service.getBackupFiles(testDirPath);
        System.out.println("\n=== 查询备份文件列表 ===");
        for (File f : files)
        {
            System.out.println("  - " + f.getName() + " (" + f.length() + " bytes)");
        }

        // 2. 测试获取最新文件
        System.out.println("\n=== 获取最新备份文件 ===");
        try
        {
            File latest = service.getLatestBackupFile(testDirPath);
            System.out.println("✅ 最新备份文件: " + latest.getName());

            // 测试下载日志记录
            service.logDownloadBackup(null, latest.getName());
            System.out.println("✅ 日志记录成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 获取失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        System.out.println("\n测试完成！");
    }
}