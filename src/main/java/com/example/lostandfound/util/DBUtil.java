package com.example.lostandfound.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库工具类
 */
public class DBUtil
{
    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    static
    {
        try
        {
            // 加载配置文件
            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            Properties properties = new Properties();
            if (is == null)
            {
                throw new RuntimeException("找不到 db.properties 配置文件");
            }
            properties.load(is);

            url = properties.getProperty("jdbc.url");
            username = properties.getProperty("jdbc.username");
            password = properties.getProperty("jdbc.password");
            driver = properties.getProperty("jdbc.driver");

            // 加载驱动
            Class.forName(driver);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException("数据库配置加载失败", e);
        }
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 关闭资源 (ResultSet, Statement, Connection)
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn)
    {
        if (rs != null)
        {
            try
            {
                rs.close();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
        }
        if (stmt != null)
        {
            try
            {
                stmt.close();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
        }
        if (conn != null)
        {
            try
            {
                conn.close();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
        }
    }

    /**
     * 关闭资源 (Statement, Connection)
     */
    public static void close(Statement stmt, Connection conn)
    {
        close(null, stmt, conn);
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        try (Connection conn = DBUtil.getConnection())
        {
            System.out.println("✅ 数据库连接成功！");
            System.out.println("数据库版本: " + conn.getMetaData().getDatabaseProductVersion());
        }
        catch (SQLException e)
        {
            System.err.println("❌ 数据库连接失败！错误信息：");
            e.printStackTrace();
        }
    }
}