package com.example.lostandfound.service;

import com.example.lostandfound.dao.FoundItemDao;
import com.example.lostandfound.dao.LostItemDao;
import com.example.lostandfound.dto.MatchResult;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.util.ServiceException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能匹配服务
 */
public class MatchService
{
    // ========== 匹配阈值与权重常量 ==========
    private static final double MATCH_THRESHOLD = 60.0;
    private static final double WEIGHT_CATEGORY = 0.30;
    private static final double WEIGHT_LOCATION = 0.30;
    private static final double WEIGHT_TIME = 0.15;
    private static final double WEIGHT_KEYWORD = 0.25;

    // 时间分段得分
    private static final int TIME_DAYS_LEVEL1 = 1;
    private static final int TIME_DAYS_LEVEL2 = 5;
    private static final int TIME_DAYS_LEVEL3 = 14;

    // 日期格式化
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LostItemDao lostItemDao = new LostItemDao();
    private final FoundItemDao foundItemDao = new FoundItemDao();

    // ========== 核心匹配方法 ==========

    /**
     * 根据一条寻物启事，匹配所有符合条件的招领启事
     */
    public List<MatchResult> matchLostWithFound(LostItem lostItem)
    {
        if (lostItem == null)
        {
            throw new ServiceException(50001, "寻物不存在");
        }

        List<FoundItem> foundItems = foundItemDao.findByPage(
                null, null, null, null, null, null,
                FoundItem.STATUS_APPROVED, 1, 1000
        );

        if (foundItems.isEmpty())
        {
            return new ArrayList<>();
        }

        // 【修改点】使用 Map 进行去重，key 为 targetId (即 foundId)
        Map<Integer, MatchResult> resultMap = new HashMap<>();

        for (FoundItem found : foundItems)
        {
            // 类别不同直接跳过
            if (!lostItem.getCategoryId().equals(found.getCategoryId()))
            {
                continue;
            }

            MatchResult result = calculateMatch(lostItem, found);
            if (result != null && result.getTotalScore() >= MATCH_THRESHOLD)
            {
                int targetId = result.getTargetId();
                // 如果不存在，或者新算出的得分比原来的高，则放入/替换
                if (!resultMap.containsKey(targetId) || result.getTotalScore() > resultMap.get(targetId).getTotalScore())
                {
                    resultMap.put(targetId, result);
                }
            }
        }

        List<MatchResult> results = new ArrayList<>(resultMap.values());
        results.sort((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()));
        return results;
    }

    /**
     * 根据一条招领启事，匹配所有符合条件的寻物启事
     */
    public List<MatchResult> matchFoundWithLost(FoundItem foundItem)
    {
        if (foundItem == null)
        {
            throw new ServiceException(50001, "招领不存在");
        }

        List<LostItem> lostItems = lostItemDao.findByPage(
                null, null, null, null, null, null,
                LostItem.STATUS_APPROVED, 1, 1000
        );

        if (lostItems.isEmpty())
        {
            return new ArrayList<>();
        }

        // 【修改点】使用 Map 进行去重，key 为 targetId (即 lostId)
        Map<Integer, MatchResult> resultMap = new HashMap<>();

        for (LostItem lost : lostItems)
        {
            if (!foundItem.getCategoryId().equals(lost.getCategoryId()))
            {
                continue;
            }

            MatchResult result = calculateMatch(lost, foundItem);
            if (result != null && result.getTotalScore() >= MATCH_THRESHOLD)
            {
                int targetId = result.getTargetId();
                if (!resultMap.containsKey(targetId) || result.getTotalScore() > resultMap.get(targetId).getTotalScore())
                {
                    resultMap.put(targetId, result);
                }
            }
        }

        List<MatchResult> results = new ArrayList<>(resultMap.values());
        results.sort((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()));
        return results;
    }

    public List<MatchResult> getTopMatchesForLost(Integer lostId, int limit)
    {
        LostItem lost = lostItemDao.findById(lostId);
        if (lost == null)
        {
            throw new ServiceException(50001, "寻物不存在");
        }

        List<MatchResult> results = matchLostWithFound(lost);
        return results.stream().limit(limit).collect(Collectors.toList());
    }

    public List<MatchResult> getTopMatchesForLost(Integer lostId)
    {
        return getTopMatchesForLost(lostId, 5);
    }

    // ========== 核心计算逻辑 (保持不变) ==========

    private MatchResult calculateMatch(LostItem lost, FoundItem found)
    {
        double categoryScore = (lost.getCategoryId().equals(found.getCategoryId())) ? 100.0 : 0.0;
        if (categoryScore == 0)
        {
            return null;
        }

        double locationScore = calculateLocationScore(lost.getLostLocation(), found.getFoundLocation());
        double timeScore = calculateTimeScore(lost.getLostTime(), found.getFoundTime());
        double keywordScore = calculateKeywordScore(lost.getItemName(), found.getItemName());

        double totalScore = WEIGHT_CATEGORY * categoryScore +
                WEIGHT_LOCATION * locationScore +
                WEIGHT_TIME * timeScore +
                WEIGHT_KEYWORD * keywordScore;

        MatchResult result = new MatchResult();
        result.setTargetId(found.getFoundId());
        result.setTargetType("found");
        result.setItemName(found.getItemName());
        result.setCategoryName(found.getCategoryName() != null ? found.getCategoryName() : "未知分类");
        result.setLocation(found.getFoundLocation());
        result.setTime(found.getFoundTime() != null ? found.getFoundTime().format(DATE_FORMATTER) : "");
        result.setImagePath(found.getImagePath());
        result.setUserId(found.getUserId());
        result.setUsername(found.getUsername() != null ? found.getUsername() : "匿名用户");

        result.setCategoryScore(categoryScore);
        result.setLocationScore(locationScore);
        result.setTimeScore(timeScore);
        result.setKeywordScore(keywordScore);
        result.setTotalScore(totalScore);

        return result;
    }

    private double calculateLocationScore(String location1, String location2)
    {
        if (location1 == null || location1.trim().isEmpty() ||
                location2 == null || location2.trim().isEmpty())
        {
            return 0.0;
        }

        String loc1 = location1.trim();
        String loc2 = location2.trim();

        if (loc1.contains(loc2) || loc2.contains(loc1))
        {
            return 100.0;
        }

        Set<String> keywords1 = extractKeywords(loc1);
        Set<String> keywords2 = extractKeywords(loc2);
        if (keywords1.isEmpty() || keywords2.isEmpty())
        {
            return 0.0;
        }

        Set<String> intersection = new HashSet<>(keywords1);
        intersection.retainAll(keywords2);
        Set<String> union = new HashSet<>(keywords1);
        union.addAll(keywords2);

        double ratio = (double) intersection.size() / union.size();
        if (ratio >= 0.5)
        {
            return 50.0;
        }
        else if (ratio > 0)
        {
            return 30.0;
        }
        return 0.0;
    }

    private double calculateTimeScore(LocalDateTime lostTime, LocalDateTime foundTime)
    {
        if (lostTime == null || foundTime == null)
        {
            return 0.0;
        }

        long daysDiff = Math.abs(ChronoUnit.DAYS.between(lostTime, foundTime));

        if (daysDiff <= TIME_DAYS_LEVEL1)
        {
            return 100.0;
        }
        else if (daysDiff <= TIME_DAYS_LEVEL2)
        {
            return 50.0;
        }
        else if (daysDiff <= TIME_DAYS_LEVEL3)
        {
            return 20.0;
        }
        else
        {
            return 0.0;
        }
    }

    private double calculateKeywordScore(String itemName1, String itemName2)
    {
        if (itemName1 == null || itemName1.trim().isEmpty() ||
                itemName2 == null || itemName2.trim().isEmpty())
        {
            return 0.0;
        }

        Set<String> keywords1 = extractKeywords(itemName1);
        Set<String> keywords2 = extractKeywords(itemName2);

        if (keywords1.isEmpty() && keywords2.isEmpty())
        {
            return 50.0;
        }
        if (keywords1.isEmpty() || keywords2.isEmpty())
        {
            return 0.0;
        }

        Set<String> intersection = new HashSet<>(keywords1);
        intersection.retainAll(keywords2);
        Set<String> union = new HashSet<>(keywords1);
        union.addAll(keywords2);

        double ratio = (double) intersection.size() / union.size();
        return Math.round(ratio * 100.0);
    }

    private Set<String> extractKeywords(String text)
    {
        if (text == null || text.trim().isEmpty())
        {
            return new HashSet<>();
        }

        String[] parts = text.split("[\\s,，、]+");
        return Arrays.stream(parts)
                .filter(s -> s.length() >= 2)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }
}