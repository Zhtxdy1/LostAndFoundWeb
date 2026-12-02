package com.example.lostandfound.util;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传/处理工具类
 */
public class FileUtil
{
    // 允许的图片扩展名
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png");
    // 最大单个文件大小 (5MB)
    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /**
     * 获取文件扩展名 (小写)
     */
    public static String getExtension(String fileName)
    {
        if (ValidationUtil.isEmpty(fileName))
        {
            return "";
        }
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex == -1)
        {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    /**
     * 校验文件类型是否合法
     */
    public static boolean isAllowedType(String fileName)
    {
        String ext = getExtension(fileName);
        return ALLOWED_EXTENSIONS.contains(ext);
    }

    /**
     * 生成唯一的新文件名 (防重名)
     * 格式: UUID.扩展名
     */
    public static String generateUniqueFileName(String originalFileName)
    {
        String ext = getExtension(originalFileName);
        return UUID.randomUUID().toString().replace("-", "") + "." + ext;
    }

    /**
     * 严格防路径穿越校验
     */
    public static boolean isValidPath(String filePath)
    {
        if (ValidationUtil.isEmpty(filePath))
        {
            return false;
        }
        // 如果包含 ../ 或者 ..\，直接拒绝
        return !filePath.contains("../") && !filePath.contains("..\\");
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        System.out.println("获取扩展名: " + getExtension("avatar.JPG")); // jpg
        System.out.println("类型校验(正常): " + isAllowedType("test.png")); // true
        System.out.println("类型校验(非法): " + isAllowedType("test.exe")); // false
        System.out.println("生成新文件名: " + generateUniqueFileName("test.png"));
    }
}