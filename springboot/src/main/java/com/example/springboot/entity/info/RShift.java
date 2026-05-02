package com.example.springboot.entity.info;

import lombok.Data;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

@Data
public class RShift {
    public int num;
    public List<String> emp = new ArrayList<>();
    public Time start;
    public Time end;
}
