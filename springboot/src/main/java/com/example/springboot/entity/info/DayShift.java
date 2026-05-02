package com.example.springboot.entity.info;

import com.example.springboot.entity.mysql.Employee;
import lombok.Data;

import java.sql.Date;
import java.sql.Time;

@Data
public class DayShift {
    public Date date;
    public int week;
    public int number;
    public Time StartTime;
    public Time EndTime;
    public boolean finished=false;
    public Employee employee;
    public int score;           //契合度
    public boolean isEat=false;
}
