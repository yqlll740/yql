package com.example.springboot.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.example.springboot.service.Save;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;


@RestController
@CrossOrigin
public class SaveController {
    @Autowired(required = false)
    private Save save;

    @ApiOperation("编辑排班表")
    @PostMapping("/api/week-schedules")
    public JSONObject SaveWeekCal(HttpServletRequest request) throws IOException {
        JSONObject jr = JSONObject.parseObject(request.getReader().readLine());
        Calendar cal = Calendar.getInstance();
        Date date = Date.valueOf(jr.getString("day").substring(0,10));
        cal.setTime(date);
        cal.add(Calendar.DATE,1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String s = sdf.format(cal.getTime()).substring(0,10);

        JSONObject res = new JSONObject();
        JSONArray preD = JSON.parseArray(jr.getJSONArray("DataTable").toJSONString());
        res.put("tableData",preD);
        String alert = save.SaveWeekCal(jr.getJSONArray("columnList"),jr.getJSONArray("DataTable"),
                jr.get("secretKey").toString(),s,jr.getString("sid"));
        res.put("alert",alert);

        return res;
    }
}
