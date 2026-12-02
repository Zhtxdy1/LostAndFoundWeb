package com.example.lostandfound.service;

import com.example.lostandfound.dao.AnnouncementDao;
import com.example.lostandfound.model.Announcement;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.util.List;

/**
 * 公告管理服务
 */
public class AnnouncementService
{
    private final AnnouncementDao announcementDao = new AnnouncementDao();
    private final LogService logService = new LogService();

    // ========== 管理员操作 ==========

    /**
     * 发布公告
     */
    public void publishAnnouncement(User admin, String title, String content)
    {
        checkAdmin(admin);

        if (ValidationUtil.isEmpty(title))
        {
            throw new ServiceException(10001, "公告标题不能为空");
        }
        if (ValidationUtil.isEmpty(content))
        {
            throw new ServiceException(10001, "公告内容不能为空");
        }

        Announcement announcement = new Announcement(
                admin.getUserId(),
                title.trim(),
                content.trim()
        );

        int result = announcementDao.insert(announcement);
        if (result <= 0)
        {
            throw new ServiceException(10004, "发布公告失败");
        }

        logService.logCustom(admin, "PUBLISH_ANNOUNCEMENT",
                "管理员 " + admin.getUsername() + " 发布了公告：" + title);
    }

    /**
     * 修改公告
     */
    public void updateAnnouncement(User admin, Integer announcementId, String newTitle, String newContent)
    {
        checkAdmin(admin);

        if (announcementId == null)
        {
            throw new ServiceException(10001, "公告ID不能为空");
        }
        if (ValidationUtil.isEmpty(newTitle))
        {
            throw new ServiceException(10001, "公告标题不能为空");
        }
        if (ValidationUtil.isEmpty(newContent))
        {
            throw new ServiceException(10001, "公告内容不能为空");
        }

        Announcement existing = announcementDao.findById(announcementId);
        if (existing == null)
        {
            throw new ServiceException(10003, "公告不存在");
        }

        existing.setTitle(newTitle.trim());
        existing.setContent(newContent.trim());

        int result = announcementDao.update(existing);
        if (result <= 0)
        {
            throw new ServiceException(10004, "修改公告失败");
        }

        logService.logCustom(admin, "UPDATE_ANNOUNCEMENT",
                "管理员 " + admin.getUsername() + " 修改了公告：" + newTitle + "(ID:" + announcementId + ")");
    }

    /**
     * 删除公告
     */
    public void deleteAnnouncement(User admin, Integer announcementId)
    {
        checkAdmin(admin);

        if (announcementId == null)
        {
            throw new ServiceException(10001, "公告ID不能为空");
        }

        Announcement existing = announcementDao.findById(announcementId);
        if (existing == null)
        {
            throw new ServiceException(10003, "公告不存在");
        }

        int result = announcementDao.delete(announcementId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "删除公告失败");
        }

        logService.logCustom(admin, "DELETE_ANNOUNCEMENT",
                "管理员 " + admin.getUsername() + " 删除了公告：" + existing.getTitle());
    }

    // ========== 查询 ==========

    public Announcement findById(Integer announcementId)
    {
        return announcementDao.findById(announcementId);
    }

    /**
     * 分页查询公告 (用于后台管理)
     */
    public List<Announcement> findByPage(String keyword, int page, int pageSize)
    {
        return announcementDao.findByPage(keyword, page, pageSize);
    }

    /**
     * 根据条件统计公告数
     */
    public int countByConditions(String keyword)
    {
        return announcementDao.countByConditions(keyword);
    }

    /**
     * 查询最新 N 条公告 (用于首页展示)
     */
    public List<Announcement> findLatest(int limit)
    {
        return announcementDao.findLatest(limit);
    }

    /**
     * 统计公告总数
     */
    public int count()
    {
        return announcementDao.count();
    }

    // ========== 辅助方法 ==========

    /**
     * 校验当前用户是否为管理员
     */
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
        AnnouncementService service = new AnnouncementService();
        UserService userService = new UserService();

        // 获取管理员
        User admin = userService.findByStudentId("20240002");
        if (admin == null || !Constants.ROLE_ADMIN.equals(admin.getRole()))
        {
            System.out.println("❌ 未找到管理员用户（学号: 20240002），请先在数据库中设置该账号 role='admin'");
            return;
        }

        System.out.println("=== 测试发布公告 ===");
        try
        {
            service.publishAnnouncement(admin, "失物招领中心暑假值班安排", "暑假期间，失物招领中心将于每周一、三、五开放。");
            service.publishAnnouncement(admin, "温馨提示：请妥善保管个人物品", "近期捡到较多校园卡，请注意保管。");
            service.publishAnnouncement(admin, "系统升级通知", "系统将于本周六凌晨进行维护。");
            System.out.println("✅ 发布公告成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 发布失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 2. 测试分页查询
        System.out.println("\n=== 测试分页查询 ===");
        int total = service.countByConditions(null);
        System.out.println("公告总数: " + total);

        List<Announcement> pageList = service.findByPage(null, 1, 2);
        for (Announcement ann : pageList)
        {
            System.out.println("  - " + ann.getTitle() + " (发布者: " + ann.getUsername() + ")");
        }

        // 3. 测试修改公告
        if (!pageList.isEmpty())
        {
            Integer firstId = pageList.get(0).getAnnouncementId();
            System.out.println("\n=== 测试修改公告 (ID: " + firstId + ") ===");
            try
            {
                service.updateAnnouncement(admin, firstId, "【更新】失物招领中心暑假值班安排", "内容已更新。");
                System.out.println("✅ 修改公告成功");
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 修改失败: " + e.getMessage());
            }
        }

        // 4. 测试权限拦截（用普通用户发公告）
        System.out.println("\n=== 测试权限拦截 ===");
        User normalUser = userService.findByStudentId("20240001");
        if (normalUser != null)
        {
            try
            {
                service.publishAnnouncement(normalUser, "违规公告", "我是一个普通用户，我不应该能发公告。");
                System.out.println("❌ 测试失败（普通用户居然发布成功了）");
            }
            catch (ServiceException e)
            {
                System.out.println("✅ 成功拦截: " + e.getMessage() + " (Code: " + e.getCode() + ")");
            }
        }

        // 5. 清理测试数据
        System.out.println("\n=== 清理测试数据 ===");
        List<Announcement> allAnns = service.findByPage(null, 1, 100);
        int deletedCount = 0;
        for (Announcement ann : allAnns)
        {
            if (ann.getTitle().contains("失物招领中心") ||
                    ann.getTitle().contains("温馨提示") ||
                    ann.getTitle().contains("系统升级通知"))
            {
                try
                {
                    service.deleteAnnouncement(admin, ann.getAnnouncementId());
                    deletedCount++;
                }
                catch (ServiceException e)
                {
                    // ignore
                }
            }
        }
        System.out.println("已清理 " + deletedCount + " 条测试公告");
        System.out.println("最终公告数: " + service.count());
        System.out.println("\n测试完成！");
    }
}