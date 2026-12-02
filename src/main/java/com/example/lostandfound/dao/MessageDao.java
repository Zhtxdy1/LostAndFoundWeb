package com.example.lostandfound.dao;

import com.example.lostandfound.model.Message;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 站内消息数据访问层
 * 负责 messages 表的所有 CRUD 操作
 */
public class MessageDao {
    // ========== 插入 ==========

    /**
     * 插入消息（发送消息）
     *
     * @param message 消息对象（不含 messageId）
     * @return 受影响的行数（1=成功，0=失败）
     */
    public int insert(Message message) {
        String sql = "INSERT INTO messages (receiver_id, title, content) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, message.getReceiverId());
            pstmt.setString(2, message.getTitle());
            pstmt.setString(3, message.getContent());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 便捷方法：给单个用户发送消息
     *
     * @param receiverId 接收者ID
     * @param title      消息标题
     * @param content    消息内容
     * @return 是否成功
     */
    public boolean send(Integer receiverId, String title, String content) {
        Message msg = new Message(receiverId, title, content);
        return insert(msg) > 0;
    }

    /**
     * 批量发送消息（给多个用户）
     *
     * @param receiverIds 接收者ID列表
     * @param title       消息标题
     * @param content     消息内容
     * @return 成功发送的数量
     */
    public int sendBatch(List<Integer> receiverIds, String title, String content) {
        if (receiverIds == null || receiverIds.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (Integer receiverId : receiverIds) {
            if (send(receiverId, title, content)) {
                successCount++;
            }
        }
        return successCount;
    }

    // ========== 查询 ==========

    /**
     * 根据ID查询消息（含关联字段）
     *
     * @param messageId 消息ID
     * @return Message 对象
     */
    public Message findById(Integer messageId) {
        String sql = "SELECT m.*, u.username AS receiver_username, u.student_id AS receiver_student_id " +
                "FROM messages m " +
                "LEFT JOIN users u ON m.receiver_id = u.user_id " +
                "WHERE m.message_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, messageId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractMessageWithAssoc(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 分页查询消息 (支持按接收者、已读状态、关键字过滤)
     */
    public List<Message> findByPage(Integer receiverId, Boolean isRead, String keyword, int page, int pageSize) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.*, u.username AS receiver_username, u.student_id AS receiver_student_id " +
                        "FROM messages m " +
                        "LEFT JOIN users u ON m.receiver_id = u.user_id " +
                        "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (receiverId != null) {
            sql.append(" AND m.receiver_id = ?");
            params.add(receiverId);
        }
        if (isRead != null) {
            sql.append(" AND m.is_read = ?");
            params.add(isRead ? 1 : 0);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (m.title LIKE ? OR m.content LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }

        // 强制 SQL 分页
        sql.append(" ORDER BY m.created_at DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                return extractListWithAssoc(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 查询最新的 N 条消息（用于消息通知弹窗）
     *
     * @param receiverId 接收者ID
     * @param limit      条数
     * @return 消息列表
     */
    public List<Message> findLatestByReceiverId(Integer receiverId, int limit) {
        String sql = "SELECT m.*, u.username AS receiver_username, u.student_id AS receiver_student_id " +
                "FROM messages m " +
                "LEFT JOIN users u ON m.receiver_id = u.user_id " +
                "WHERE m.receiver_id = ? " +
                "ORDER BY m.created_at DESC " +
                "LIMIT ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            pstmt.setInt(2, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                return extractListWithAssoc(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== 更新 ==========

    /**
     * 标记单条消息为已读
     *
     * @param messageId 消息ID
     * @return 受影响的行数
     */
    public int markAsRead(Integer messageId) {
        String sql = "UPDATE messages SET is_read = 1 WHERE message_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, messageId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 标记某用户的所有消息为已读（一键已读）
     *
     * @param receiverId 接收者ID
     * @return 受影响的行数
     */
    public int markAllAsRead(Integer receiverId) {
        String sql = "UPDATE messages SET is_read = 1 WHERE receiver_id = ? AND is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 删除 ==========

    /**
     * 删除消息（物理删除）
     *
     * @param messageId 消息ID
     * @return 受影响的行数
     */
    public int delete(Integer messageId) {
        String sql = "DELETE FROM messages WHERE message_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, messageId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除某用户的所有消息
     *
     * @param receiverId 接收者ID
     * @return 受影响的行数
     */
    public int deleteByReceiverId(Integer receiverId) {
        String sql = "DELETE FROM messages WHERE receiver_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 删除指定日期之前的消息（数据清理）
     *
     * @param before 此时间之前的消息将被删除
     * @return 受影响的行数
     */
    public int deleteBefore(LocalDateTime before) {
        String sql = "DELETE FROM messages WHERE created_at < ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(before));
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ========== 统计 ==========

    /**
     * 统计某用户的未读消息数量（核心方法：用于红点提示）
     *
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    public int countUnread(Integer receiverId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 统计某用户的总消息数量
     *
     * @param receiverId 接收者ID
     * @return 总消息数量
     */
    public int countByReceiverId(Integer receiverId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 统计所有消息总数
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM messages";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 根据条件统计消息数量 (用于分页)
     */
    public int countByConditions(Integer receiverId, Boolean isRead, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM messages WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (receiverId != null) {
            sql.append(" AND receiver_id = ?");
            params.add(receiverId);
        }
        if (isRead != null) {
            sql.append(" AND is_read = ?");
            params.add(isRead ? 1 : 0);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR content LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ========== 内部辅助方法 ==========

    private Message extractMessageWithAssoc(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setMessageId(rs.getInt("message_id"));
        message.setReceiverId(rs.getInt("receiver_id"));
        message.setTitle(rs.getString("title"));
        message.setContent(rs.getString("content"));
        message.setIsRead(rs.getBoolean("is_read"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            message.setCreatedAt(createdAt.toLocalDateTime());
        }

        message.setReceiverUsername(rs.getString("receiver_username"));
        message.setReceiverStudentId(rs.getString("receiver_student_id"));

        return message;
    }

    private List<Message> extractListWithAssoc(ResultSet rs) throws SQLException {
        List<Message> list = new ArrayList<>();
        while (rs.next()) {
            list.add(extractMessageWithAssoc(rs));
        }
        return list;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args) {
        MessageDao dao = new MessageDao();
        UserDao userDao = new UserDao();

        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null) {
            System.out.println("❌ 请先运行 UserDao 创建测试用户");
            return;
        }

        Integer receiverId = testUser.getUserId();

        // 1. 测试发送多条消息
        System.out.println("=== 测试发送消息 ===");
        dao.send(receiverId, "系统通知：寻物启事已通过审核", "您发布的寻物启事已通过管理员审核。");
        dao.send(receiverId, "系统通知：有新的认领申请", "用户对您发布的招领启事提交了认领申请。");
        dao.send(receiverId, "系统通知：智能匹配提醒", "系统检测到与您寻物信息高度匹配的招领。");
        dao.send(receiverId, "管理员回复：您的留言已处理", "感谢您的建议，我们将在下个版本评估。");
        System.out.println("✅ 插入测试数据完成");

        // 2. 测试分页查询 (查全部)
        System.out.println("\n=== 测试分页查询 (全部) ===");
        int total = dao.countByConditions(receiverId, null, null);
        System.out.println("总消息数: " + total);

        List<Message> pageList = dao.findByPage(receiverId, null, null, 1, 2);
        for (Message msg : pageList) {
            System.out.println("  - " + msg.getTitle() + " [" + msg.getStatusText() + "]");
        }

        // 3. 测试查询未读消息
        System.out.println("\n=== 测试查询未读消息 ===");
        int unreadTotal = dao.countByConditions(receiverId, false, null);
        System.out.println("未读消息数: " + unreadTotal);

        List<Message> unreadList = dao.findByPage(receiverId, false, null, 1, 10);
        for (Message msg : unreadList) {
            System.out.println("  - " + msg.getTitle() + " (未读)");
        }

        // 4. 测试标记单条消息为已读
        if (!pageList.isEmpty()) {
            Integer firstId = pageList.get(0).getMessageId();
            System.out.println("\n=== 测试标记单条消息为已读 (ID: " + firstId + ") ===");
            dao.markAsRead(firstId);

            // 再次统计未读
            System.out.println("标记后未读消息数: " + dao.countByConditions(receiverId, false, null));
        }

        // 5. 测试查询关键字搜索
        System.out.println("\n=== 测试关键字搜索 (关键字: 审核) ===");
        int searchTotal = dao.countByConditions(receiverId, null, "审核");
        System.out.println("搜索结果数: " + searchTotal);

        List<Message> searchList = dao.findByPage(receiverId, null, "审核", 1, 10);
        for (Message msg : searchList) {
            System.out.println("  - " + msg.getTitle());
        }

        // 6. 测试一键全部已读
        System.out.println("\n=== 测试一键全部已读 ===");
        int markAllResult = dao.markAllAsRead(receiverId);
        System.out.println("标记全部已读: " + markAllResult + " 条消息已读");
        System.out.println("最终未读消息数: " + dao.countUnread(receiverId));

        System.out.println("\n测试完成！");
    }
}
