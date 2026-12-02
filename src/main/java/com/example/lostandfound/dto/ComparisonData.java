package com.example.lostandfound.dto;

/**
 * 对比数据 DTO（用于仪表盘对比图）
 */
public class ComparisonData
{
    private long lostCount;
    private long foundCount;
    private long claimCount;

    public ComparisonData()
    {
    }

    public ComparisonData(long lostCount, long foundCount, long claimCount)
    {
        this.lostCount = lostCount;
        this.foundCount = foundCount;
        this.claimCount = claimCount;
    }

    public long getLostCount()
    {
        return lostCount;
    }

    public void setLostCount(long lostCount)
    {
        this.lostCount = lostCount;
    }

    public long getFoundCount()
    {
        return foundCount;
    }

    public void setFoundCount(long foundCount)
    {
        this.foundCount = foundCount;
    }

    public long getClaimCount()
    {
        return claimCount;
    }

    public void setClaimCount(long claimCount)
    {
        this.claimCount = claimCount;
    }
}