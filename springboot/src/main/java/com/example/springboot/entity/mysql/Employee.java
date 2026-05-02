package com.example.springboot.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

@Data
public class Employee {
    private String eId;
    private String eName;
    private String email;
    private String position;
    private String sId;
    @TableField(exist = false)
    private List<Preference> preferenceList;
}
