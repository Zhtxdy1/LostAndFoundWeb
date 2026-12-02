package com.example.lostandfound.dto;

/**
 * 地点热度统计 DTO
 */
public class LocationStat
{
    private String location;
    private long count;

    public LocationStat()
    {
    }

    public LocationStat(String location, long count)
    {
        this.location = location;
        this.count = count;
    }

    public String getLocation()
    {
        return location;
    }

    public void setLocation(String location)
    {
        this.location = location;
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