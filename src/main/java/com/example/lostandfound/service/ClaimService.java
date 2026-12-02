package com.example.lostandfound.service;

import com.example.lostandfound.dao.ClaimApplicationDao;
import com.example.lostandfound.dao.FoundItemDao;
import com.example.lostandfound.model.ClaimApplication;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.DBUtil;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * 认领申请服务
 */
public class ClaimService
{
    private final ClaimApplicationDao claimDao = new ClaimApplicationDao();
    private final FoundItemDao foundItemDao = new FoundItemDao();
    private final LogService logService = new LogService();
    private final MessageService messageService = new MessageService();

    // ========== 申请认领 ==========

    /**
     * 用户申请认领
     */
    public void applyClaim(User applicant, Integer foundId, String claimDescription)
    {
        if (applicant == null)
        {
            throw new ServiceException(20001, "未登录");
        }
        if (foundId == null)
        {
            throw new ServiceException(10001, "招领ID不能为空");
        }
        if (ValidationUtil.isEmpty(claimDescription))
        {
            throw new ServiceException(10001, "认领描述不能为空");
        }

        // 1. 检查招领是否存在且可认领
        FoundItem foundItem = foundItemDao.findById(foundId);
        if (foundItem == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (!FoundItem.STATUS_APPROVED.equals(foundItem.getStatus()))
        {
            throw new ServiceException(60004, "招领不可认领");
        }

        // 2. 检查是否已申请过
        ClaimApplication existing = claimDao.findByUserAndFound(applicant.getUserId(), foundId);
        if (existing != null)
        {
            throw new ServiceException(60002, "已申请过该物品的认领");
        }

        // 3. 创建认领申请
        ClaimApplication application = new ClaimApplication(
                applicant.getUserId(),
                foundId,
                claimDescription.trim()
        );

        int result = claimDao.insert(application);
        if (result <= 0)
        {
            throw new ServiceException(10004, "申请认领失败");
        }

        // 4. 后续操作（查最新申请ID，发消息）
        // 注意：这里因为没有自增ID返回，需要通过查询获取
        List<ClaimApplication> latest = claimDao.findByPage(applicant.getUserId(), null, null, 1, 1);
        Integer newClaimId = latest.isEmpty() ? 0 : latest.get(0).getClaimId();

        logService.logClaimItem(applicant, newClaimId, foundItem.getItemName());

        String title = "您的招领启事收到认领申请";
        String content = "用户 " + applicant.getUsername() +
                " 对您发布的招领启事《" + foundItem.getItemName() + "》提交了认领申请，请等待管理员审核。";
        messageService.sendToUser(foundItem.getUserId(), title, content);
    }

    // ========== 审核认领 ==========

    /**
     * 审核认领申请（含 JDBC 事务联动）
     */
    public void auditClaim(User admin, Integer claimId, boolean approved, String reason)
    {
        checkAdmin(admin);

        if (claimId == null)
        {
            throw new ServiceException(10001, "认领申请ID不能为空");
        }

        ClaimApplication application = claimDao.findById(claimId);
        if (application == null)
        {
            throw new ServiceException(60001, "认领申请不存在");
        }

        if (!ClaimApplication.STATUS_PENDING.equals(application.getStatus()))
        {
            throw new ServiceException(60003, "认领状态不允许审核");
        }

        FoundItem foundItem = foundItemDao.findById(application.getFoundId());
        if (foundItem == null)
        {
            throw new ServiceException(50001, "寻物或招领不存在");
        }

        if (approved && !FoundItem.STATUS_APPROVED.equals(foundItem.getStatus()))
        {
            throw new ServiceException(60004, "招领不可认领");
        }

        // ================= 开启事务 =================
        Connection conn = null;
        try
        {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启手动事务

            // 1. 更新认领申请状态
            claimDao.audit(conn, claimId, approved);

            if (approved)
            {
                // 2. 更新招领状态为已认领
                String updateFoundSql = "UPDATE found_items SET status = ? WHERE found_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateFoundSql))
                {
                    pstmt.setString(1, FoundItem.STATUS_CLAIMED);
                    pstmt.setInt(2, application.getFoundId());
                    pstmt.executeUpdate();
                }

                // 3. 驳回该招领下的其他待审核申请
                claimDao.batchRejectOthers(conn, claimId, application.getFoundId());
            }

            // 提交事务
            conn.commit();
        }
        catch (SQLException e)
        {
            // 事务回滚
            if (conn != null)
            {
                try
                {
                    conn.rollback();
                }
                catch (SQLException ex)
                {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            throw new ServiceException(80003, "审核事务失败，已回滚");
        }
        finally
        {
            if (conn != null)
            {
                try
                {
                    conn.setAutoCommit(true);
                    conn.close();
                }
                catch (SQLException e)
                {
                    e.printStackTrace();
                }
            }
        }
        // ================= 事务结束 =================

        // 事务成功提交后，再记录日志和发送通知（避免影响事务本身）
        try
        {
            logService.logAuditClaim(admin, claimId, foundItem.getItemName(), approved, reason);

            if (approved)
            {
                // 通知申请人
                String titleToApplicant = "您的认领申请已通过审核";
                String contentToApplicant = "您对《" + foundItem.getItemName() + "》的认领申请已通过审核。\n" +
                        "请前往 " + foundItem.getStorageLocation() + " 领取物品。\n" +
                        "联系人电话：" + foundItem.getContactInfo();
                messageService.sendToUser(application.getUserId(), titleToApplicant, contentToApplicant);

                // 通知招领发布者
                String titleToPublisher = "您的招领物品已被认领";
                String contentToPublisher = "您发布的《" + foundItem.getItemName() + "》已被用户认领，请尽快完成线下交接并标记为已归还。";
                messageService.sendToUser(foundItem.getUserId(), titleToPublisher, contentToPublisher);
            }
            else
            {
                // 通知申请人驳回
                String title = "您的认领申请被驳回";
                String content = "您对《" + foundItem.getItemName() + "》的认领申请已被管理员驳回。" +
                        (reason != null && !reason.trim().isEmpty() ? "原因：" + reason : "");
                messageService.sendToUser(application.getUserId(), title, content);
            }
        }
        catch (Exception e)
        {
            // 消息发送或日志记录失败，不影响已提交的核心业务，打印即可
            e.printStackTrace();
        }
    }

    // ========== 查询 ==========

    public ClaimApplication findById(Integer claimId)
    {
        return claimDao.findById(claimId);
    }

    public List<ClaimApplication> findByPage(Integer userId, Integer foundId, String status, int page, int pageSize)
    {
        return claimDao.findByPage(userId, foundId, status, page, pageSize);
    }

    public int countByConditions(Integer userId, Integer foundId, String status)
    {
        return claimDao.countByConditions(userId, foundId, status);
    }

    public ClaimApplication findByUserAndFound(Integer userId, Integer foundId)
    {
        return claimDao.findByUserAndFound(userId, foundId);
    }

    // ========== 统计 ==========

    public int count()
    {
        return claimDao.count();
    }

    public int countByStatus(String status)
    {
        return claimDao.countByStatus(status);
    }

    public int countByFoundId(Integer foundId)
    {
        return claimDao.countByFoundId(foundId);
    }

    public double getSuccessRate()
    {
        int total = count();
        if (total == 0)
        {
            return 0.0;
        }
        int approved = countByStatus(ClaimApplication.STATUS_APPROVED);
        return (double) approved / total * 100;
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
        ClaimService service = new ClaimService();
        FoundItemService foundItemService = new FoundItemService();

        User testUser = userService.findByStudentId("20240001");
        User admin = userService.findByStudentId("20240002");

        if (testUser == null || admin == null)
        {
            System.out.println("❌ 请先运行 UserService 测试或手动创建测试用户与管理员");
            return;
        }

        // 获取已通过的招领
        List<FoundItem> foundItems = foundItemService.findByPage(null, null, null, null, null, null, FoundItem.STATUS_APPROVED, 1, 1);
        if (foundItems.isEmpty())
        {
            System.out.println("❌ 没有已通过的招领用于测试，请先运行 FoundItemService 测试");
            return;
        }
        FoundItem testFound = foundItems.get(0);
        Integer foundId = testFound.getFoundId();

        System.out.println("=== 测试申请认领 ===");
        try
        {
            service.applyClaim(testUser, foundId, "我的校园卡是蓝色的，背面有学号标签，卡套是皮卡丘图案。");
            System.out.println("✅ 申请认领成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 申请失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 获取申请记录
        ClaimApplication app = service.findByUserAndFound(testUser.getUserId(), foundId);
        if (app == null)
        {
            System.out.println("❌ 未找到认领申请，测试终止");
            return;
        }
        Integer claimId = app.getClaimId();

        // 2. 测试审核通过（包含事务）
        System.out.println("\n=== 测试审核通过（包含事务） ===");
        try
        {
            service.auditClaim(admin, claimId, true, null);
            System.out.println("✅ 审核通过成功");

            // 验证招领状态是否变为已认领
            FoundItem updatedFound = foundItemService.findById(foundId);
            System.out.println("招领状态: " + updatedFound.getStatusText());
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 审核失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 3. 测试查询
        System.out.println("\n=== 测试查询 ===");
        List<ClaimApplication> myClaims = service.findByPage(testUser.getUserId(), null, null, 1, 10);
        for (ClaimApplication c : myClaims)
        {
            System.out.println("  - 申请ID: " + c.getClaimId() + " | 物品:" + c.getItemName() + " | 状态:" + c.getStatusText());
        }

        // 4. 测试统计
        System.out.println("\n=== 测试统计 ===");
        System.out.println("总申请数: " + service.count());
        System.out.println("认领成功率: " + String.format("%.2f%%", service.getSuccessRate()));

        System.out.println("\n测试完成！");
    }
}