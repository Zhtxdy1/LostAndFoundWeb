package com.example.lostandfound.service;

import com.example.lostandfound.dao.LogDao;
import com.example.lostandfound.dao.UserDao;
import com.example.lostandfound.model.Log;
import com.example.lostandfound.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志服务
 * 提供各类操作的便捷日志记录方法，以及日志查询功能
 */
public class LogService
{
    private final LogDao logDao = new LogDao();

    // ========== 记录日志的便捷方法（供其他 Service 调用） ==========

    /**
     * 记录登录日志
     */
    public void logLogin(User user)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + "(" + user.getStudentId() + ") 登录了系统";
        logDao.log(user.getUserId(), Log.ACTION_LOGIN, content);
    }

    /**
     * 记录登出日志
     */
    public void logLogout(User user)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + "(" + user.getStudentId() + ") 登出了系统";
        logDao.log(user.getUserId(), Log.ACTION_LOGOUT, content);
    }

    /**
     * 记录注册日志
     */
    public void logRegister(User user)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + "(" + user.getStudentId() + ") 注册了账号";
        logDao.log(user.getUserId(), Log.ACTION_REGISTER, content);
    }

    /**
     * 记录发布寻物日志
     */
    public void logPublishLost(User user, Integer lostId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 发布了寻物启事：" + itemName + "(ID:" + lostId + ")";
        logDao.log(user.getUserId(), Log.ACTION_PUBLISH_LOST, content);
    }

    /**
     * 记录发布招领日志
     */
    public void logPublishFound(User user, Integer foundId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 发布了招领启事：" + itemName + "(ID:" + foundId + ")";
        logDao.log(user.getUserId(), Log.ACTION_PUBLISH_FOUND, content);
    }

    /**
     * 记录修改寻物日志
     */
    public void logUpdateLost(User user, Integer lostId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 修改了寻物启事：" + itemName + "(ID:" + lostId + ")";
        logDao.log(user.getUserId(), Log.ACTION_UPDATE_LOST, content);
    }

    /**
     * 记录修改招领日志
     */
    public void logUpdateFound(User user, Integer foundId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 修改了招领启事：" + itemName + "(ID:" + foundId + ")";
        logDao.log(user.getUserId(), Log.ACTION_UPDATE_FOUND, content);
    }

    /**
     * 记录删除寻物日志
     */
    public void logDeleteLost(User user, Integer lostId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 删除了寻物启事：" + itemName + "(ID:" + lostId + ")";
        logDao.log(user.getUserId(), Log.ACTION_DELETE_LOST, content);
    }

    /**
     * 记录删除招领日志
     */
    public void logDeleteFound(User user, Integer foundId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 删除了招领启事：" + itemName + "(ID:" + foundId + ")";
        logDao.log(user.getUserId(), Log.ACTION_DELETE_FOUND, content);
    }

    /**
     * 记录审核寻物日志
     * @param user 审核管理员
     * @param lostId 寻物ID
     * @param itemName 物品名称
     * @param approved true-通过, false-驳回
     * @param reason 驳回原因（驳回时填写）
     */
    public void logAuditLost(User user, Integer lostId, String itemName,
                             boolean approved, String reason)
    {
        if (user == null) return;
        String status = approved ? "通过" : "驳回";
        String content = "管理员 " + user.getUsername() + " " + status + "了寻物启事：" +
                itemName + "(ID:" + lostId + ")" +
                (approved ? "" : "，原因：" + reason);
        logDao.log(user.getUserId(), Log.ACTION_AUDIT_LOST, content);
    }

    /**
     * 记录审核招领日志
     */
    public void logAuditFound(User user, Integer foundId, String itemName,
                              boolean approved, String reason)
    {
        if (user == null) return;
        String status = approved ? "通过" : "驳回";
        String content = "管理员 " + user.getUsername() + " " + status + "了招领启事：" +
                itemName + "(ID:" + foundId + ")" +
                (approved ? "" : "，原因：" + reason);
        logDao.log(user.getUserId(), Log.ACTION_AUDIT_FOUND, content);
    }

    /**
     * 记录审核认领日志
     */
    public void logAuditClaim(User user, Integer claimId, String itemName,
                              boolean approved, String reason)
    {
        if (user == null) return;
        String status = approved ? "通过" : "驳回";
        String content = "管理员 " + user.getUsername() + " " + status + "了认领申请：" +
                itemName + "(申请ID:" + claimId + ")" +
                (approved ? "" : "，原因：" + reason);
        logDao.log(user.getUserId(), Log.ACTION_AUDIT_CLAIM, content);
    }

    /**
     * 记录申请认领日志
     */
    public void logClaimItem(User user, Integer claimId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 申请认领物品：" + itemName + "(申请ID:" + claimId + ")";
        logDao.log(user.getUserId(), Log.ACTION_CLAIM_ITEM, content);
    }

    /**
     * 记录归还物品日志（招领发布者标记已归还）
     */
    public void logReturnItem(User user, Integer foundId, String itemName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 标记招领启事为已归还：" + itemName + "(ID:" + foundId + ")";
        logDao.log(user.getUserId(), Log.ACTION_RETURN_ITEM, content);
    }

    /**
     * 记录删除用户日志（管理员操作）
     */
    public void logDeleteUser(User admin, User targetUser)
    {
        if (admin == null || targetUser == null) return;
        String content = "管理员 " + admin.getUsername() + " 删除了用户：" +
                targetUser.getUsername() + "(" + targetUser.getStudentId() + ")";
        logDao.log(admin.getUserId(), Log.ACTION_DELETE_USER, content);
    }

    /**
     * 记录禁用用户日志（管理员操作）
     */
    public void logDisableUser(User admin, User targetUser)
    {
        if (admin == null || targetUser == null) return;
        String content = "管理员 " + admin.getUsername() + " 禁用了用户：" +
                targetUser.getUsername() + "(" + targetUser.getStudentId() + ")";
        logDao.log(admin.getUserId(), Log.ACTION_DISABLE_USER, content);
    }

    /**
     * 记录启用用户日志（管理员操作）
     */
    public void logEnableUser(User admin, User targetUser)
    {
        if (admin == null || targetUser == null) return;
        String content = "管理员 " + admin.getUsername() + " 启用了用户：" +
                targetUser.getUsername() + "(" + targetUser.getStudentId() + ")";
        logDao.log(admin.getUserId(), Log.ACTION_ENABLE_USER, content);
    }

    /**
     * 记录导出 Excel 日志
     */
    public void logExportExcel(User user, String fileName)
    {
        if (user == null) return;
        String content = "用户 " + user.getUsername() + " 导出了数据文件：" + fileName;
        logDao.log(user.getUserId(), Log.ACTION_EXPORT_EXCEL, content);
    }

    /**
     * 记录备份数据库日志（系统操作，无用户ID）
     */
    public void logBackupDb(String backupFileName)
    {
        String content = "系统自动备份数据库完成，备份文件：" + backupFileName;
        logDao.logSystem(Log.ACTION_BACKUP_DB, content);
    }

    /**
     * 记录自定义操作日志（通用方法）
     * @param user 操作用户（可为 null）
     * @param action 操作类型（使用 Log 类中的常量）
     * @param content 操作内容
     */
    public void logCustom(User user, String action, String content)
    {
        if (user != null)
        {
            logDao.log(user.getUserId(), action, content);
        }
        else
        {
            logDao.logSystem(action, content);
        }
    }

    // ========== 查询与统计方法 ==========

    /**
     * 分页查询日志 (含多条件过滤，供管理员审计使用)
     */
    public List<Log> findByPage(Integer userId, String action, LocalDateTime startTime, LocalDateTime endTime, int page, int pageSize)
    {
        return logDao.findByPage(userId, action, startTime, endTime, page, pageSize);
    }

    /**
     * 根据条件统计日志数量 (用于分页)
     */
    public int countByConditions(Integer userId, String action, LocalDateTime startTime, LocalDateTime endTime)
    {
        return logDao.countByConditions(userId, action, startTime, endTime);
    }

    /**
     * 查询最新 N 条日志 (用于首页展示)
     */
    public List<Log> findLatest(int limit)
    {
        return logDao.findLatest(limit);
    }

    /**
     * 统计日志总数
     */
    public int count()
    {
        return logDao.count();
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        LogService service = new LogService();
        UserDao userDao = new UserDao();

        // 获取测试用户
        User testUser = userDao.findByStudentId("20240001");
        if (testUser == null)
        {
            System.out.println("❌ 请先运行 UserDao 创建测试用户（学号: 20240001）");
            return;
        }

        System.out.println("=== 测试 LogService 便捷日志记录 ===");

        // 1. 记录各类操作日志
        service.logLogin(testUser);
        service.logRegister(testUser);
        service.logPublishLost(testUser, 1, "黑色双肩包");
        service.logPublishFound(testUser, 1, "蓝色校园卡");
        service.logAuditFound(testUser, 1, "蓝色校园卡", true, "");
        service.logClaimItem(testUser, 1, "蓝色校园卡");
        service.logBackupDb("backup_20260715.sql");
        System.out.println("✅ 记录测试日志完成");

        // 2. 测试分页查询 (全部日志，第1页，每页5条)
        System.out.println("\n=== 测试分页查询 (全部) ===");
        int total = service.countByConditions(null, null, null, null);
        System.out.println("总日志数: " + total);

        List<Log> pageList = service.findByPage(null, null, null, null, 1, 5);
        for (Log log : pageList)
        {
            String userInfo = (log.getUsername() != null) ? log.getUsername() : "[系统]";
            System.out.println("  - [" + log.getCreatedAt() + "] " +
                    userInfo + " | " + log.getActionText() + " | " + log.getContent());
        }

        // 3. 测试条件查询 (按用户ID和操作类型)
        System.out.println("\n=== 测试条件查询 (用户ID + LOGIN) ===");
        int searchTotal = service.countByConditions(testUser.getUserId(), Log.ACTION_LOGIN, null, null);
        System.out.println("符合条件的记录数: " + searchTotal);

        List<Log> searchList = service.findByPage(testUser.getUserId(), Log.ACTION_LOGIN, null, null, 1, 10);
        for (Log log : searchList)
        {
            System.out.println("  - " + log.getContent());
        }

        // 4. 测试查询最新5条日志
        System.out.println("\n=== 测试查询最新5条日志 ===");
        List<Log> latest = service.findLatest(5);
        for (Log log : latest)
        {
            System.out.println("  - " + log.getActionText() + ": " + log.getContent());
        }

        // 5. 统计总数
        System.out.println("\n=== 统计信息 ===");
        System.out.println("总日志数: " + service.count());

        // 6. 清理测试数据（删除本次测试产生的日志）
        System.out.println("\n=== 清理测试数据 ===");
        String[] testContents = {
                "登录了系统",
                "注册了账号",
                "发布了寻物启事",
                "发布了招领启事",
                "审核通过了招领启事",
                "申请认领物品",
                "系统自动备份数据库完成"
        };

        // 因为 LogDao 没有提供批量按内容删除的方法，这里获取第一页较大条数进行遍历删除
        // （实际生产环境不建议这样删，这里仅做测试清理）
        int deletedCount = 0;
        List<Log> allLogs = service.findByPage(null, null, null, null, 1, 100);
        for (Log log : allLogs)
        {
            for (String testContent : testContents)
            {
                if (log.getContent() != null && log.getContent().contains(testContent))
                {
                    int result = new LogDao().delete(log.getLogId());
                    if (result > 0)
                    {
                        deletedCount++;
                    }
                    break;
                }
            }
        }
        System.out.println("已删除 " + deletedCount + " 条测试日志");
        System.out.println("最终日志数: " + service.count());

        System.out.println("\n测试完成！");
    }
}