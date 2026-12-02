package com.example.lostandfound.dao;

import com.example.lostandfound.model.ClaimApplication;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 认领申请数据访问层
 * 负责 claim_applications 表的所有 CRUD 操作
 */
public class ClaimApplicationDao
{
    // ========== 插入 ==========

    /**
     * 插入认领申请（失主申请认领）
     * @param application 认领申请对象（不含 claimId）
     * @return 受影响的行数（1=成功，0=失败）
     */
    public int insert(ClaimApplication application)
    {
        String sql = "INSERT INTO claim_applications (user_id, found_id, claim_description, status) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, application.getUserId());
            pstmt.setInt(2, application.getFoundId());
            pstmt.setString(3, application.getClaimDescription());
            pstmt.setString(4, application.getStatus() != null ? application.getStatus() : ClaimApplication.STATUS_PENDING);

            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            // 可能违反唯一约束（同一用户对同一招领只能申请一次）
            if (e.getMessage().contains("Duplicate entry"))
            {
                System.err.println("您已对该物品提交过认领申请，请等待审核");
            }
            else
            {
                e.printStackTrace();
            }
            return 0;
        }
    }

    // ========== 查询 ==========

    /**
     * 根据ID查询认领申请（含关联字段）
     * @param claimId 申请ID
     * @return ClaimApplication 对象
     */
    public ClaimApplication findById(Integer claimId)
    {
        String sql = "SELECT ca.*, " +
                "u.username, u.student_id, u.phone, " +
                "fi.item_name, fi.found_location, fi.storage_location, " +
                "fi.image_path AS found_image_path, fi.contact_info AS found_contact_info, fi.status AS found_status," +
                "c.category_name " +
                "FROM claim_applications ca " +
                "LEFT JOIN users u ON ca.user_id = u.user_id " +
                "LEFT JOIN found_items fi ON ca.found_id = fi.found_id "+
                "LEFT JOIN categories c ON fi.category_id = c.category_id " +
                "WHERE ca.claim_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, claimId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractClaimWithAssoc(rs);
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
     * 分页查询认领申请 (含多条件过滤，支持管理员审核/我的认领/某招领的列表)
     */
    public List<ClaimApplication> findByPage(Integer userId, Integer foundId, String status, int page, int pageSize)
    {
        StringBuilder sql = new StringBuilder(
                "SELECT ca.*, " +
                        "u.username, u.student_id, u.phone, " +
                        "fi.item_name, fi.found_location, fi.storage_location, " +
                        "fi.image_path AS found_image_path, fi.contact_info AS found_contact_info, fi.status AS found_status, " +
                        "c.category_name " +
                        "FROM claim_applications ca " +
                        "LEFT JOIN users u ON ca.user_id = u.user_id " +
                        "LEFT JOIN found_items fi ON ca.found_id = fi.found_id " +
                        "LEFT JOIN categories c ON fi.category_id = c.category_id " +
                        "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND ca.user_id = ?");
            params.add(userId);
        }
        if (foundId != null)
        {
            sql.append(" AND ca.found_id = ?");
            params.add(foundId);
        }
        if (status != null && !status.trim().isEmpty())
        {
            sql.append(" AND ca.status = ?");
            params.add(status);
        }

        // 强制 SQL 分页
        sql.append(" ORDER BY ca.created_at DESC LIMIT ? OFFSET ?");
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
     * 查询某个用户对某条招领的申请（用于防止重复申请）
     * @param userId 用户ID
     * @param foundId 招领ID
     * @return ClaimApplication 对象，不存在则返回 null
     */
    public ClaimApplication findByUserAndFound(Integer userId, Integer foundId)
    {
        String sql = "SELECT ca.*, " +
                "u.username, u.student_id, u.phone, " +
                "fi.item_name, fi.found_location, fi.storage_location, " +
                "fi.image_path AS found_image_path, fi.contact_info AS found_contact_info, fi.status AS found_status," +
                "c.category_name " +
                "FROM claim_applications ca " +
                "LEFT JOIN users u ON ca.user_id = u.user_id " +
                "LEFT JOIN found_items fi ON ca.found_id = fi.found_id " +
                "LEFT JOIN categories c ON fi.category_id = c.category_id " +
                "WHERE ca.user_id = ? AND ca.found_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, foundId);
            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return extractClaimWithAssoc(rs);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return null;
    }

    // ========== 更新 ==========

    /**
     * 审核认领申请（通过或驳回）
     * @param claimId 申请ID
     * @param approved true=通过, false=驳回
     * @return 受影响的行数
     */
    /**
     * 审核认领申请（支持事务：由外部传入 Connection）
     */
    public int audit(Connection conn, Integer claimId, boolean approved) throws SQLException
    {
        String status = approved ? ClaimApplication.STATUS_APPROVED : ClaimApplication.STATUS_REJECTED;
        String sql = "UPDATE claim_applications SET status = ? WHERE claim_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, status);
            pstmt.setInt(2, claimId);
            return pstmt.executeUpdate();
        }
    }


    /**
     * 批量审核同一招领下的所有待审核申请（其中一个通过，其他驳回）
     * @param approvedClaimId 通过的申请ID
     * @param foundId 招领ID
     * @return 成功更新的数量
     */
    /**
     * 批量驳回同一招领下的其他待审核申请（支持事务：由外部传入 Connection）
     */
    public int batchRejectOthers(Connection conn, Integer approvedClaimId, Integer foundId) throws SQLException
    {
        String sql = "UPDATE claim_applications SET status = ? " +
                "WHERE found_id = ? AND status = ? AND claim_id != ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, ClaimApplication.STATUS_REJECTED);
            pstmt.setInt(2, foundId);
            pstmt.setString(3, ClaimApplication.STATUS_PENDING);
            pstmt.setInt(4, approvedClaimId);
            return pstmt.executeUpdate();
        }
    }

    // ========== 删除 ==========

    /**
     * 删除认领申请（物理删除）
     * @param claimId 申请ID
     * @return 受影响的行数
     */
    public int delete(Integer claimId)
    {
        String sql = "DELETE FROM claim_applications WHERE claim_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, claimId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除某用户的所有认领申请
     * @param userId 用户ID
     * @return 受影响的行数
     */
    public int deleteByUserId(Integer userId)
    {
        String sql = "DELETE FROM claim_applications WHERE user_id = ?";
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
     * 删除某条招领下的所有认领申请
     * @param foundId 招领ID
     * @return 受影响的行数
     */
    public int deleteByFoundId(Integer foundId)
    {
        String sql = "DELETE FROM claim_applications WHERE found_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, foundId);
            return pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 统计 ==========

    public int count()
    {
        String sql = "SELECT COUNT(*) FROM claim_applications";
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

    public int countByStatus(String status)
    {
        String sql = "SELECT COUNT(*) FROM claim_applications WHERE status = ?";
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
     * 统计某条招领的认领申请总数
     */
    public int countByFoundId(Integer foundId)
    {
        String sql = "SELECT COUNT(*) FROM claim_applications WHERE found_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, foundId);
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
     * 按时间范围统计认领申请数量
     * @param start 开始时间（包含）
     * @param end 结束时间（不包含）
     * @return 数量
     */
    public int countByDateRange(LocalDateTime start, LocalDateTime end)
    {
        String sql = "SELECT COUNT(*) FROM claim_applications WHERE created_at >= ? AND created_at < ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setTimestamp(1, Timestamp.valueOf(start));
            pstmt.setTimestamp(2, Timestamp.valueOf(end));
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
     * 按时间范围和状态统计认领申请数量
     * @param start 开始时间（包含）
     * @param end 结束时间（不包含）
     * @param status 状态值
     * @return 数量
     */
    public int countByDateRangeAndStatus(LocalDateTime start, LocalDateTime end, String status)
    {
        String sql = "SELECT COUNT(*) FROM claim_applications WHERE created_at >= ? AND created_at < ? AND status = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setTimestamp(1, Timestamp.valueOf(start));
            pstmt.setTimestamp(2, Timestamp.valueOf(end));
            pstmt.setString(3, status);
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
     * 根据条件统计认领申请数量 (用于分页)
     */
    public int countByConditions(Integer userId, Integer foundId, String status)
    {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM claim_applications WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null)
        {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }
        if (foundId != null)
        {
            sql.append(" AND found_id = ?");
            params.add(foundId);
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

    // ========== 内部辅助方法 ==========

    private ClaimApplication extractClaimWithAssoc(ResultSet rs) throws SQLException
    {
        ClaimApplication app = new ClaimApplication();
        app.setClaimId(rs.getInt("claim_id"));
        app.setUserId(rs.getInt("user_id"));
        app.setFoundId(rs.getInt("found_id"));
        app.setClaimDescription(rs.getString("claim_description"));
        app.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
        {
            app.setCreatedAt(createdAt.toLocalDateTime());
        }

        // 关联字段
        app.setUsername(rs.getString("username"));
        app.setStudentId(rs.getString("student_id"));
        app.setPhone(rs.getString("phone"));
        app.setItemName(rs.getString("item_name"));
        app.setCategoryName(rs.getString("category_name"));
        app.setFoundLocation(rs.getString("found_location"));
        app.setStorageLocation(rs.getString("storage_location"));
        app.setFoundImagePath(rs.getString("found_image_path"));
        app.setFoundContactInfo(rs.getString("found_contact_info"));
        app.setFoundStatus(rs.getString("found_status"));

        return app;
    }

    private List<ClaimApplication> queryWithAssoc(String sql)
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

    private List<ClaimApplication> extractListWithAssoc(ResultSet rs) throws SQLException
    {
        List<ClaimApplication> list = new ArrayList<>();
        while (rs.next())
        {
            list.add(extractClaimWithAssoc(rs));
        }
        return list;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args) throws Exception
    {
        ClaimApplicationDao dao = new ClaimApplicationDao();
        UserDao userDao = new UserDao();
        FoundItemDao foundItemDao = new FoundItemDao();

        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户");
            return;
        }

        // 找一个招领
        List<FoundItem> foundItems = foundItemDao.findByPage(null, null, null, null, null, null, FoundItem.STATUS_APPROVED, 1, 1);
        if (foundItems.isEmpty())
        {
            System.out.println("❌ 请先运行 FoundItemDao 创建并审核通过至少一条招领");
            return;
        }
        Integer foundId = foundItems.get(0).getFoundId();

        // 1. 测试插入认领申请
        System.out.println("=== 测试插入认领申请 ===");
        ClaimApplication newApp = new ClaimApplication(
                testUser.getUserId(),
                foundId,
                "我的物品特征描述..."
        );
        int result = dao.insert(newApp);
        System.out.println("插入结果: " + (result > 0 ? "✅ 成功" : "❌ 失败（可能已存在）"));

        // 2. 测试分页查询 (查全部)
        System.out.println("\n=== 测试分页查询 (全部) ===");
        int total = dao.countByConditions(null, null, null);
        System.out.println("总记录数: " + total);

        List<ClaimApplication> pageList = dao.findByPage(null, null, null, 1, 5);
        for (ClaimApplication app : pageList)
        {
            System.out.println("  - ID:" + app.getClaimId() +
                    " | 申请人:" + app.getUsername() +
                    " | 物品:" + app.getItemName() +
                    " | 状态:" + app.getStatusText());
        }

        // 3. 测试事务联动审核（模拟 Service 层）
        if (!pageList.isEmpty())
        {
            Integer claimId = pageList.get(0).getClaimId();
            System.out.println("\n=== 测试带事务的审核 ===");
            Connection conn = null;
            try
            {
                conn = DBUtil.getConnection();
                conn.setAutoCommit(false); // 开启事务

                // 1. 更新申请状态
                dao.audit(conn, claimId, true);
                // 2. 更新招领状态为 claimed
                String updateFoundSql = "UPDATE found_items SET status = 'claimed' WHERE found_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateFoundSql))
                {
                    pstmt.setInt(1, foundId);
                    pstmt.executeUpdate();
                }
                // 3. 批量驳回其他申请
                dao.batchRejectOthers(conn, claimId, foundId);

                conn.commit(); // 提交事务
                System.out.println("✅ 审核事务提交成功");
            }
            catch (Exception e)
            {
                if (conn != null)
                {
                    conn.rollback();
                }
                System.out.println("❌ 审核事务回滚: " + e.getMessage());
            }
            finally
            {
                if (conn != null)
                {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            }
        }

        System.out.println("\n测试完成！");
    }
}