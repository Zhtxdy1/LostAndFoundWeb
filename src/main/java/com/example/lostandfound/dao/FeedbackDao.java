package com.example.lostandfound.dao;

import com.example.lostandfound.model.Feedback;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 留言反馈数据访问层
 * 负责 feedbacks 表的所有 CRUD 操作
 */
public class FeedbackDao
{
    // ========== 插入 ==========

    /**
     * 插入反馈（用户提交留言）
     * @param feedback 反馈对象（不含 feedbackId）
     * @return 受影响的行数（1=成功，0=失败）
     */
    public int insert(Feedback feedback)
    {
        String sql = "INSERT INTO feedbacks (user_id, content, status) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, feedback.getUserId());
            pstmt.setString(2, feedback.getContent());
            pstmt.setString(3, feedback.getStatus() != null ? feedback.getStatus() : Feedback.STATUS_UNREAD);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 查询 ==========

    /**
     * 根据ID查询反馈（含关联字段）
     * @param feedbackId 反馈ID
     * @return Feedback 对象
     */
    public Feedback findById(Integer feedbackId)
    {
        String sql = "SELECT f.*, u.username, u.student_id, u.phone " +
                "FROM feedbacks f " +
                "LEFT JOIN users u ON f.user_id = u.user_id " +
                "WHERE f.feedback_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, feedbackId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractFeedbackWithAssoc(rs);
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
     * 分页查询反馈 (含多条件过滤)
     */
    public List<Feedback> findByPage(Integer userId, String status, String keyword, int page, int pageSize)
    {
        StringBuilder sql = new StringBuilder(
                "SELECT f.*, u.username, u.student_id, u.phone " +
                        "FROM feedbacks f " +
                        "LEFT JOIN users u ON f.user_id = u.user_id " +
                        "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND f.user_id = ?");
            params.add(userId);
        }
        if (status != null && !status.trim().isEmpty())
        {
            sql.append(" AND f.status = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (f.content LIKE ? OR f.reply_content LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }

        // 强制 SQL 分页
        sql.append(" ORDER BY f.created_at DESC LIMIT ? OFFSET ?");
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
     * 查询最新的 N 条反馈（用于管理员仪表盘）
     * @param limit 条数
     * @return 反馈列表
     */
    public List<Feedback> findLatest(int limit)
    {
        String sql = "SELECT f.*, u.username, u.student_id, u.phone " +
                "FROM feedbacks f " +
                "LEFT JOIN users u ON f.user_id = u.user_id " +
                "ORDER BY f.created_at DESC " +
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

    // ========== 更新 ==========

    /**
     * 更新反馈状态（管理员标记为已回复）
     * @param feedbackId 反馈ID
     * @param status 状态值（replied）
     * @return 受影响的行数
     */
    public int updateStatus(Integer feedbackId, String status)
    {
        String sql = "UPDATE feedbacks SET status = ? WHERE feedback_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, status);
            pstmt.setInt(2, feedbackId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }


    /**
     * 管理员回复反馈 (同时更新回复内容和状态)
     */
    public int reply(Integer feedbackId, String replyContent)
    {
        String sql = "UPDATE feedbacks SET reply_content = ?, status = ? WHERE feedback_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, replyContent);
            pstmt.setString(2, Feedback.STATUS_REPLIED);
            pstmt.setInt(3, feedbackId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }


    /**
     * 更新反馈内容（如需要修改，一般用于管理员修正）
     * @param feedback 反馈对象（必须包含 feedbackId）
     * @return 受影响的行数
     */
    public int update(Feedback feedback)
    {
        String sql = "UPDATE feedbacks SET content = ? WHERE feedback_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, feedback.getContent());
            pstmt.setInt(2, feedback.getFeedbackId());
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 删除 ==========

    /**
     * 删除反馈（物理删除）
     * @param feedbackId 反馈ID
     * @return 受影响的行数
     */
    public int delete(Integer feedbackId)
    {
        String sql = "DELETE FROM feedbacks WHERE feedback_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, feedbackId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除某用户的所有反馈
     * @param userId 用户ID
     * @return 受影响的行数
     */
    public int deleteByUserId(Integer userId)
    {
        String sql = "DELETE FROM feedbacks WHERE user_id = ?";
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

    // ========== 统计 ==========

    /**
     * 统计反馈总数
     */
    public int count()
    {
        String sql = "SELECT COUNT(*) FROM feedbacks";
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
     * 按状态统计反馈数量
     */
    public int countByStatus(String status)
    {
        String sql = "SELECT COUNT(*) FROM feedbacks WHERE status = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, status);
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
     * 统计未读（待回复）反馈数量
     */
    public int countUnread()
    {
        return countByStatus(Feedback.STATUS_UNREAD);
    }

    /**
     * 统计某用户提交的反馈数量
     */
    public int countByUserId(Integer userId)
    {
        String sql = "SELECT COUNT(*) FROM feedbacks WHERE user_id = ?";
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
     * 根据条件统计反馈数量 (用于分页)
     */
    public int countByConditions(Integer userId, String status, String keyword)
    {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM feedbacks WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }
        if (status != null && !status.trim().isEmpty())
        {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (content LIKE ? OR reply_content LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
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

    private Feedback extractFeedbackWithAssoc(ResultSet rs) throws SQLException
    {
        Feedback feedback = new Feedback();
        feedback.setFeedbackId(rs.getInt("feedback_id"));
        feedback.setUserId(rs.getInt("user_id"));
        feedback.setContent(rs.getString("content"));
        feedback.setStatus(rs.getString("status"));
        feedback.setReplyContent(rs.getString("reply_content"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
        {
            feedback.setCreatedAt(createdAt.toLocalDateTime());
        }

        feedback.setUsername(rs.getString("username"));
        feedback.setStudentId(rs.getString("student_id"));
        feedback.setPhone(rs.getString("phone"));

        return feedback;
    }

    private List<Feedback> queryWithAssoc(String sql)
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

    private List<Feedback> extractListWithAssoc(ResultSet rs) throws SQLException
    {
        List<Feedback> list = new ArrayList<>();
        while (rs.next())
        {
            list.add(extractFeedbackWithAssoc(rs));
        }
        return list;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        FeedbackDao dao = new FeedbackDao();
        UserDao userDao = new UserDao();

        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户");
            return;
        }

        // 1. 测试插入反馈
        System.out.println("=== 测试插入反馈 ===");
        for (int i = 1; i <= 3; i++)
        {
            Feedback fb = new Feedback(
                    testUser.getUserId(),
                    "测试反馈内容 " + i + "：这是一个测试留言。"
            );
            dao.insert(fb);
        }
        System.out.println("✅ 插入测试数据完成");

        // 2. 测试分页查询 (全部)
        System.out.println("\n=== 测试分页查询 (全部) ===");
        int total = dao.countByConditions(null, null, null);
        System.out.println("总记录数: " + total);

        List<Feedback> pageList = dao.findByPage(null, null, null, 1, 2);
        for (Feedback f : pageList)
        {
            System.out.println("  - ID:" + f.getFeedbackId() +
                    " | 提交者:" + f.getUsername() +
                    " | 状态:" + f.getStatusText());
        }

        // 3. 测试关键字查询
        System.out.println("\n=== 测试关键字查询 (关键字: 内容 1) ===");
        int searchTotal = dao.countByConditions(null, null, "内容 1");
        System.out.println("搜索结果数: " + searchTotal);

        List<Feedback> searchList = dao.findByPage(null, null, "内容 1", 1, 10);
        for (Feedback f : searchList)
        {
            System.out.println("  - " + f.getContentSummary());
        }

        // 4. 测试回复功能 (同时更新内容和状态)
        if (!pageList.isEmpty())
        {
            Integer firstId = pageList.get(0).getFeedbackId();
            System.out.println("\n=== 测试回复反馈 (ID: " + firstId + ") ===");
            int replyResult = dao.reply(firstId, "已收到您的反馈，我们会尽快改进！");
            System.out.println("回复结果: " + (replyResult > 0 ? "✅ 成功" : "❌ 失败"));

            // 验证
            Feedback updated = dao.findById(firstId);
            if (updated != null)
            {
                System.out.println("回复后状态: " + updated.getStatusText());
                System.out.println("回复内容: " + updated.getReplyContent());
            }
        }

        System.out.println("\n测试完成！");
    }
}