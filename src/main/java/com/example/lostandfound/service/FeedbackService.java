package com.example.lostandfound.service;

import com.example.lostandfound.dao.FeedbackDao;
import com.example.lostandfound.model.Feedback;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.util.List;

/**
 * 留言反馈服务
 */
public class FeedbackService
{
    private final FeedbackDao feedbackDao = new FeedbackDao();
    private final LogService logService = new LogService();

    // ========== 提交反馈 ==========

    /**
     * 用户提交反馈
     */
    public void submitFeedback(User user, String content)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }

        if (ValidationUtil.isEmpty(content))
        {
            throw new ServiceException(10001, "反馈内容不能为空");
        }

        Feedback feedback = new Feedback(user.getUserId(), content.trim());
        int result = feedbackDao.insert(feedback);

        if (result <= 0)
        {
            throw new ServiceException(10004, "提交反馈失败");
        }

        logService.logCustom(user, "SUBMIT_FEEDBACK",
                "用户 " + user.getUsername() + " 提交了反馈：" + content.trim());
    }

    // ========== 查询反馈 ==========

    public Feedback findById(Integer feedbackId)
    {
        return feedbackDao.findById(feedbackId);
    }

    /**
     * 分页查询反馈 (支持按用户、状态、关键字过滤)
     */
    public List<Feedback> findByPage(Integer userId, String status, String keyword, int page, int pageSize)
    {
        return feedbackDao.findByPage(userId, status, keyword, page, pageSize);
    }

    /**
     * 根据条件统计反馈数量
     */
    public int countByConditions(Integer userId, String status, String keyword)
    {
        return feedbackDao.countByConditions(userId, status, keyword);
    }

    /**
     * 查询最新 N 条反馈（管理员仪表盘）
     */
    public List<Feedback> findLatest(int limit)
    {
        return feedbackDao.findLatest(limit);
    }

    // ========== 回复反馈 ==========

    /**
     * 管理员回复反馈 (同时更新回复内容和状态)
     */
    public void replyFeedback(User admin, Integer feedbackId, String replyContent)
    {
        checkAdmin(admin);

        if (feedbackId == null)
        {
            throw new ServiceException(10001, "反馈ID不能为空");
        }
        if (ValidationUtil.isEmpty(replyContent))
        {
            throw new ServiceException(10001, "回复内容不能为空");
        }

        Feedback existing = feedbackDao.findById(feedbackId);
        if (existing == null)
        {
            throw new ServiceException(10003, "反馈不存在");
        }

        int result = feedbackDao.reply(feedbackId, replyContent.trim());
        if (result <= 0)
        {
            throw new ServiceException(10004, "回复反馈失败");
        }

        logService.logCustom(admin, "REPLY_FEEDBACK",
                "管理员 " + admin.getUsername() + " 回复了反馈 ID " + feedbackId);
    }

    // ========== 删除反馈 ==========

    /**
     * 删除反馈 (普通用户只能删除自己的，管理员可删除任意)
     */
    public void deleteFeedback(User user, Integer feedbackId)
    {
        if (user == null)
        {
            throw new ServiceException(20001, "未登录");
        }

        if (feedbackId == null)
        {
            throw new ServiceException(10001, "反馈ID不能为空");
        }

        Feedback existing = feedbackDao.findById(feedbackId);
        if (existing == null)
        {
            throw new ServiceException(10003, "反馈不存在");
        }

        // 权限检查
        if (!Constants.ROLE_ADMIN.equals(user.getRole()) && !existing.getUserId().equals(user.getUserId()))
        {
            throw new ServiceException(30001, "无权限，只能删除自己的反馈");
        }

        int result = feedbackDao.delete(feedbackId);
        if (result <= 0)
        {
            throw new ServiceException(10004, "删除反馈失败");
        }

        logService.logCustom(user, "DELETE_FEEDBACK",
                "用户 " + user.getUsername() + " 删除了反馈 ID " + feedbackId);
    }

    // ========== 统计 ==========

    public int count()
    {
        return feedbackDao.count();
    }

    public int countByStatus(String status)
    {
        return feedbackDao.countByStatus(status);
    }

    public int countUnread()
    {
        return feedbackDao.countUnread();
    }

    public int countByUserId(Integer userId)
    {
        return feedbackDao.countByUserId(userId);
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
        FeedbackService service = new FeedbackService();
        UserService userService = new UserService();

        User testUser = userService.findByStudentId("20240001");
        User admin = userService.findByStudentId("20240002");

        if (testUser == null || admin == null)
        {
            System.out.println("❌ 请先运行 UserService 测试或手动创建测试用户与管理员");
            return;
        }

        System.out.println("=== 测试提交反馈 ===");
        try
        {
            service.submitFeedback(testUser, "这是一个测试反馈1：建议增加夜间模式。");
            service.submitFeedback(testUser, "这是一个测试反馈2：搜索功能很流畅。");
            service.submitFeedback(testUser, "这是一个测试反馈3：希望能增加微信通知。");
            System.out.println("✅ 提交测试反馈成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 提交失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 2. 测试分页查询
        System.out.println("\n=== 测试分页查询 ===");
        int total = service.countByConditions(null, null, null);
        System.out.println("总反馈数: " + total);

        List<Feedback> pageList = service.findByPage(null, null, null, 1, 2);
        for (Feedback f : pageList)
        {
            System.out.println("  - " + f.getUsername() + ": " + f.getContentSummary());
        }

        // 3. 测试关键字查询
        System.out.println("\n=== 测试关键字查询 (关键字: 夜间模式) ===");
        int searchTotal = service.countByConditions(null, null, "夜间模式");
        System.out.println("搜索结果数: " + searchTotal);

        // 4. 测试管理员回复反馈
        if (!pageList.isEmpty())
        {
            Integer firstId = pageList.get(0).getFeedbackId();
            System.out.println("\n=== 测试回复反馈 (ID: " + firstId + ") ===");
            try
            {
                service.replyFeedback(admin, firstId, "感谢您的建议，夜间模式已经在计划中！");
                System.out.println("✅ 回复成功");

                // 验证
                Feedback afterReply = service.findById(firstId);
                System.out.println("回复后状态: " + afterReply.getStatusText());
                System.out.println("回复内容: " + afterReply.getReplyContent());
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 回复失败: " + e.getMessage());
            }
        }

        // 5. 测试权限拦截 (普通用户尝试回复)
        System.out.println("\n=== 测试权限拦截 ===");
        try
        {
            service.replyFeedback(testUser, 1, "我是一个普通用户，我要回复自己。");
            System.out.println("❌ 测试失败：普通用户成功回复了");
        }
        catch (ServiceException e)
        {
            System.out.println("✅ 成功拦截无权限操作: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 6. 清理测试数据
        System.out.println("\n=== 清理测试数据 ===");
        List<Feedback> allFeedbacks = service.findByPage(null, null, null, 1, 100);
        int deletedCount = 0;
        for (Feedback f : allFeedbacks)
        {
            if (f.getContent() != null && f.getContent().contains("测试反馈"))
            {
                try
                {
                    service.deleteFeedback(admin, f.getFeedbackId());
                    deletedCount++;
                }
                catch (ServiceException e)
                {
                    // ignore
                }
            }
        }
        System.out.println("已清理 " + deletedCount + " 条测试反馈");
        System.out.println("最终反馈数: " + service.count());
        System.out.println("\n测试完成！");
    }
}