package com.example.springboot.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.example.springboot.entity.info.CurrentRule;
import com.example.springboot.entity.info.DayShift;
import com.example.springboot.entity.learning.user;
import com.example.springboot.mapper.userMapper;
import com.example.springboot.service.Display;
import com.example.springboot.service.Save;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

@RestController
@CrossOrigin
public class DisplayController {

    @Autowired(required=false)
    private userMapper userMapper;

    @Autowired(required = false)
    private Display display;

    @ApiOperation("按周查看排班")
    @GetMapping("/api/week-schedules")
    public JSONObject CalByWeek(String sid,String day) throws IOException {

        CurrentRule currentRule = display.SetRule(sid);
        System.out.println(day.substring(0,10));
        System.out.println(sid);
        Date date = Date.valueOf(day.substring(0,10));
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        date = Date.valueOf(sdf.format(cal.getTime()).substring(0,10));
        List<List<DayShift>> DayShiftList = display.CreateDayShiftList(sid,date,currentRule);
        JSONObject respond = display.ResultByWeek(DayShiftList,sid);
        respond.put("day",day);
        respond = display.ChangeWeekResForm(respond);

        return respond;
    }

    @ApiOperation("按周查看分组排班")
    @GetMapping("/api/week-grouped-schedules")
    public JSONObject CalByWeekGroup(String sid,String day,String name) throws IOException {
        //全部转换为name

        List<String> nameList = display.ReturnNameList(name);


        System.out.println("day"+day);
        CurrentRule currentRule = display.SetRule(sid);
        System.out.println(day.substring(0,10));
        System.out.println(sid);
        Date date = Date.valueOf(day.substring(0,10));
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        date = Date.valueOf(sdf.format(cal.getTime()).substring(0,10));
        List<List<DayShift>> DayShiftList = display.CreateDayShiftList(sid,date,currentRule);
        JSONObject respond = display.ResultByWeek(DayShiftList,sid);
        respond.put("day",day);
        return display.ChangeWeekResForm(display.ResultByWeekAndEmp(respond,nameList));
    }

    @ApiOperation("按日查看排班")
    @GetMapping("/api/day-schedules")
    public JSONObject CalByDay(String sid,String day) throws IOException {

        CurrentRule currentRule = display.SetRule(sid);
        System.out.println(day);
        System.out.println(day.substring(0,10));
        System.out.println(sid);
        Date date = Date.valueOf(day.substring(0,10));
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        date = Date.valueOf(sdf.format(cal.getTime()).substring(0,10));
        List<List<DayShift>> DayShiftList = display.CreateDayShiftList(sid,date,currentRule);

        JSONObject respond = display.ResultByDay(DayShiftList,date,sid);
        respond = display.sortDayCal(respond);


        return respond;
    }

    @ApiOperation("按日查看分组排班")
    @GetMapping("/api/day-grouped-schedules")
    public JSONObject CalByDayGroup(String sid,String day,String name) throws IOException {

        List<String> nameList = display.ReturnNameList(name);

        CurrentRule currentRule = display.SetRule(sid);
        System.out.println(day);
        System.out.println(day.substring(0,10));
        System.out.println(sid);
        Date date = Date.valueOf(day.substring(0,10));
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        date = Date.valueOf(sdf.format(cal.getTime()).substring(0,10));
        List<List<DayShift>> DayShiftList = display.CreateDayShiftList(sid,date,currentRule);
        System.out.println("list");
        System.out.println(DayShiftList);

        JSONObject respond = display.ResultByDay(DayShiftList,date,sid);
        System.out.println(respond);
        respond = display.DayByEmp(respond,nameList);

        return respond;
    }

    @ApiOperation("查看工时清单")
    @GetMapping("/api/work-times")
    public JSONArray ShowWorkTime(String sid, String day) throws IOException {
        CurrentRule currentRule = display.SetRule(sid);
        System.out.println(day.substring(0,10));
        System.out.println(sid);
        Date date = Date.valueOf(day.substring(0,10));
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        date = Date.valueOf(sdf.format(cal.getTime()).substring(0,10));
        List<List<DayShift>> DayShiftList = display.CreateDayShiftList(sid,date,currentRule);
        JSONObject respond = display.ResultByWeek(DayShiftList,sid);
        JSONArray res = display.GetWorkTime(respond,sid);
        return res;
    }


}
