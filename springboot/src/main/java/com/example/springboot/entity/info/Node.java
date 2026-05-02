package com.example.springboot.entity.info;

import com.example.springboot.entity.mysql.Employee;
import lombok.Data;

@Data
public class Node {
    public Employee employee;
    public DayShift dayShift;
    public int score;

}
