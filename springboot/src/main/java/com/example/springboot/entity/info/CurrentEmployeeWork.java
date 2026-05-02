package com.example.springboot.entity.info;

import com.example.springboot.entity.mysql.Employee;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CurrentEmployeeWork implements Comparable<CurrentEmployeeWork>{//当前员工工作安排
    public Employee employee;
    public double[] dayTime=new double[8];  //记录一周中每天的当前工作时长
    public double weekTime;     //记录一周总工作时长
    public List<WorkRecord> workRecords = new ArrayList<>();//记录员工当前的工作记录
    public int score;
    @Override
    public int compareTo(CurrentEmployeeWork o) {
        // TODO Auto-generated method stub
        return this.score - o.score;
    }
}
