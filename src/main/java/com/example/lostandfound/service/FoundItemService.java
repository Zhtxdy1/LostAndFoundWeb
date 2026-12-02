package com.example.lostandfound.service;

import com.example.lostandfound.dao.FoundItemDao;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 招领启事服务
 */
public class FoundItemService
{
    private final FoundItemDao foundItemDao = new FoundItemDao();
    private final LogService logService = new LogService();
    private final MessageService messageService = new MessageService();

    // ========== 30天过期常量 ==========
    private static final long EXPIRE_DAYS = 30;

    // ========== 发布招领 ==========

    /**
     * 发布招领启事
     */
    public void publishFound(User publisher, FoundItem foundItem)
    {
        if (publisher == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (foundItem == null)
        {
            throw new ServiceException(10001, "招领信息不能为空");
        }
        if (ValidationUtil.isEmpty(foundItem.getImagePath()))
        {
            throw new ServiceException(10001, "必须上传物品图片");
        }

        foundItem.setUserId(publisher.getUserId());
        foundItem.setStatus(FoundItem.STATUS_PENDING);

        int result = foundItemDao.insert(foundItem);
        if (result <= 0)
        {
            throw new ServiceException(10004, "发布招领失败");
        }

        // 查最新一条记录以获取主键
        List<FoundItem> userItems = foundItemDao.findByPage(
                publisher.getUserId(), null, null, null, null, null,
                FoundItem.STATUS_PENDING, 1, 1);

        if (!userItems.isEmpty())
        {
            FoundItem inserted = userItems.get(0);
            logService.logPublishFound(publisher, inserted.getFoundId(), inserted.getItemName());
        }
    }

    // ========== 审核招领 ==========

    /**
     * 审核招领启事
     */
    public void auditFound(User admin, Integer foundId, boolean approved, String reason)
    {
        checkAdmin(admin);

        if (foundId == null)
        {
            throw new ServiceException(10001, "招领ID不能为空");
        }

        FoundItem item = foundItemDao.findById(foundId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!FoundItem.STATUS_PENDING.equals(item.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        int result = foundItemDao.audit(foundId, approved);
        if (result <= 0)
        {
            throw new ServiceException(10004, "审核操作失败");
        }

        logService.logAuditFound(admin, foundId, item.getItemName(), approved, reason);

        if (approved)
        {
            String title = "您的招领启事已通过审核";
            String content = "您发布的招领启事《" + item.getItemName() + "》已通过管理员审核，现已在招领大厅展示，等待失主认领。";
            messageService.sendToUser(item.getUserId(), title, content);
        }
        else
        {
            String title = "您的招领启事被驳回";
            String content = "您发布的招领启事《" + item.getItemName() + "》已被管理员驳回。" +
                    (reason != null && !reason.trim().isEmpty() ? "原因：" + reason : "");
            messageService.sendToUser(item.getUserId(), title, content);
        }
    }

    // ========== 修改招领 ==========

    /**
     * 修改招领启事
     */
    public void updateFound(User user, FoundItem foundItem)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (foundItem == null || foundItem.getFoundId() == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        FoundItem existing = foundItemDao.findById(foundItem.getFoundId());
        if (existing == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        // 权限检查
        if (!Constants.ROLE_ADMIN.equals(user.getRole()) && !existing.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能修改自己发布的招领");
        }

        // 状态检查
        if (FoundItem.STATUS_RETURNED.equals(existing.getStatus()) ||
                FoundItem.STATUS_EXPIRED.equals(existing.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        foundItem.setUserId(existing.getUserId());
        foundItem.setStatus(existing.getStatus());

        if (ValidationUtil.isEmpty(foundItem.getImagePath()) && existing.getImagePath() != null)
        {
            foundItem.setImagePath(existing.getImagePath());
        }

        int result = foundItemDao.update(foundItem);
        if (result <= 0)
        {
            throw new ServiceException(10004, "修改招领失败");
        }

        logService.logUpdateFound(user, foundItem.getFoundId(), foundItem.getItemName());
    }

    // ========== 删除招领 ==========

    /**
     * 删除招领启事
     */
    public void deleteFound(User user, Integer foundId)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (foundId == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        FoundItem item = foundItemDao.findById(foundId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!Constants.ROLE_ADMIN.equals(user.getRole()) && !item.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能删除自己发布的招领");
        }

        int result = foundItemDao.delete(foundId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "删除招领失败");
        }

        logService.logDeleteFound(user, foundId, item.getItemName());
    }

    // ========== 状态流转 ==========

    /**
     * 标记为"已认领"（由认领审核通过时调用，建议在 ClaimService 的事务中使用）
     */
    public void markAsClaimed(Integer foundId)
    {
        if (foundId == null)
        {
            throw new ServiceException(10001, "招领ID不能为空");
        }

        FoundItem item = foundItemDao.findById(foundId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }
        if (!FoundItem.STATUS_APPROVED.equals(item.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        int result = foundItemDao.markAsClaimed(foundId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "标记已认领失败");
        }

        logService.logCustom(null, "MARK_CLAIMED",
                "招领启事 ID " + foundId + " 被标记为已认领（物品：" + item.getItemName() + "）");
    }

    /**
     * 标记为"已归还"
     */
    public void markAsReturned(User user, Integer foundId)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (foundId == null)
        {
            throw new ServiceException(10001, "参数缺失");
        }

        FoundItem item = foundItemDao.findById(foundId);
        if (item == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!item.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能操作自己发布的招领");
        }

        if (!FoundItem.STATUS_CLAIMED.equals(item.getStatus()) &&
                !FoundItem.STATUS_APPROVED.equals(item.getStatus()))
        {
            throw new ServiceException(50002, "状态不允许操作");
        }

        int result = foundItemDao.markAsReturned(foundId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "标记已归还失败");
        }

        logService.logReturnItem(user, foundId, item.getItemName());
    }

    // ========== 30天自动过期机制 ==========

    /**
     * 检查过期招领
     */
    public int checkAndExpireItems()
    {
        List<FoundItem> activeItems = foundItemDao.findActiveApproved();
        if (activeItems.isEmpty())
        {
            return 0;
        }

        List<Integer> toExpireIds = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (FoundItem item : activeItems)
        {
            LocalDateTime createdAt = item.getCreatedAt();
            if (createdAt == null)
            {
                continue;
            }

            long daysDiff = ChronoUnit.DAYS.between(createdAt, now);
            if (daysDiff >= EXPIRE_DAYS)
            {
                toExpireIds.add(item.getFoundId());
                String title = "招领启事已过期";
                String content = "您发布的招领启事《" + item.getItemName() + "》已超过 " +
                        EXPIRE_DAYS + " 天未被认领，系统已自动将其归档为'已过期'状态。";
                messageService.sendToUser(item.getUserId(), title, content);
            }
        }

        if (toExpireIds.isEmpty())
        {
            return 0;
        }

        int count = foundItemDao.batchMarkExpired(toExpireIds);
        if (count > 0)
        {
            logService.logCustom(null, "EXPIRE_BATCH",
                    "系统自动将 " + count + " 条招领启事标记为已过期（超过 " + EXPIRE_DAYS + " 天）");
        }
        return count;
    }

    // ========== 查询 ==========

    public FoundItem findById(Integer foundId)
    {
        return foundItemDao.findById(foundId);
    }

    public List<FoundItem> findByPage(Integer userId, Integer categoryId, LocalDateTime startTime,
                                      LocalDateTime endTime, String location, String keyword,
                                      String status, int page, int pageSize)
    {
        return foundItemDao.findByPage(userId, categoryId, startTime, endTime, location, keyword, status, page, pageSize);
    }

    public int countByConditions(Integer userId, Integer categoryId, LocalDateTime startTime,
                                 LocalDateTime endTime, String location, String keyword, String status)
    {
        return foundItemDao.countByConditions(userId, categoryId, startTime, endTime, location, keyword, status);
    }

    // ========== 统计 ==========

    public int count()
    {
        return foundItemDao.count();
    }

    public int countByUserId(Integer userId)
    {
        return foundItemDao.countByUserId(userId);
    }

    public int countByStatus(String status)
    {
        return foundItemDao.countByStatus(status);
    }

    public int countActive()
    {
        return foundItemDao.countByStatus(FoundItem.STATUS_APPROVED) +
                foundItemDao.countByStatus(FoundItem.STATUS_CLAIMED);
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
        FoundItemService service = new FoundItemService();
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

        System.out.println("=== 测试发布招领 ===");
        FoundItem newItem = new FoundItem(
                testUser.getUserId(), categoryId, "测试黑色双肩包",
                LocalDateTime.now().minusDays(1), "图书馆三楼", "二食堂失物招领处",
                "测试描述", "/uploads/test.jpg", "13800138000"
        );
        try
        {
            service.publishFound(testUser, newItem);
            System.out.println("✅ 发布成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 发布失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 获取刚发布的记录
        List<FoundItem> myItems = service.findByPage(testUser.getUserId(), null, null, null, null, null, null, 1, 1);
        if (myItems.isEmpty())
        {
            return;
        }
        FoundItem inserted = myItems.get(0);

        // 2. 测试审核
        System.out.println("\n=== 测试审核 ===");
        try
        {
            service.auditFound(admin, inserted.getFoundId(), true, null);
            System.out.println("✅ 审核通过成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 审核失败: " + e.getMessage());
        }

        // 3. 测试标记已归还
        System.out.println("\n=== 测试标记已归还 ===");
        try
        {
            service.markAsReturned(testUser, inserted.getFoundId());
            System.out.println("✅ 标记已归还成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 标记失败: " + e.getMessage());
        }

        // 4. 测试权限拦截（普通用户去审核）
        System.out.println("\n=== 测试权限拦截 ===");
        try
        {
            service.auditFound(testUser, inserted.getFoundId(), true, "测试");
            System.out.println("❌ 失败：普通用户成功审核了招领");
        }
        catch (ServiceException e)
        {
            System.out.println("✅ 成功拦截越权操作: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 5. 清理测试数据
        System.out.println("\n=== 清理测试数据 ===");
        try
        {
            service.deleteFound(admin, inserted.getFoundId());
            System.out.println("✅ 已清理测试数据");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 清理失败: " + e.getMessage());
        }

        System.out.println("\n测试完成！");
    }
}