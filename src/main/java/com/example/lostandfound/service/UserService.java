package com.example.lostandfound.service;

import com.example.lostandfound.dao.UserDao;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.EncryptionUtil;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.util.List;

/**
 * 用户管理服务
 */
public class UserService
{
    private final UserDao userDao = new UserDao();
    private final LogService logService = new LogService();

    // ========== 注册 ==========

    /**
     * 用户注册
     */
    public void register(User user)
    {
        if (userDao.findByStudentId(user.getStudentId()) != null)
        {
            throw new ServiceException(40001, "学号已存在");
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()
                && !ValidationUtil.isEmail(user.getEmail()))
        {
            throw new ServiceException(40005, "邮箱格式错误");
        }

        if (user.getRole() == null || user.getRole().isEmpty())
        {
            user.setRole("user");
        }
        if (user.getStatus() == null || user.getStatus().isEmpty())
        {
            user.setStatus("active");
        }

        int result = userDao.insert(user);
        if (result > 0)
        {
            User registeredUser = userDao.findByStudentId(user.getStudentId());
            logService.logRegister(registeredUser);
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    // ========== 登录 ==========

    /**
     * 用户登录验证
     */
    public User login(String studentId, String rawPassword)
    {
        User user = userDao.findByStudentId(studentId);
        if (user == null)
        {
            throw new ServiceException(20002, "学号或密码错误");
        }

        if ("disabled".equals(user.getStatus()))
        {
            throw new ServiceException(20003, "账号已禁用");
        }

        if (!EncryptionUtil.verify(rawPassword, user.getPassword()))
        {
            throw new ServiceException(20002, "学号或密码错误");
        }

        logService.logLogin(user);
        return user;
    }

    // ========== 查询 ==========

    public User findById(Integer userId)
    {
        return userDao.findById(userId);
    }

    public User findByStudentId(String studentId)
    {
        return userDao.findByStudentId(studentId);
    }

    /**
     * 分页查询用户 (管理员专用)
     */
    public List<User> findByPage(String keyword, String role, String status, int page, int pageSize)
    {
        return userDao.findByPage(page, pageSize, keyword, role, status);
    }

    /**
     * 根据条件统计用户数
     */
    public int countByConditions(String keyword, String role, String status)
    {
        return userDao.countByConditions(keyword, role, status);
    }

    // ========== 修改个人信息 ==========

    public void updateProfile(User user)
    {
        User existing = userDao.findById(user.getUserId());
        if (existing == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()
                && !ValidationUtil.isEmail(user.getEmail()))
        {
            throw new ServiceException(40005, "邮箱格式错误");
        }

        int result = userDao.update(user);
        if (result > 0)
        {
            logService.logCustom(user, "UPDATE_PROFILE",
                    "用户 " + user.getUsername() + " 修改了个人信息");
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    public void changePassword(Integer userId, String oldPassword, String newPassword)
    {
        User user = userDao.findById(userId);
        if (user == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        if (!EncryptionUtil.verify(oldPassword, user.getPassword()))
        {
            throw new ServiceException(40004, "旧密码错误");
        }

        int result = userDao.updatePassword(userId, newPassword);
        if (result > 0)
        {
            logService.logCustom(user, "CHANGE_PASSWORD",
                    "用户 " + user.getUsername() + " 修改了登录密码");
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    // ========== 管理员 - 用户管理 ==========

    public void disableUser(User admin, Integer targetUserId)
    {
        if (admin == null || !"admin".equals(admin.getRole()))
        {
            throw new ServiceException(30001, "无权限");
        }

        User target = userDao.findById(targetUserId);
        if (target == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        if (targetUserId.equals(admin.getUserId()))
        {
            throw new ServiceException(10004, "不能禁用管理员自己");
        }

        int result = userDao.updateStatus(targetUserId, "disabled");
        if (result > 0)
        {
            logService.logDisableUser(admin, target);
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    public void enableUser(User admin, Integer targetUserId)
    {
        if (admin == null || !"admin".equals(admin.getRole()))
        {
            throw new ServiceException(30001, "无权限");
        }

        User target = userDao.findById(targetUserId);
        if (target == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        int result = userDao.updateStatus(targetUserId, "active");
        if (result > 0)
        {
            logService.logEnableUser(admin, target);
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    public void resetPassword(User admin, Integer targetUserId, String newPassword)
    {
        if (admin == null || !"admin".equals(admin.getRole()))
        {
            throw new ServiceException(30001, "无权限");
        }

        User target = userDao.findById(targetUserId);
        if (target == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        int result = userDao.updatePassword(targetUserId, newPassword);
        if (result > 0)
        {
            logService.logCustom(admin, "RESET_PASSWORD",
                    "管理员 " + admin.getUsername() + " 重置了用户 " +
                            target.getUsername() + "(" + target.getStudentId() + ") 的密码");
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    public void deleteUser(User admin, Integer targetUserId)
    {
        if (admin == null || !"admin".equals(admin.getRole()))
        {
            throw new ServiceException(30001, "无权限");
        }

        User target = userDao.findById(targetUserId);
        if (target == null)
        {
            throw new ServiceException(40002, "用户不存在");
        }

        if (targetUserId.equals(admin.getUserId()))
        {
            throw new ServiceException(10004, "不能删除管理员自己");
        }

        int result = userDao.delete(targetUserId);
        if (result > 0)
        {
            logService.logDeleteUser(admin, target);
        }
        else
        {
            throw new ServiceException(10004, "操作失败");
        }
    }

    // ========== 辅助方法 ==========

    public boolean isAdmin(User user)
    {
        return user != null && "admin".equals(user.getRole());
    }

    public boolean isActive(User user)
    {
        return user != null && "active".equals(user.getStatus());
    }

    public int count()
    {
        return userDao.count();
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        UserService service = new UserService();

        String testStudentId = "20240999";
        String testPassword = "123456";

        System.out.println("=== 测试用户注册 ===");
        User newUser = new User();
        newUser.setUsername("测试用户");
        newUser.setStudentId(testStudentId);
        newUser.setDepartment("计算机学院");
        newUser.setPhone("13888888888");
        newUser.setEmail("test999@example.com");
        newUser.setPassword(testPassword);
        newUser.setGender("男");
        newUser.setBirthday(java.time.LocalDate.of(2000, 1, 1));
        newUser.setHobbies("阅读,编程");
        newUser.setBio("测试账号");

        try
        {
            service.register(newUser);
            System.out.println("✅ 注册成功");
        }
        catch (ServiceException e)
        {
            System.out.println("⚠️ 注册中断: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        System.out.println("\n=== 测试登录（正确密码）===");
        try
        {
            User loggedIn = service.login(testStudentId, testPassword);
            System.out.println("✅ 登录成功，用户: " + loggedIn.getUsername());
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 登录失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        System.out.println("\n=== 测试登录（错误密码）===");
        try
        {
            service.login(testStudentId, "wrongpassword");
            System.out.println("❌ 登录成功（不应发生）");
        }
        catch (ServiceException e)
        {
            System.out.println("✅ 捕获预期异常: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        System.out.println("\n=== 测试分页查询 ===");
        List<User> pageList = service.findByPage(null, null, null, 1, 5);
        System.out.println("第1页用户数: " + pageList.size());
        System.out.println("用户总数: " + service.countByConditions(null, null, null));

        System.out.println("\n=== 测试修改密码 ===");
        User found = service.findByStudentId(testStudentId);
        if (found != null)
        {
            try
            {
                service.changePassword(found.getUserId(), testPassword, "new123456");
                System.out.println("✅ 修改密码成功");

                // 改回来
                service.changePassword(found.getUserId(), "new123456", testPassword);
                System.out.println("✅ 密码已改回");
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 修改密码失败: " + e.getMessage());
            }
        }
    }
}