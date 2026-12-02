package com.example.lostandfound.listener;

import com.example.lostandfound.service.FoundItemService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 招领启事过期自动检查监听器
 * 在 Web 容器启动时自动执行一次，并每天定时执行
 */
@WebListener
public class ExpireItemsListener implements ServletContextListener
{
    private final FoundItemService foundItemService = new FoundItemService();
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce)
    {
        System.out.println("========== [过期检查监听器] 正在初始化 ==========");

        // 创建一个单线程的定时任务线程池
        scheduler = Executors.newSingleThreadScheduledExecutor();

        // 1. 启动时立即执行一次 (延迟 5 秒执行，避免阻塞 Tomcat 启动)
        scheduler.schedule(() -> executeCheck("启动时自动检查"), 5, TimeUnit.SECONDS);

        // 2. 每天凌晨 2:00 执行一次 (这里简单处理，设定为启动后每 24 小时执行一次)
        scheduler.scheduleAtFixedRate(() -> executeCheck("每日定时检查"), 24, 24, TimeUnit.HOURS);

        System.out.println("========== [过期检查监听器] 初始化完成 ==========");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce)
    {
        // Tomcat 关闭时，关闭线程池
        if (scheduler != null)
        {
            scheduler.shutdownNow();
            System.out.println("========== [过期检查监听器] 已销毁，资源释放 ==========");
        }
    }

    /**
     * 执行过期检查的具体逻辑
     */
    private void executeCheck(String taskType)
    {
        try
        {
            System.out.println("[过期检查监听器] 开始执行任务: " + taskType);
            int expiredCount = foundItemService.checkAndExpireItems();

            if (expiredCount > 0)
            {
                System.out.println("[过期检查监听器] 成功将 " + expiredCount + " 条招领启事标记为已过期");
            }
            else
            {
                System.out.println("[过期检查监听器] 没有需要标记的的过期招领启事");
            }
        }
        catch (Exception e)
        {
            System.err.println("[过期检查监听器] 执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}