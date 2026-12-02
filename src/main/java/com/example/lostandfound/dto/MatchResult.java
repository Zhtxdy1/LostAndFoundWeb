package com.example.lostandfound.dto;

/**
 * 智能匹配结果 DTO
 */
public class MatchResult
{
    private Integer targetId;       // 目标物品ID（招领或寻物ID）
    private String targetType;      // 类型: lost / found
    private String itemName;        // 物品名称
    private String categoryName;    // 分类名称
    private String location;        // 地点
    private String time;            // 时间（格式化为yyyy-MM-dd）
    private String imagePath;       // 图片路径
    private Integer userId;         // 发布者ID
    private String username;        // 发布者姓名

    private double categoryScore;   // 分类得分
    private double locationScore;   // 地点得分
    private double timeScore;       // 时间得分
    private double keywordScore;    // 关键字得分
    private double totalScore;      // 总分

    public MatchResult()
    {
    }

    // Getters and Setters
    public Integer getTargetId()
    {
        return targetId;
    }

    public void setTargetId(Integer targetId)
    {
        this.targetId = targetId;
    }

    public String getTargetType()
    {
        return targetType;
    }

    public void setTargetType(String targetType)
    {
        this.targetType = targetType;
    }

    public String getItemName()
    {
        return itemName;
    }

    public void setItemName(String itemName)
    {
        this.itemName = itemName;
    }

    public String getCategoryName()
    {
        return categoryName;
    }

    public void setCategoryName(String categoryName)
    {
        this.categoryName = categoryName;
    }

    public String getLocation()
    {
        return location;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getTime()
    {
        return time;
    }

    public void setTime(String time)
    {
        this.time = time;
    }

    public String getImagePath()
    {
        return imagePath;
    }

    public void setImagePath(String imagePath)
    {
        this.imagePath = imagePath;
    }

    public Integer getUserId()
    {
        return userId;
    }

    public void setUserId(Integer userId)
    {
        this.userId = userId;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public double getCategoryScore()
    {
        return categoryScore;
    }

    public void setCategoryScore(double categoryScore)
    {
        this.categoryScore = categoryScore;
    }

    public double getLocationScore()
    {
        return locationScore;
    }

    public void setLocationScore(double locationScore)
    {
        this.locationScore = locationScore;
    }

    public double getTimeScore()
    {
        return timeScore;
    }

    public void setTimeScore(double timeScore)
    {
        this.timeScore = timeScore;
    }

    public double getKeywordScore()
    {
        return keywordScore;
    }

    public void setKeywordScore(double keywordScore)
    {
        this.keywordScore = keywordScore;
    }

    public double getTotalScore()
    {
        return totalScore;
    }

    public void setTotalScore(double totalScore)
    {
        this.totalScore = totalScore;
    }
}