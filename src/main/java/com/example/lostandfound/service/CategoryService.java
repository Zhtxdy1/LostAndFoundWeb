package com.example.lostandfound.service;

import com.example.lostandfound.dao.CategoryDao;
import com.example.lostandfound.dao.FoundItemDao;
import com.example.lostandfound.dao.LostItemDao;
import com.example.lostandfound.model.Category;
import com.example.lostandfound.model.User;
import com.example.lostandfound.util.Constants;
import com.example.lostandfound.util.ServiceException;
import com.example.lostandfound.util.ValidationUtil;

import java.util.List;

/**
 * 物品分类管理服务
 */
public class CategoryService
{
    private final CategoryDao categoryDao = new CategoryDao();
    private final LostItemDao lostItemDao = new LostItemDao();
    private final FoundItemDao foundItemDao = new FoundItemDao();
    private final LogService logService = new LogService();

    /**
     * 新增分类
     */
    public void addCategory(User admin, String categoryName)
    {
        checkAdmin(admin);

        if (ValidationUtil.isEmpty(categoryName))
        {
            throw new ServiceException(10001, "分类名称不能为空");
        }

        String name = categoryName.trim();
        if (categoryDao.findByName(name) != null)
        {
            throw new ServiceException(10005, "数据已存在，该分类名已被使用");
        }

        Category category = new Category(name);
        int result = categoryDao.insert(category);

        if (result <= 0)
        {
            throw new ServiceException(10004, "新增分类失败");
        }

        logService.logCustom(admin, "ADD_CATEGORY",
                "管理员 " + admin.getUsername() + " 新增了物品分类：" + name);
    }

    /**
     * 修改分类名称
     */
    public void updateCategory(User admin, Integer categoryId, String newName)
    {
        checkAdmin(admin);

        if (categoryId == null)
        {
            throw new ServiceException(10001, "分类ID不能为空");
        }
        if (ValidationUtil.isEmpty(newName))
        {
            throw new ServiceException(10001, "分类名称不能为空");
        }

        Category existing = categoryDao.findById(categoryId);
        if (existing == null)
        {
            throw new ServiceException(50003, "分类不存在");
        }

        String newNameTrimmed = newName.trim();
        Category nameCheck = categoryDao.findByName(newNameTrimmed);
        if (nameCheck != null && !nameCheck.getCategoryId().equals(categoryId))
        {
            throw new ServiceException(10005, "数据已存在，该分类名已被使用");
        }

        String oldName = existing.getCategoryName();
        existing.setCategoryName(newNameTrimmed);
        int result = categoryDao.update(existing);

        if (result <= 0)
        {
            throw new ServiceException(10004, "修改分类失败");
        }

        logService.logCustom(admin, "UPDATE_CATEGORY",
                "管理员 " + admin.getUsername() + " 将分类 '" + oldName + "' 修改为 '" + newNameTrimmed + "'");
    }

    /**
     * 删除分类
     */
    public void deleteCategory(User admin, Integer categoryId)
    {
        checkAdmin(admin);

        if (categoryId == null)
        {
            throw new ServiceException(10001, "分类ID不能为空");
        }

        Category category = categoryDao.findById(categoryId);
        if (category == null)
        {
            throw new ServiceException(50003, "分类不存在");
        }

        // 检查引用
        if (isCategoryReferenced(categoryId))
        {
            throw new ServiceException(50004, "该分类已被物品引用，无法删除");
        }

        int result = categoryDao.delete(categoryId);

        if (result <= 0)
        {
            throw new ServiceException(10004, "删除分类失败");
        }

        logService.logCustom(admin, "DELETE_CATEGORY",
                "管理员 " + admin.getUsername() + " 删除了物品分类：" +
                        category.getCategoryName() + "(ID:" + categoryId + ")");
    }

    /**
     * 初始化默认分类
     */
    public int initDefaultCategories(User admin)
    {
        checkAdmin(admin);

        int count = categoryDao.insertDefaultCategories();

        if (count > 0)
        {
            logService.logCustom(admin, "INIT_CATEGORIES",
                    "管理员 " + admin.getUsername() + " 初始化了 " + count + " 条默认分类");
        }
        return count;
    }

    /**
     * 获取所有分类列表
     */
    public List<Category> findAll()
    {
        return categoryDao.findAll();
    }

    public Category findById(Integer categoryId)
    {
        return categoryDao.findById(categoryId);
    }

    public Category findByName(String categoryName)
    {
        return categoryDao.findByName(categoryName);
    }

    public int count()
    {
        return categoryDao.count();
    }

    /**
     * 检查分类是否被引用
     */
    public boolean isCategoryReferenced(Integer categoryId)
    {
        if (categoryId == null)
        {
            return false;
        }

        int lostCount = lostItemDao.countByCategoryId(categoryId);
        if (lostCount > 0)
        {
            return true;
        }

        int foundCount = foundItemDao.countByCategoryId(categoryId);
        return foundCount > 0;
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
        CategoryService service = new CategoryService();
        UserService userService = new UserService();

        User admin = userService.findByStudentId("20240002");
        if (admin == null || !Constants.ROLE_ADMIN.equals(admin.getRole()))
        {
            System.out.println("❌ 未找到管理员用户（学号: 20240002），请先设置 role='admin'");
            return;
        }

        System.out.println("=== 测试查询所有分类 ===");
        List<Category> all = service.findAll();
        System.out.println("当前分类数: " + all.size());

        // 1. 测试新增分类
        System.out.println("\n=== 测试新增分类 ===");
        try
        {
            service.addCategory(admin, "测试分类-A");
            System.out.println("✅ 新增分类成功");
        }
        catch (ServiceException e)
        {
            System.out.println("❌ 新增失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 测试重复新增（应报10005错误）
        try
        {
            service.addCategory(admin, "测试分类-A");
            System.out.println("❌ 测试失败：重复新增居然成功了");
        }
        catch (ServiceException e)
        {
            System.out.println("✅ 成功拦截重复新增: " + e.getMessage() + " (Code: " + e.getCode() + ")");
        }

        // 2. 测试修改分类
        System.out.println("\n=== 测试修改分类 ===");
        Category testCategory = service.findByName("测试分类-A");
        if (testCategory != null)
        {
            try
            {
                service.updateCategory(admin, testCategory.getCategoryId(), "测试分类-B");
                System.out.println("✅ 修改分类成功");

                Category updated = service.findById(testCategory.getCategoryId());
                System.out.println("修改后名称: " + updated.getCategoryName());
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 修改失败: " + e.getMessage());
            }
        }

        // 3. 测试删除分类
        System.out.println("\n=== 测试删除分类 ===");
        Category toDelete = service.findByName("测试分类-B");
        if (toDelete != null)
        {
            try
            {
                service.deleteCategory(admin, toDelete.getCategoryId());
                System.out.println("✅ 删除分类成功");
            }
            catch (ServiceException e)
            {
                System.out.println("❌ 删除失败: " + e.getMessage() + " (Code: " + e.getCode() + ")");
            }
        }

        // 4. 测试权限拦截
        System.out.println("\n=== 测试权限拦截 ===");
        User normalUser = userService.findByStudentId("20240001");
        if (normalUser != null)
        {
            try
            {
                service.addCategory(normalUser, "违规分类");
                System.out.println("❌ 测试失败：普通用户成功添加了分类");
            }
            catch (ServiceException e)
            {
                System.out.println("✅ 成功拦截无权限操作: " + e.getMessage() + " (Code: " + e.getCode() + ")");
            }
        }

        System.out.println("\n测试完成！");
    }
}