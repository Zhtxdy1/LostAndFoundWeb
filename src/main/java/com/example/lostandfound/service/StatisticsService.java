package com.example.lostandfound.service;

import com.example.lostandfound.dao.ClaimApplicationDao;
import com.example.lostandfound.dao.FoundItemDao;
import com.example.lostandfound.dao.LostItemDao;
import com.example.lostandfound.dto.*;
import com.example.lostandfound.model.ClaimApplication;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计服务
 */
public class StatisticsService
{
    private final ClaimApplicationDao claimDao = new ClaimApplicationDao();
    private final LostItemDao lostItemDao = new LostItemDao();
    private final FoundItemDao foundItemDao = new FoundItemDao();

    // ========== 热门地点关键词列表 ==========
    private static final String[] LOCATION_KEYWORDS = {
            "图书馆", "食堂", "教学楼", "宿舍",
            "体育馆", "实验楼", "办公楼", "操场", "超市"
    };

    // ========== 1. 认领成功率 ==========

    public double getSuccessRate()
    {
        int total = claimDao.count();
        if (total == 0)
        {
            return 0.0;
        }
        int approved = claimDao.countByStatus(ClaimApplication.STATUS_APPROVED);
        return (double) approved / total * 100;
    }

    // ========== 2. 各类别失物占比 ==========

    public List<CategoryStat> getLostCategoryStats()
    {
        List<Object[]> raw = lostItemDao.countGroupByCategory();
        long total = lostItemDao.count();
        return buildCategoryStats(raw, total);
    }

    // ========== 3. 各类别招领占比 ==========

    public List<CategoryStat> getFoundCategoryStats()
    {
        List<Object[]> raw = foundItemDao.countGroupByCategory();
        long total = foundItemDao.count();
        return buildCategoryStats(raw, total);
    }

    // ========== 4. 高频丢失物品 Top 10 ==========

    public List<RankingItem> getTopLostItems(int limit)
    {
        List<Object[]> raw = lostItemDao.countGroupByItemName(limit);
        List<RankingItem> result = new ArrayList<>();
        for (Object[] row : raw)
        {
            result.add(new RankingItem(
                    (String) row[0],
                    (long) row[1]
            ));
        }
        return result;
    }

    // ========== 5. 热门地点 Top 5 ==========

    public List<LocationStat> getTopLocations(int limit)
    {
        List<String> allLocations = new ArrayList<>();
        allLocations.addAll(getAllLostLocations());
        allLocations.addAll(getAllFoundLocations());

        Map<String, Long> keywordCount = new HashMap<>();
        for (String location : allLocations)
        {
            if (location == null || location.trim().isEmpty())
            {
                continue;
            }
            String keyword = extractLocationKeyword(location);
            if (keyword != null)
            {
                keywordCount.put(keyword, keywordCount.getOrDefault(keyword, 0L) + 1);
            }
        }

        List<Map.Entry<String, Long>> sorted = new ArrayList<>(keywordCount.entrySet());
        sorted.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        List<LocationStat> result = new ArrayList<>();
        int count = 0;
        for (Map.Entry<String, Long> entry : sorted)
        {
            if (count >= limit)
            {
                break;
            }
            result.add(new LocationStat(entry.getKey(), entry.getValue()));
            count++;
        }
        return result;
    }

    // ========== 6. 今日数据 ==========

    public TodayStats getTodayStats()
    {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        long lostCount = lostItemDao.countByDateRange(todayStart, todayEnd);
        long foundCount = foundItemDao.countByDateRange(todayStart, todayEnd);
        long claimSuccessCount = claimDao.countByDateRangeAndStatus(
                todayStart, todayEnd, ClaimApplication.STATUS_APPROVED
        );

        return new TodayStats(lostCount, foundCount, claimSuccessCount);
    }

    // ========== 7. 本月数据 ==========

    public MonthStats getMonthStats()
    {
        LocalDateTime monthStart = LocalDateTime.of(
                LocalDate.now().getYear(),
                LocalDate.now().getMonth(),
                1,
                0, 0, 0
        );
        LocalDateTime monthEnd = monthStart.plusMonths(1).minusSeconds(1);

        long lostCount = lostItemDao.countByDateRange(monthStart, monthEnd);
        long foundCount = foundItemDao.countByDateRange(monthStart, monthEnd);
        long claimSuccessCount = claimDao.countByDateRangeAndStatus(
                monthStart, monthEnd, ClaimApplication.STATUS_APPROVED
        );

        return new MonthStats(lostCount, foundCount, claimSuccessCount);
    }

    // ========== 8. 丢物趋势（最近N个月） ==========

    public List<MonthTrend> getLostTrend(int months)
    {
        List<Object[]> raw = lostItemDao.countGroupByMonth(months);
        List<MonthTrend> result = new ArrayList<>();
        for (Object[] row : raw)
        {
            result.add(new MonthTrend(
                    (String) row[0],
                    (long) row[1]
            ));
        }
        return result;
    }

    // ========== 9. 对比数据（适配 API 文档，返回当月总量对比） ==========

    /**
     * 获取寻物、招领、认领的总量对比数据 (用于仪表盘)
     */
    public ComparisonData getComparisonData()
    {
        long lostCount = lostItemDao.count();
        long foundCount = foundItemDao.count();
        long claimCount = claimDao.count();

        return new ComparisonData(lostCount, foundCount, claimCount);
    }

    // ========== 10. 用户活跃度排行榜 ==========
    public List<Map<String, Object>> getUserRanking(int limit)
    {
        // 纯内存计算：分别取最近 10000 条，按 userId 分组统计
        // 数据量小（课设），直接做。如果数据量大需要写 SQL。
        Map<Integer, Integer> countMap = new HashMap<>();

        List<LostItem> lostList = lostItemDao.findByPage(null, null, null, null, null, null, null, 1, 10000);
        for (LostItem item : lostList)
        {
            countMap.put(item.getUserId(), countMap.getOrDefault(item.getUserId(), 0) + 1);
        }

        List<FoundItem> foundList = foundItemDao.findByPage(null, null, null, null, null, null, null, 1, 10000);
        for (FoundItem item : foundList)
        {
            countMap.put(item.getUserId(), countMap.getOrDefault(item.getUserId(), 0) + 1);
        }

        // 排序
        List<Map.Entry<Integer, Integer>> sorted = new ArrayList<>(countMap.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        // 取出前 N 个，并查用户名
        List<Map<String, Object>> result = new ArrayList<>();
        com.example.lostandfound.dao.UserDao userDao = new com.example.lostandfound.dao.UserDao();
        int count = 0;
        for (Map.Entry<Integer, Integer> entry : sorted)
        {
            if (count >= limit) break;

            Integer userId = entry.getKey();
            com.example.lostandfound.model.User u = userDao.findById(userId);
            if (u != null)
            {
                Map<String, Object> map = new HashMap<>();
                map.put("userId", u.getUserId());
                map.put("username", u.getUsername());
                map.put("count", entry.getValue());
                result.add(map);
                count++;
            }
        }
        return result;
    }

    // 在 StatisticsService.java 里补充：
    public List<MonthTrend> getFoundTrend(int months)
    {
        List<Object[]> raw = foundItemDao.countGroupByMonth(months);
        List<MonthTrend> result = new ArrayList<>();
        for (Object[] row : raw)
        {
            result.add(new MonthTrend((String) row[0], (long) row[1]));
        }
        return result;
    }

    // ========== 私有辅助方法 ==========

    private List<CategoryStat> buildCategoryStats(List<Object[]> raw, long total)
    {
        List<CategoryStat> result = new ArrayList<>();
        for (Object[] row : raw)
        {
            String name = (String) row[0];
            long count = (long) row[1];
            double percentage = total > 0 ? (double) count / total * 100 : 0.0;
            result.add(new CategoryStat(name, count, percentage));
        }
        return result;
    }

    private List<String> getAllLostLocations()
    {
        // 修复：改用 findByPage 取前 10000 条代替 findAll
        return lostItemDao.findByPage(null, null, null, null, null, null, null, 1, 10000)
                .stream()
                .map(item -> item.getLostLocation())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> getAllFoundLocations()
    {
        // 修复：改用 findByPage 取前 10000 条代替 findAll
        return foundItemDao.findByPage(null, null, null, null, null, null, null, 1, 10000)
                .stream()
                .map(item -> item.getFoundLocation())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private String extractLocationKeyword(String location)
    {
        for (String keyword : LOCATION_KEYWORDS)
        {
            if (location.contains(keyword))
            {
                return keyword;
            }
        }
        return null;
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        StatisticsService service = new StatisticsService();

        System.out.println("=== 数据统计测试 ===");

        System.out.println("\n1. 认领成功率: " + String.format("%.2f%%", service.getSuccessRate()));

        System.out.println("\n2. 各类别失物占比:");
        for (CategoryStat stat : service.getLostCategoryStats())
        {
            System.out.println("   " + stat.getCategoryName() + ": " +
                    stat.getCount() + " 件 (" +
                    String.format("%.1f%%", stat.getPercentage()) + ")");
        }

        System.out.println("\n3. 各类别招领占比:");
        for (CategoryStat stat : service.getFoundCategoryStats())
        {
            System.out.println("   " + stat.getCategoryName() + ": " +
                    stat.getCount() + " 件 (" +
                    String.format("%.1f%%", stat.getPercentage()) + ")");
        }

        System.out.println("\n4. 高频丢失物品 Top 10:");
        List<RankingItem> topItems = service.getTopLostItems(10);
        if (topItems.isEmpty())
        {
            System.out.println("   暂无数据");
        }
        else
        {
            int rank = 1;
            for (RankingItem item : topItems)
            {
                // 修复：使用 getItemName()
                System.out.println("   " + rank++ + ". " + item.getItemName() + " (" + item.getCount() + " 次)");
            }
        }

        System.out.println("\n5. 热门地点 Top 5:");
        List<LocationStat> topLocations = service.getTopLocations(5);
        for (LocationStat stat : topLocations)
        {
            // 修复：使用 getLocation()
            System.out.println("   " + stat.getLocation() + ": " + stat.getCount() + " 次");
        }

        TodayStats today = service.getTodayStats();
        System.out.println("\n6. 今日数据:");
        System.out.println("   今日寻物: " + today.getLostCount());
        System.out.println("   今日招领: " + today.getFoundCount());
        System.out.println("   今日成功认领: " + today.getClaimSuccessCount());

        MonthStats month = service.getMonthStats();
        System.out.println("\n7. 本月数据:");
        System.out.println("   本月寻物: " + month.getMonthLostCount());
        System.out.println("   本月招领: " + month.getMonthFoundCount());
        System.out.println("   本月成功认领: " + month.getMonthClaimSuccessCount());

        System.out.println("\n8. 丢物趋势（最近12个月）:");
        for (MonthTrend trend : service.getLostTrend(12))
        {
            System.out.println("   " + trend.getMonth() + ": " + trend.getCount() + " 件");
        }

        System.out.println("\n9. 总量对比数据:");
        ComparisonData comparison = service.getComparisonData();
        System.out.println("   总寻物: " + comparison.getLostCount());
        System.out.println("   总招领: " + comparison.getFoundCount());
        System.out.println("   总认领: " + comparison.getClaimCount());

        System.out.println("\n测试完成！");
    }
}