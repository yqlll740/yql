package com.example.springboot.entity.mysql;

import lombok.Data;

import java.sql.Date;
import java.sql.Time;

@Data
public class Forecast {
    private String sId;
    private Date date;
    private Time startTime;
    private Time endTime;
    private double traffic;
}
