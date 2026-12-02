package com.example.lostandfound.dto;

/**
 * 排行榜项 DTO（用于仪表盘排行榜，如热门丢失物品）
 */
public class RankingItem
{
    private String itemName;
    private long count;

    public RankingItem()
    {
    }

    public RankingItem(String itemName, long count)
    {
        this.itemName = itemName;
        this.count = count;
    }

    public String getItemName()
    {
        return itemName;
    }

    public void setItemName(String itemName)
    {
        this.itemName = itemName;
    }

    public long getCount()
    {
        return count;
    }

    public void setCount(long count)
    {
        this.count = count;
    }
}