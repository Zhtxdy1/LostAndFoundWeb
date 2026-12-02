package com.example.lostandfound.service;

import com.example.lostandfound.dao.MessageDao;
import com.example.lostandfound.model.Message;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.util.List;

/**
 * 站内消息服务
 */
public class MessageService
{
    private final MessageDao messageDao = new MessageDao();
    private final LogService logService = new LogService();

    // ========== 发送消息 ==========

    /**
     * 给单个用户发送消息
     */
    public void sendToUser(Integer receiverId, String title, String content)
    {
        if (receiverId == null)
        {
            throw new ServiceException(10001, "接收者ID不能为空");
        }
        if (ValidationUtil.isEmpty(title))
        {
            throw new ServiceException(10001, "消息标题不能为空");
        }
        if (ValidationUtil.isEmpty(content))
        {
            throw new ServiceException(10001, "消息内容不能为空");
        }

        Message message = new Message(receiverId, title.trim(), content.trim());
        int result = messageDao.insert(message);

        if (result <= 0)
        {
            throw new ServiceException(10004, "发送消息失败");
        }

        // 记录日志
        logService.logCustom(null, "SEND_MESSAGE",
                "向用户ID " + receiverId + " 发送消息：" + title);
    }

    /**
     * 给单个用户发送消息（通过 User 对象）
     */
    public void sendToUser(User receiver, String title, String content)
    {
        if (receiver == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }
        sendToUser(receiver.getUserId(), title, content);
    }

    /**
     * 批量发送消息给多个用户
     */
    public int sendToUsers(List<Integer> receiverIds, String title, String content)
    {
        if (receiverIds == null || receiverIds.isEmpty())
        {
            return 0;
        }
        if (ValidationUtil.isEmpty(title) || ValidationUtil.isEmpty(content))
        {
            throw new ServiceException(10001, "消息标题或内容不能为空");
        }

        int count = messageDao.sendBatch(receiverIds, title.trim(), content.trim());
        if (count > 0)
        {
            logService.logCustom(null, "SEND_BATCH_MESSAGE",
                    "向 " + count + " 位用户批量发送消息：" + title);
        }
        return count;
    }

    // ========== 查询收件箱 ==========

    /**
     * 分页查询消息 (支持按已读状态、关键字过滤)
     */
    public List<Message> findByPage(Integer receiverId, Boolean isRead, String keyword, int page, int pageSize)
    {
        return messageDao.findByPage(receiverId, isRead, keyword, page, pageSize);
    }

    /**
     * 根据条件统计消息数量
     */
    public int countByConditions(Integer receiverId, Boolean isRead, String keyword)
    {
        return messageDao.countByConditions(receiverId, isRead, keyword);
    }

    /**
     * 获取某用户的最新 N 条消息
     */
    public List<Message> getLatestMessages(Integer receiverId, int limit)
    {
        return messageDao.findLatestByReceiverId(receiverId, limit);
    }

    /**
     * 根据消息ID查询单条消息
     */
    public Message findById(Integer messageId)
    {
        return messageDao.findById(messageId);
    }

    // ========== 标记已读 ==========

    /**
     * 标记单条消息为已读
     */
    public void markAsRead(Integer messageId)
    {
        if (messageId == null)
        {
            throw new ServiceException(10001, "消息ID不能为空");
        }

        Message existing = messageDao.findById(messageId);
        if (existing == null)
        {
            throw new ServiceException(10003, "消息不存在");
        }

        if (existing.getIsRead() != null && existing.getIsRead())
        {
            return; // 已经是已读状态，直接返回
        }

        int result = messageDao.markAsRead(messageId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "标记已读失败");
        }

        logService.logCustom(null, "MARK_MESSAGE_READ", "标记消息 ID " + messageId + " 为已读");
    }

    /**
     * 一键全部已读
     */
    public int markAllAsRead(Integer receiverId)
    {
        if (receiverId == null)
        {
            throw new ServiceException(10001, "用户ID不能为空");
        }

        int count = messageDao.markAllAsRead(receiverId);
        if (count > 0)
        {
            logService.logCustom(null, "MARK_ALL_READ",
                    "用户 ID " + receiverId + " 一键标记 " + count + " 条消息为已读");
        }
        return count;
    }

    // ========== 统计 ==========

    public int countUnread(Integer receiverId)
    {
        return messageDao.countUnread(receiverId);
    }

    public int countByReceiverId(Integer receiverId)
    {
        return messageDao.countByReceiverId(receiverId);
    }

    public int countAll()
    {
        return messageDao.count();
    }

    // ========== 删除 ==========

    /**
     * 删除单条消息
     */
    public void delete(Integer messageId, User currentUser)
    {
        if (messageId == null)
        {
            throw new ServiceException(10001, "消息ID不能为空");
        }

        Message existing = messageDao.findById(messageId);
        if (existing == null)
        {
            throw new ServiceException(10003, "消息不存在");
        }

        // 权限检查：普通用户只能删除自己的消息，管理员可删除任意
        if (!Constants.ROLE_ADMIN.equals(currentUser.getRole()) && !existing.getReceiverId().equals(currentUser.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能删除自己的消息");
        }

        int result = messageDao.delete(messageId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "删除消息失败");
        }

        logService.logCustom(currentUser, "DELETE_MESSAGE",
                "用户 " + currentUser.getUsername() + " 删除消息 ID " + messageId);
    }

    /**
     * 删除某用户的所有消息
     */
    public int deleteByReceiverId(Integer receiverId)
    {
        if (receiverId == null)
        {
            throw new ServiceException(10001, "用户ID不能为空");
        }

        int count = messageDao.deleteByReceiverId(receiverId);
        if (count > 0)
        {
            logService.logCustom(null, "DELETE_ALL_MESSAGES",
                    "删除用户 ID " + receiverId + " 的所有消息（共 " + count + " 条）");
        }
        return count;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        com.example.lostandfound.dao.UserDao userDao = new com.example.lostandfound.dao.UserDao();
        MessageService service = new MessageService();

        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户（学号: 20240001）");
            return;
        }

        Integer userId = testUser.getUserId();

        System.out.println("=== 测试发送消息 ===");
        try
        {
            service.sendToUser(userId, "系统通知：欢迎使用", "感谢您注册使用校园失物招领管理系统！");
            service.sendToUser(userId, "系统通知：审核通过", "您的寻物启事已通过管理员审核。");
            service.sendToUser(userId, "系统通知：有认领申请", "有人对您的招领启事提交了认领申请。");
            System.out.println("✅ 发送测试消息成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 发送失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 2. 测试分页查询
        System.out.println("\n=== 测试分页查询 ===");
        int total = service.countByConditions(userId, null, null);
        System.out.println("总消息数: " + total);

        List<Message> pageList = service.findByPage(userId, null, null, 1, 2);
        for (Message msg : pageList)
        {
            System.out.println("  - " + msg.getTitle() + " [" + msg.getStatusText() + "]");
        }

        // 3. 测试查询未读消息
        System.out.println("\n=== 测试查询未读消息 ===");
        int unreadTotal = service.countByConditions(userId, false, null);
        System.out.println("未读消息数: " + unreadTotal);

        // 4. 测试标记单条已读
        if (!pageList.isEmpty())
        {
            Integer firstId = pageList.get(0).getMessageId();
            System.out.println("\n=== 测试标记单条已读 (ID: " + firstId + ") ===");
            try
            {
                service.markAsRead(firstId);
                System.out.println("✅ 标记成功");
                System.out.println("剩余未读数: " + service.countByConditions(userId, false, null));
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 标记失败: " + e.getMessage());
            }
        }

        // 5. 测试一键全部已读
        System.out.println("\n=== 测试一键全部已读 ===");
        int markAllCount = service.markAllAsRead(userId);
        System.out.println("标记了 " + markAllCount + " 条消息为已读");
        System.out.println("最终未读数: " + service.countUnread(userId));

        // 6. 测试关键字搜索
        System.out.println("\n=== 测试关键字搜索 (关键字: 审核) ===");
        int searchTotal = service.countByConditions(userId, null, "审核");
        System.out.println("搜索结果数: " + searchTotal);

        // 7. 测试权限拦截 (普通用户尝试删除不属于自己的消息)
        System.out.println("\n=== 测试权限拦截 ===");
        if (!pageList.isEmpty())
        {
            Integer firstId = pageList.get(0).getMessageId();
            // 伪造一个不是接收者的用户
            User fakeUser = new User();
            fakeUser.setUserId(9999);
            fakeUser.setRole("user");
            fakeUser.setUsername("路人甲");

            try
            {
                service.delete(firstId, fakeUser);
                System.out.println("❌ 测试失败：非本人成功删除了消息");
            }
            catch (ServiceException e)
            {
                System.out.println("✅ 成功拦截无权限操作: " + e.getMessage() + " (Code: " + e.getCode() + ")");
            }
        }

        // 8. 清理测试数据
        System.out.println("\n=== 清理测试数据 ===");
        List<Message> allMessages = service.findByPage(userId, null, null, 1, 100);
        int deletedCount = 0;
        for (Message msg : allMessages)
        {
            if (msg.getTitle().contains("系统通知"))
            {
                try
                {
                    service.delete(msg.getMessageId(), testUser);
                    deletedCount++;
                }
                catch (ServiceException e)
                {
                    System.out.println("删除测试数据失败,请检查相关函数"+ e.getMessage());
                }
            }
        }
        System.out.println("已清理 " + deletedCount + " 条测试消息");
        System.out.println("\n最终用户消息数: " + service.countByReceiverId(userId));
        System.out.println("\n测试完成！");
    }
}