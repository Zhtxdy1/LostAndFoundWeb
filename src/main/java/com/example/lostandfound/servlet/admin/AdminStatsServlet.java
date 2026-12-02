package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.service.StatisticsService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.Map;

@WebServlet({
        "/api/admin/stats/dashboard", "/api/admin/stats/category",
        "/api/admin/stats/trend", "/api/admin/stats/comparison",
        "/api/admin/stats/location", "/api/admin/stats/ranking"
})
public class AdminStatsServlet extends BaseServlet
{
    private final StatisticsService statsService = new StatisticsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {


        try
        {
            String path = request.getServletPath();

            if ("/api/admin/stats/dashboard".equals(path))
            {
                Map<String, Object> data = new HashMap<>();

                // 1. 今日/本月统计 (内部直接映射为前端需要的字段)
                Map<String, Object> todayStats = new HashMap<>();
                var today = statsService.getTodayStats();
                todayStats.put("lostCount", today.getLostCount());
                todayStats.put("foundCount", today.getFoundCount());
                todayStats.put("claimCount", today.getClaimSuccessCount());
                data.put("todayStats", todayStats);

                Map<String, Object> monthStats = new HashMap<>();
                var month = statsService.getMonthStats();
                monthStats.put("lostCount", month.getMonthLostCount());
                monthStats.put("foundCount", month.getMonthFoundCount());
                monthStats.put("claimCount", month.getMonthClaimSuccessCount());
                data.put("monthStats", monthStats);

                // 2. 分类统计
                data.put("categoryStats", statsService.getLostCategoryStats());

                // 3. 用户活跃度排行榜 (不再是物品排行)
                data.put("ranking", statsService.getUserRanking(10));

                // 4. 地点排行
                data.put("locationStats", statsService.getTopLocations(5));

                JsonUtil.sendSuccess(response, data);
            }
            else if ("/api/admin/stats/trend".equals(path))
            {
                // 前端要求返回字段为 month, lostCount, foundCount
                // 重新构造趋势数据，把寻物和招领合并到一个对象里
                int months = getIntParam(request, "months", 6);

                var lostTrend = statsService.getLostTrend(months);
                var foundTrend = statsService.getFoundTrend(months); // 需要增加获取招领趋势的方法

                // 用 Map 合并数据
                Map<String, Map<String, Object>> trendMap = new java.util.TreeMap<>();

                for (var t : lostTrend)
                {
                    trendMap.putIfAbsent(t.getMonth(), new HashMap<>());
                    trendMap.get(t.getMonth()).put("month", t.getMonth());
                    trendMap.get(t.getMonth()).put("lostCount", t.getCount());
                    trendMap.get(t.getMonth()).put("foundCount", 0L);
                }
                for (var t : foundTrend)
                {
                    trendMap.putIfAbsent(t.getMonth(), new HashMap<>());
                    trendMap.get(t.getMonth()).put("month", t.getMonth());
                    trendMap.get(t.getMonth()).putIfAbsent("lostCount", 0L);
                    trendMap.get(t.getMonth()).put("foundCount", t.getCount());
                }

                JsonUtil.sendSuccess(response, new java.util.ArrayList<>(trendMap.values()));
            }
            else if ("/api/admin/stats/category".equals(path))
            {
                JsonUtil.sendSuccess(response, statsService.getLostCategoryStats());
            }
            else if ("/api/admin/stats/comparison".equals(path))
            {
                JsonUtil.sendSuccess(response, statsService.getComparisonData());
            }
            else if ("/api/admin/stats/location".equals(path))
            {
                int limit = getIntParam(request, "limit", 10);
                JsonUtil.sendSuccess(response, statsService.getTopLocations(limit));
            }
            else if ("/api/admin/stats/ranking".equals(path))
            {
                int limit = getIntParam(request, "limit", 10);
                JsonUtil.sendSuccess(response, statsService.getTopLostItems(limit));
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}