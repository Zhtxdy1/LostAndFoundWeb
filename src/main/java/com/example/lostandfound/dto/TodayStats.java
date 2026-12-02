package com.example.lostandfound.dto;

public class TodayStats
{
    private long lostCount;             // 改：去掉了 today 前缀
    private long foundCount;            // 改：去掉了 today 前缀
    private long claimSuccessCount;     // 改：去掉了 today 前缀

    public TodayStats()
    {
    }

    public TodayStats(long lostCount, long foundCount, long claimSuccessCount)
    {
        this.lostCount = lostCount;
        this.foundCount = foundCount;
        this.claimSuccessCount = claimSuccessCount;
    }

    public long getLostCount() { return lostCount; }
    public void setLostCount(long lostCount) { this.lostCount = lostCount; }

    public long getFoundCount() { return foundCount; }
    public void setFoundCount(long foundCount) { this.foundCount = foundCount; }

    public long getClaimSuccessCount() { return claimSuccessCount; }
    public void setClaimSuccessCount(long claimSuccessCount) { this.claimSuccessCount = claimSuccessCount; }
}