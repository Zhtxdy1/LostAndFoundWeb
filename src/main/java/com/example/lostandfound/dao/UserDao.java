package com.example.lostandfound.dao;

import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;
import com.example.lostandfound.util.EncryptionUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问层
 * 负责 users 表的所有 CRUD 操作
 */
public class UserDao
{
    /**
     * 插入新用户（注册）
     * @param user 用户对象（不含 userId）
     * @return 受影响的行数（1 表示成功，0 表示失败）
     */
    public int insert(User user)
    {
        // 修改 SQL 语句，加上新字段
        String sql = "INSERT INTO users (username, student_id, department, phone, email, password, role, status, gender, birthday, hobbies, bio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getStudentId());
            pstmt.setString(3, user.getDepartment());
            pstmt.setString(4, user.getPhone());
            pstmt.setString(5, user.getEmail());
            pstmt.setString(6, EncryptionUtil.encrypt(user.getPassword()));
            pstmt.setString(7, user.getRole() != null ? user.getRole() : "user");
            pstmt.setString(8, user.getStatus() != null ? user.getStatus() : "active");

            // 新增字段
            pstmt.setString(9, user.getGender());
            // 处理 LocalDate 到 java.sql.Date 的转换
            pstmt.setDate(10, user.getBirthday() != null ? java.sql.Date.valueOf(user.getBirthday()) : null);
            pstmt.setString(11, user.getHobbies());
            pstmt.setString(12, user.getBio());

            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 根据学号/工号查询用户
     * @param studentId 学号/工号
     * @return User 对象，如果不存在则返回 null
     */
    public User findByStudentId(String studentId)
    {
        String sql = "SELECT user_id, username, student_id, department, phone, email,gender,birthday,hobbies,bio, password, role, status, created_at " +
                "FROM users WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractUserFromResultSet(rs);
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
     * 根据用户ID查询用户
     * @param userId 用户ID
     * @return User 对象，如果不存在则返回 null
     */
    public User findById(Integer userId)
    {
        String sql = "SELECT user_id, username, student_id, department, phone, email,gender,birthday,hobbies,bio, password, role, status, created_at " +
                "FROM users WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractUserFromResultSet(rs);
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
     * 查询所有用户（管理员专用）
     * @return 用户列表
     */
    public List<User> findAll()
    {
        List<User> userList = new ArrayList<>();
        String sql = "SELECT user_id, username, student_id, department, phone, email,gender,birthday,hobbies,bio, password, role, status, created_at " +
                "FROM users ORDER BY created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            while (rs.next())
            {
                userList.add(extractUserFromResultSet(rs));
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return userList;
    }

    /**
     * 分页查询用户 (管理员)
     */
    public List<User> findByPage(int page, int pageSize, String keyword, String role, String status)
    {
        List<User> userList = new ArrayList<>();
        // SQL LIMIT 分页
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1 ");

        // 动态拼接查询条件
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (username LIKE ? OR student_id LIKE ?) ");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (role != null && !role.trim().isEmpty())
        {
            sql.append(" AND role = ? ");
            params.add(role);
        }
        if (status != null && !status.trim().isEmpty())
        {
            sql.append(" AND status = ? ");
            params.add(status);
        }

        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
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
                while (rs.next())
                {
                    userList.add(extractUserFromResultSet(rs));
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return userList;
    }

    /**
     * 登录验证
     * @param studentId 学号/工号
     * @param rawPassword 明文密码
     * @return 验证通过返回 User 对象，否则返回 null
     */
    public User login(String studentId, String rawPassword)
    {
        // 先根据学号查询用户
        User user = findByStudentId(studentId);
        if (user == null)
        {
            return null; // 用户不存在
        }

        // 验证密码
        String encryptedPassword = user.getPassword();
        if (EncryptionUtil.verify(rawPassword, encryptedPassword))
        {
            return user;
        }
        return null;
    }

    /**
     * 更新用户信息
     * @param user 用户对象（必须包含 userId）
     * @return 受影响的行数
     */
    public int update(User user)
    {
        // 修改 SQL 增加新字段
        String sql = "UPDATE users SET username = ?, department = ?, phone = ?, email = ?, gender = ?, birthday = ?, hobbies = ?, bio = ? WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getDepartment());
            pstmt.setString(3, user.getPhone());
            pstmt.setString(4, user.getEmail());
            pstmt.setString(5, user.getGender());
            pstmt.setDate(6, user.getBirthday() != null ? java.sql.Date.valueOf(user.getBirthday()) : null);
            pstmt.setString(7, user.getHobbies());
            pstmt.setString(8, user.getBio());
            pstmt.setInt(9, user.getUserId());
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param newPassword 新密码（明文，内部自动加密）
     * @return 受影响的行数
     */
    public int updatePassword(Integer userId, String newPassword)
    {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, EncryptionUtil.encrypt(newPassword));
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 更新用户状态（启用/禁用）
     * @param userId 用户ID
     * @param status 状态值：active / disabled
     * @return 受影响的行数
     */
    public int updateStatus(Integer userId, String status)
    {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除用户（物理删除，慎用）
     * @param userId 用户ID
     * @return 受影响的行数
     */
    public int delete(Integer userId)
    {
        String sql = "DELETE FROM users WHERE user_id = ?";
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
     * 统计用户总数
     * @return 用户数量
     */
    public int count()
    {
        String sql = "SELECT COUNT(*) FROM users";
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
     * 根据条件统计用户数量 (用于分页)
     */
    public int countByConditions(String keyword, String role, String status)
    {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (username LIKE ? OR student_id LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (role != null && !role.trim().isEmpty())
        {
            sql.append(" AND role = ?");
            params.add(role);
        }
        if (status != null && !status.trim().isEmpty())
        {
            sql.append(" AND status = ?");
            params.add(status);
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

    /**
     * 从 ResultSet 中提取 User 对象（内部辅助方法）
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException
    {
        Integer userId = rs.getInt("user_id");
        String username = rs.getString("username");
        String studentId = rs.getString("student_id");
        String department = rs.getString("department");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String role = rs.getString("role");
        String status = rs.getString("status");
        Timestamp createdAt = rs.getTimestamp("created_at");
        LocalDateTime createdDateTime = createdAt != null ? createdAt.toLocalDateTime() : null;
        // 读取新字段
        String gender = rs.getString("gender");
        java.sql.Date sqlBirthday = rs.getDate("birthday");
        java.time.LocalDate birthday = sqlBirthday != null ? sqlBirthday.toLocalDate() : null;
        String hobbies = rs.getString("hobbies");
        String bio = rs.getString("bio");

        return new User(userId, username, studentId, department, phone, email,
                password, role, status, createdDateTime, gender, birthday, hobbies, bio);
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        UserDao userDao = new UserDao();

        // 1. 测试插入用户（带有新字段）
        System.out.println("=== 测试插入用户 ===");
        User newUser = new User();
        newUser.setUsername("测试用户");
        newUser.setStudentId("20240097"); // 测试前确保数据库里没有这个学号
        newUser.setDepartment("计算机学院");
        newUser.setPhone("13800138099");
        newUser.setEmail("test99@example.com");
        newUser.setPassword("123456");
        newUser.setGender("男");
        newUser.setBirthday(java.time.LocalDate.of(2000, 1, 1));
        newUser.setHobbies("阅读,编程");
        newUser.setBio("这是一个测试账号");

        int result = userDao.insert(newUser);
        System.out.println("插入结果: " + (result > 0 ? "✅ 成功" : "❌ 失败"));

        // 2. 测试分页查询（无条件）
        System.out.println("\n=== 测试分页查询 ===");
        List<User> pageUsers = userDao.findByPage(1, 5, null, null, null);
        System.out.println("第1页用户数: " + pageUsers.size());
        for (User u : pageUsers)
        {
            System.out.println("  - " + u.getUsername() + " (" + u.getStudentId() + ")");
        }

        User testUser = userDao.findByStudentId("20240099");

        // 3. 测试条件查询（查管理员）
        System.out.println("\n=== 测试条件查询(role=admin) ===");
        List<User> adminUsers = userDao.findByPage(1, 10, null, "admin", null);
        for (User u : adminUsers)
        {
            System.out.println("  - " + u.getUsername() + " (" + u.getStudentId() + ")");
        }
    }
}