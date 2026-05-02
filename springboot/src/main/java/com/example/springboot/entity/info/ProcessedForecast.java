package com.example.springboot.entity.info;

import lombok.Data;

import java.sql.Time;

@Data
public class ProcessedForecast {
    public double value;
    public Time StartTime;
    public Time EndTime;
}
