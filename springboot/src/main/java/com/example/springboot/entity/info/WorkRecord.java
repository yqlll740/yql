package com.example.springboot.entity.info;

import lombok.Data;

import java.sql.Date;
import java.sql.Time;

@Data
public class WorkRecord {//工作记录
    public int number;      //标识DayShift的id
    public Date date;       //日期
    public int week;        //周几
    public Time StartTime;
    public Time EndTime;
    public int score;
}
