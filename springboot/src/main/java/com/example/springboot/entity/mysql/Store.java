package com.example.springboot.entity.mysql;

import lombok.Data;

@Data
public class Store {
    private String sId;
    private String sName;
    private String address;
    private double size;
}
