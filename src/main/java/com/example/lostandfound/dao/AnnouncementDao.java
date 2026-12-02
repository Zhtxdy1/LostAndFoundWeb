package com.example.lostandfound.dao;

import com.example.lostandfound.model.Announcement;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 公告数据访问层
 * 负责 announcements 表的所有 CRUD 操作
 */
public class AnnouncementDao
{
    // ========== 插入 ==========

    /**
     * 插入公告（管理员发布公告）
     * @param announcement 公告对象（不含 announcementId）
     * @return 受影响的行数（1=成功，0=失败）
     */
    public int insert(Announcement announcement)
    {
        String sql = "INSERT INTO announcements (user_id, title, content) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, announcement.getUserId());
            pstmt.setString(2, announcement.getTitle());
            pstmt.setString(3, announcement.getContent());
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
     * 根据ID查询公告（含发布者姓名）
     * @param announcementId 公告ID
     * @return Announcement 对象
     */
    public Announcement findById(Integer announcementId)
    {
        String sql = "SELECT a.*, u.username " +
                "FROM announcements a " +
                "LEFT JOIN users u ON a.user_id = u.user_id " +
                "WHERE a.announcement_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, announcementId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractAnnouncementWithAssoc(rs);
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
     * 查询最新的 N 条公告（用于首页展示）
     * @param limit 条数
     * @return 公告列表
     */
    public List<Announcement> findLatest(int limit)
    {
        String sql = "SELECT a.*, u.username " +
                "FROM announcements a " +
                "LEFT JOIN users u ON a.user_id = u.user_id " +
                "ORDER BY a.created_at DESC " +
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

    /**
     * 分页查询公告 (含关键字搜索，用于后台管理)
     */
    public List<Announcement> findByPage(String keyword, int page, int pageSize)
    {
        StringBuilder sql = new StringBuilder(
                "SELECT a.*, u.username " +
                        "FROM announcements a " +
                        "LEFT JOIN users u ON a.user_id = u.user_id " +
                        "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (a.title LIKE ? OR a.content LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }

        // 强制 SQL 分页
        sql.append(" ORDER BY a.created_at DESC LIMIT ? OFFSET ?");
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

    // ========== 更新 ==========

    /**
     * 更新公告（修改标题和内容）
     * @param announcement 公告对象（必须包含 announcementId）
     * @return 受影响的行数
     */
    public int update(Announcement announcement)
    {
        String sql = "UPDATE announcements SET title = ?, content = ? WHERE announcement_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, announcement.getTitle());
            pstmt.setString(2, announcement.getContent());
            pstmt.setInt(3, announcement.getAnnouncementId());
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
     * 删除公告（物理删除）
     * @param announcementId 公告ID
     * @return 受影响的行数
     */
    public int delete(Integer announcementId)
    {
        String sql = "DELETE FROM announcements WHERE announcement_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, announcementId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除某管理员的所有公告
     * @param userId 管理员ID
     * @return 受影响的行数
     */
    public int deleteByUserId(Integer userId)
    {
        String sql = "DELETE FROM announcements WHERE user_id = ?";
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
     * 统计公告总数
     */
    public int count()
    {
        String sql = "SELECT COUNT(*) FROM announcements";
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
     * 根据条件统计公告数量 (用于分页)
     */
    public int countByConditions(String keyword)
    {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM announcements WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append(" AND (title LIKE ? OR content LIKE ?)");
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

    private Announcement extractAnnouncementWithAssoc(ResultSet rs) throws SQLException
    {
        Announcement announcement = new Announcement();
        announcement.setAnnouncementId(rs.getInt("announcement_id"));
        announcement.setUserId(rs.getInt("user_id"));
        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
        {
            announcement.setCreatedAt(createdAt.toLocalDateTime());
        }

        announcement.setUsername(rs.getString("username"));

        return announcement;
    }

    private List<Announcement> queryWithAssoc(String sql)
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

    private List<Announcement> extractListWithAssoc(ResultSet rs) throws SQLException
    {
        List<Announcement> list = new ArrayList<>();
        while (rs.next())
        {
            list.add(extractAnnouncementWithAssoc(rs));
        }
        return list;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        AnnouncementDao dao = new AnnouncementDao();
        UserDao userDao = new UserDao();

        User adminUser = userDao.findByStudentId("20240001");
        if (adminUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户");
            return;
        }

        // 1. 测试插入公告
        System.out.println("=== 测试插入公告 ===");
        Announcement newAnn = new Announcement(
                adminUser.getUserId(),
                "系统维护通知",
                "本系统将于本周六凌晨2:00-4:00进行维护，届时将无法访问。"
        );
        dao.insert(newAnn);

        Announcement newAnn2 = new Announcement(
                adminUser.getUserId(),
                "失物招领中心温馨提示",
                "近期图书馆捡到较多书籍，请丢失的同学携带学生证前往认领。"
        );
        dao.insert(newAnn2);
        System.out.println("✅ 插入测试数据完成");

        // 2. 测试分页查询 (无条件，第1页，每页1条)
        System.out.println("\n=== 测试分页查询 (第1页，每页1条) ===");
        int total = dao.countByConditions(null);
        System.out.println("总记录数: " + total);

        List<Announcement> pageList = dao.findByPage(null, 1, 1);
        for (Announcement ann : pageList)
        {
            System.out.println("  - " + ann.getTitle() + " | 发布者:" + ann.getUsername());
        }

        // 3. 测试关键字查询
        System.out.println("\n=== 测试关键字查询 (关键字: 维护) ===");
        int searchTotal = dao.countByConditions("维护");
        System.out.println("搜索结果数: " + searchTotal);

        List<Announcement> searchList = dao.findByPage("维护", 1, 10);
        for (Announcement ann : searchList)
        {
            System.out.println("  - " + ann.getTitle());
        }

        // 4. 测试首页最新公告
        System.out.println("\n=== 测试首页最新公告 (Limit 2) ===");
        List<Announcement> latestList = dao.findLatest(2);
        for (Announcement ann : latestList)
        {
            System.out.println("  - " + ann.getTitle());
        }

        System.out.println("\n测试完成！");
    }
}