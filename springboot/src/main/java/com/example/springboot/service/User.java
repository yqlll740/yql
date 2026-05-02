package com.example.springboot.service;

import com.example.springboot.entity.mysql.Employee;
import com.example.springboot.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
@Service
public class User {
    @Autowired(required = false)
    private EmployeeMapper employeeMapper;

    public String login(String account,String password){

        List<Employee> employeeList = employeeMapper.selectList(null);
        //挑选目标账号
        boolean flag = false;
        String position = "";
        for(Employee employee:employeeList){
            if(employee.getEId().equals(account)){
                flag=true;
                position= position+employee.getPosition();
            }
        }
        if(flag&&password.equals("123456")){
            if(position.equals("经理")){
                return "administrators";
            }else{
                return "wokers";
            }
        }else{
            return "error!";
        }
    }
}
