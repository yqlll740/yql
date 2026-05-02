package com.example.springboot.entity.info;

import lombok.Data;

@Data
public class CurrentRule {
    //客流规则
    public double TrafficDiv;    //每TrafficDivNum个客流安排一个员工
    //开店规则
    public double before;           //开店before小时前准备
    public double BeforeSizeDiv;    //当值员工数为门店面积除以BeforeSizeDiv
    //关店规则
    public double after;            //关店after小时内需要当值
    public double AfterMinNum;           //当值最小人数
    public double AfterSizeDiv;     //当值员工数为门店面积除以AfterSizeDiv
    //秩序规则
    public double OrderTraffic;        //客流达到OrderTraffic时需要人员维护秩序
    public double OrderNum;             //维护秩序人数
    //最少规则
    public double MinNum;           //最少MinNum人值班
}
