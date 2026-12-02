package com.example.lostandfound.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码加密工具类
 * 使用 SHA-256 算法对密码进行加密
 */
public class EncryptionUtil
{
    /**
     * 对密码进行 SHA-256 加密
     * @param password 明文密码
     * @return 加密后的哈希字符串（小写十六进制）
     */
    public static String encrypt(String password)
    {
        try
        {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // 【修改点】明确指定使用 UTF-8 获取字节数组，防止跨平台乱码导致加密结果不一致
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));

            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes)
            {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        }
        catch (NoSuchAlgorithmException e)
        {
            e.printStackTrace();
            // 降级方案：如果 SHA-256 不可用，抛出运行时异常，避免存错密码
            throw new RuntimeException("SHA-256 算法不可用", e);
        }
    }

    /**
     * 验证密码是否匹配
     * @param rawPassword  明文密码
     * @param encryptedPassword 加密后的密码（从数据库取出）
     * @return true 匹配, false 不匹配
     */
    public static boolean verify(String rawPassword, String encryptedPassword)
    {
        if (rawPassword == null || encryptedPassword == null)
        {
            return false;
        }
        return encrypt(rawPassword).equals(encryptedPassword);
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        String raw = "admin123";
        String encrypted = encrypt(raw);
        System.out.println("明文: " + raw);
        System.out.println("加密后: " + encrypted);
        // 预期输出: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
        System.out.println("验证结果: " + verify(raw, encrypted));
    }
}