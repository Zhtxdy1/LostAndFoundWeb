package com.example.lostandfound.service;

import com.example.lostandfound.dao.LostItemDao;
import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 寻物启事服务
 */
public class LostItemService
{
    private final LostItemDao lostItemDao = new LostItemDao();
    private final LogService logService = new LogService();
    private final MessageService messageService = new MessageService();

    // ========== 发布寻物 ==========

    /**
     * 发布寻物启事
     */
    public void publishLost(User publisher, LostItem lostItem)
    {
        if (publisher == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (lostItem == null)
        {
            throw new ServiceException(10001, "寻物信息不能为空");
        }

        lostItem.setUserId(publisher.getUserId());
        lostItem.setStatus(LostItem.STATUS_PENDING);

        int result = lostItemDao.insert(lostItem);
        if (result <= 0)
        {
            throw new ServiceException(10004, "发布寻物失败");
        }

        // 查最新一条记录以获取主键
        List<LostItem> userItems = lostItemDao.findByPage(
                publisher.getUserId(), null, null, null, null, null,
                LostItem.STATUS_PENDING, 1, 1);

        if (!userItems.isEmpty())
        {
            LostItem inserted = userItems.get(0);
            logService.logPublishLost(publisher, inserted.getLostId(), inserted.getItemName());
        }
        else
        {
            logService.logCustom(publisher, "PUBLISH_LOST",
                    "用户 " + publisher.getUsername() + " 发布了寻物启事：" + lostItem.getItemName());
        }
    }

    // ========== 审核寻物 ==========

    /**
     * 审核寻物启事
     */
    public void auditLost(User admin, Integer lostId, boolean approved, String reason)
    {
        checkAdmin(admin);

        if (lostId == null)
        {
            throw new ServiceException(10001, "寻物ID不能为空");
        }

        LostItem item = lostItemDao.findById(lostId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!LostItem.STATUS_PENDING.equals(item.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        String newStatus = approved ? LostItem.STATUS_APPROVED : LostItem.STATUS_REJECTED;
        int result = lostItemDao.updateStatus(lostId, newStatus);

        if (result <= 0)
        {
            throw new ServiceException(10004, "审核操作失败");
        }

        logService.logAuditLost(admin, lostId, item.getItemName(), approved, reason);

        if (approved)
        {
            String title = "您的寻物启事已通过审核";
            String content = "您发布的寻物启事《" + item.getItemName() + "》已通过管理员审核，现已在寻物大厅展示，请留意相关线索。";
            messageService.sendToUser(item.getUserId(), title, content);
        }
        else
        {
            String title = "您的寻物启事被驳回";
            String content = "您发布的寻物启事《" + item.getItemName() + "》已被管理员驳回。" +
                    (reason != null && !reason.trim().isEmpty() ? "原因：" + reason : "");
            messageService.sendToUser(item.getUserId(), title, content);
        }
    }

    // ========== 修改寻物 ==========

    /**
     * 修改寻物启事
     */
    public void updateLost(User user, LostItem lostItem)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (lostItem == null || lostItem.getLostId() == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        LostItem existing = lostItemDao.findById(lostItem.getLostId());
        if (existing == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        // 权限检查
        if (!Constants.ROLE_ADMIN.equals(user.getRole()) && !existing.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能修改自己发布的寻物");
        }

        // 状态检查
        if (LostItem.STATUS_FOUND.equals(existing.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        lostItem.setUserId(existing.getUserId());
        lostItem.setStatus(existing.getStatus());

        if (ValidationUtil.isEmpty(lostItem.getImagePath()) && existing.getImagePath() != null)
        {
            lostItem.setImagePath(existing.getImagePath());
        }

        int result = lostItemDao.update(lostItem);
        if (result <= 0)
        {
            throw new ServiceException(10004, "修改寻物失败");
        }

        logService.logUpdateLost(user, lostItem.getLostId(), lostItem.getItemName());
    }

    // ========== 删除寻物 ==========

    /**
     * 删除寻物启事
     */
    public void deleteLost(User user, Integer lostId)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (lostId == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        LostItem item = lostItemDao.findById(lostId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!Constants.ROLE_ADMIN.equals(user.getRole()) && !item.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能删除自己发布的寻物");
        }

        int result = lostItemDao.delete(lostId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "删除寻物失败");
        }

        logService.logDeleteLost(user, lostId, item.getItemName());
    }

    // ========== 标记已找到 ==========

    /**
     * 标记寻物启事为"已找到"
     */
    public void markAsFound(User user, Integer lostId)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (lostId == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        LostItem item = lostItemDao.findById(lostId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!item.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能操作自己发布的寻物");
        }

        if (!LostItem.STATUS_APPROVED.equals(item.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        int result = lostItemDao.markAsFound(lostId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "标记已找到失败");
        }

        logService.logCustom(user, "MARK_LOST_FOUND",
                "用户 " + user.getUsername() + " 标记寻物启事为已找到：" + item.getItemName());
    }

    // ========== 查询 ==========

    public LostItem findById(Integer lostId)
    {
        return lostItemDao.findById(lostId);
    }

    public List<LostItem> findByPage(Integer userId, Integer categoryId, LocalDateTime startTime,
                                     LocalDateTime endTime, String location, String keyword,
                                     String status, int page, int pageSize)
    {
        return lostItemDao.findByPage(userId, categoryId, startTime, endTime, location, keyword, status, page, pageSize);
    }

    public int countByConditions(Integer userId, Integer categoryId, LocalDateTime startTime,
                                 LocalDateTime endTime, String location, String keyword, String status)
    {
        return lostItemDao.countByConditions(userId, categoryId, startTime, endTime, location, keyword, status);
    }

    // ========== 统计 ==========

    public int count()
    {
        return lostItemDao.count();
    }

    public int countByUserId(Integer userId)
    {
        return lostItemDao.countByUserId(userId);
    }

    // ========== 辅助方法 ==========

    private void checkAdmin(User admin)
    {
        if (admin == null || !Constants.ROLE_ADMIN.equals(admin.getRole()))
        {
            throw new ServiceException(30002, "非管理员，无权操作");
        }
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        UserService userService = new UserService();
        LostItemService service = new LostItemService();
        CategoryService categoryService = new CategoryService();

        User testUser = userService.findByStudentId("20240001");
        User admin = userService.findByStudentId("20240002");

        if (testUser == null || admin == null)
        {
            System.out.println("❌ 请先运行 UserService 测试或手动创建测试用户与管理员");
            return;
        }

        List<com.example.lostandfound.model.Category> categories = categoryService.findAll();
        if (categories.isEmpty())
        {
            System.out.println("❌ 分类表为空");
            return;
        }
        Integer categoryId = categories.get(0).getCategoryId();

        System.out.println("=== 测试发布寻物 ===");
        LostItem newItem = new LostItem(
                testUser.getUserId(), categoryId, "测试黑色双肩包",
                LocalDateTime.now().minusDays(1), "图书馆三楼", "内有笔记本电脑",
                null, true, "13800138000"
        );
        try
        {
            service.publishLost(testUser, newItem);
            System.out.println("✅ 发布成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 发布失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 获取刚发布的记录
        List<LostItem> myItems = service.findByPage(testUser.getUserId(), null, null, null, null, null, null, 1, 1);
        if (myItems.isEmpty())
        {
            return;
        }
        LostItem inserted = myItems.get(0);

        // 2. 测试审核
        System.out.println("\n=== 测试审核 ===");
        try
        {
            service.auditLost(admin, inserted.getLostId(), true, null);
            System.out.println("✅ 审核通过成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 审核失败: " + e.getMessage());
        }



        System.out.println("\n测试完成！");
    }
}