package com.example.lostandfound.dao;

import com.example.lostandfound.model.Log;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志数据访问层
 * 负责 logs 表的所有 CRUD 操作
 *
 * 注意：日志通常不应被修改或物理删除（审计用途），
 * 但为了通用性，仍提供 delete 方法。
 */
public class LogDao
{
    // ========== 插入 ==========

    /**
     * 插入操作日志
     * @param log 日志对象（不含 logId）
     * @return 受影响的行数（1=成功，0=失败）
     */
    public int insert(Log log)
    {
        String sql = "INSERT INTO logs (user_id, action, content) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            // userId 可以为 null（系统自动操作）
            if (log.getUserId() != null)
            {
                pstmt.setInt(1, log.getUserId());
            }
            else
            {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, log.getAction());
            pstmt.setString(3, log.getContent());
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 便捷方法：记录用户操作日志
     * @param userId 操作用户ID
     * @param action 操作类型
     * @param content 操作内容
     * @return 是否成功
     */
    public boolean log(Integer userId, String action, String content)
    {
        Log log = new Log(userId, action, content);
        return insert(log) > 0;
    }

    /**
     * 便捷方法：记录系统操作日志（无用户ID）
     * @param action 操作类型
     * @param content 操作内容
     * @return 是否成功
     */
    public boolean logSystem(String action, String content)
    {
        Log log = new Log(null, action, content);
        return insert(log) > 0;
    }

    // ========== 查询 ==========

    /**
     * 根据ID查询日志
     * @param logId 日志ID
     * @return Log 对象
     */
    public Log findById(Integer logId)
    {
        String sql = "SELECT l.*, u.username, u.student_id " +
                "FROM logs l " +
                "LEFT JOIN users u ON l.user_id = u.user_id " +
                "WHERE l.log_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, logId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractLogWithAssoc(rs);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 分页查询日志 (含多条件过滤)
     */
    public List<Log> findByPage(Integer userId, String action, LocalDateTime startTime, LocalDateTime endTime, int page, int pageSize)
    {
        StringBuilder sql = new StringBuilder(
                "SELECT l.*, u.username, u.student_id " +
                        "FROM logs l " +
                        "LEFT JOIN users u ON l.user_id = u.user_id " +
                        "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND l.user_id = ?");
            params.add(userId);
        }
        if (action != null && !action.trim().isEmpty())
        {
            sql.append(" AND l.action = ?");
            params.add(action.trim());
        }
        if (startTime != null)
        {
            sql.append(" AND l.created_at >= ?");
            params.add(Timestamp.valueOf(startTime));
        }
        if (endTime != null)
        {
            sql.append(" AND l.created_at <= ?");
            params.add(Timestamp.valueOf(endTime));
        }

        // 强制 SQL 分页
        sql.append(" ORDER BY l.created_at DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString()))
        {
            for (int i = 0; i < params.size(); i++)
            {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery())
            {
                return extractListWithAssoc(rs);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 查询最新的 N 条日志（用于管理员仪表盘）
     * @param limit 条数
     * @return 日志列表
     */
    public List<Log> findLatest(int limit)
    {
        String sql = "SELECT l.*, u.username, u.student_id " +
                "FROM logs l " +
                "LEFT JOIN users u ON l.user_id = u.user_id " +
                "ORDER BY l.created_at DESC " +
                "LIMIT ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery())
            {
                return extractListWithAssoc(rs);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== 删除（谨慎使用） ==========

    /**
     * 删除日志（物理删除，审计用途通常不建议使用）
     * @param logId 日志ID
     * @return 受影响的行数
     */
    public int delete(Integer logId)
    {
        String sql = "DELETE FROM logs WHERE log_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, logId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除某用户的所有日志
     * @param userId 用户ID
     * @return 受影响的行数
     */
    public int deleteByUserId(Integer userId)
    {
        String sql = "DELETE FROM logs WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除指定日期之前的日志（用于数据清理）
     * @param before 此时间之前的日志将被删除
     * @return 受影响的行数
     */
    public int deleteBefore(LocalDateTime before)
    {
        String sql = "DELETE FROM logs WHERE created_at < ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setTimestamp(1, Timestamp.valueOf(before));
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 统计 ==========

    /**
     * 统计日志总数
     */
    public int count()
    {
        String sql = "SELECT COUNT(*) FROM logs";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            if (rs.next())
            {
                return rs.getInt(1);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 统计某用户的操作日志数量
     */
    public int countByUserId(Integer userId)
    {
        String sql = "SELECT COUNT(*) FROM logs WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 统计某操作类型的数量
     */
    public int countByAction(String action)
    {
        String sql = "SELECT COUNT(*) FROM logs WHERE action = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, action);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 根据条件统计日志数量 (用于分页)
     */
    public int countByConditions(Integer userId, String action, LocalDateTime startTime, LocalDateTime endTime)
    {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM logs WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }
        if (action != null && !action.trim().isEmpty())
        {
            sql.append(" AND action = ?");
            params.add(action.trim());
        }
        if (startTime != null)
        {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(startTime));
        }
        if (endTime != null)
        {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(endTime));
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString()))
        {
            for (int i = 0; i < params.size(); i++)
            {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return 0;
    }

    // ========== 内部辅助方法 ==========

    private Log extractLogWithAssoc(ResultSet rs) throws SQLException
    {
        Log log = new Log();
        log.setLogId(rs.getInt("log_id"));

        int userId = rs.getInt("user_id");
        if (rs.wasNull())
        {
            log.setUserId(null);
        }
        else
        {
            log.setUserId(userId);
        }

        log.setAction(rs.getString("action"));
        log.setContent(rs.getString("content"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
        {
            log.setCreatedAt(createdAt.toLocalDateTime());
        }

        log.setUsername(rs.getString("username"));
        log.setStudentId(rs.getString("student_id"));

        return log;
    }

    private List<Log> queryWithAssoc(String sql)
    {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            return extractListWithAssoc(rs);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<Log> extractListWithAssoc(ResultSet rs) throws SQLException
    {
        List<Log> list = new ArrayList<>();
        while (rs.next())
        {
            list.add(extractLogWithAssoc(rs));
        }
        return list;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        LogDao dao = new LogDao();
        UserDao userDao = new UserDao();

        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户");
            return;
        }

        Integer userId = testUser.getUserId();
        String username = testUser.getUsername();

        // 1. 插入测试日志
        System.out.println("=== 测试插入操作日志 ===");
        dao.log(userId, Log.ACTION_LOGIN, "用户 " + username + " 登录了系统");
        dao.log(userId, Log.ACTION_PUBLISH_LOST, "用户 " + username + " 发布了寻物启事");
        dao.log(userId, Log.ACTION_AUDIT_FOUND, "管理员 " + username + " 审核通过了招领启事");
        dao.logSystem(Log.ACTION_BACKUP_DB, "系统定时备份数据库完成");
        System.out.println("✅ 插入测试数据完成");

        // 2. 测试分页查询 (全部)
        System.out.println("\n=== 测试分页查询 (全部) ===");
        int total = dao.countByConditions(null, null, null, null);
        System.out.println("总记录数: " + total);

        List<Log> pageList = dao.findByPage(null, null, null, null, 1, 2);
        for (Log log : pageList)
        {
            String userInfo = (log.getUsername() != null) ?
                    log.getUsername() : "[系统]";
            System.out.println("  - [" + log.getCreatedAt() + "] " +
                    userInfo + " | " + log.getActionText() + " | " + log.getContent());
        }

        // 3. 测试按条件查询 (按用户ID和操作类型)
        System.out.println("\n=== 测试按条件查询 (用户ID + LOGIN) ===");
        int searchTotal = dao.countByConditions(userId, Log.ACTION_LOGIN, null, null);
        System.out.println("符合条件的记录数: " + searchTotal);

        List<Log> searchList = dao.findByPage(userId, Log.ACTION_LOGIN, null, null, 1, 10);
        for (Log log : searchList)
        {
            System.out.println("  - " + log.getContent());
        }

        // 4. 测试时间范围查询 (今天)
        System.out.println("\n=== 测试时间范围查询 (今天) ===");
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        int todayTotal = dao.countByConditions(null, null, todayStart, todayEnd);
        System.out.println("今日日志数: " + todayTotal);

        System.out.println("\n测试完成！");
    }
}