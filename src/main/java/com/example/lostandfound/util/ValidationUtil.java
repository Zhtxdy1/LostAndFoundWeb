package com.example.lostandfound.util;

import java.util.regex.Pattern;

/**
 * 验证工具类
 */
public class ValidationUtil
{
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /**
     * 检查字符串是否为空 (null 或 空白字符)
     */
    public static boolean isEmpty(String str)
    {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 校验邮箱格式
     */
    public static boolean isEmail(String email)
    {
        if (isEmpty(email))
        {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 校验手机号格式 (中国大陆)
     */
    public static boolean isPhone(String phone)
    {
        if (isEmpty(phone))
        {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        System.out.println("邮箱测试: " + isEmail("test@example.com")); // true
        System.out.println("手机测试: " + isPhone("13800138000"));     // true
        System.out.println("空值测试: " + isEmpty("  "));              // true
    }
}