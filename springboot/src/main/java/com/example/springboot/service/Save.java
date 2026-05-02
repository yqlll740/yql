package com.example.springboot.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Map;


@Service
public class Save {
    public String GetWeekOfYear(String dateStr){
        SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(df.parse(dateStr));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        //设置每周第一天为周一 默认每周第一天为周日
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        //获取当前日期所在周周日
        calendar.set(Calendar.DAY_OF_WEEK,Calendar.SUNDAY);
        return String.valueOf(calendar.get(Calendar.YEAR)).
                concat(String.valueOf(calendar.get(Calendar.WEEK_OF_YEAR)));


    }

    public String SaveWeekCal(JSONArray columnList,JSONArray DataTable, String secretKey, String day,String sid) throws IOException {

        String sK = "123456";
        if (sK.equals(secretKey)) {
            for(int i=0;i<15;i++){
                JSONObject j = DataTable.getJSONObject(i);
                for(Map.Entry<String,Object> entry: j.entrySet()){
                    JSONObject q = (JSONObject) entry.getValue();
                    String s = q.getString("content");
                    entry.setValue(s);
                }
            }

            JSONObject savRes = new JSONObject();
            savRes.put("columnList",columnList);
            savRes.put("tableData",DataTable);
            String filename = "src/Results/Week/"+sid+GetWeekOfYear(day.substring(0, 10))+".txt";
            System.out.println(filename);
            File file = new File(filename);
            if (file.exists()) {

                FileWriter writer = new FileWriter(file, false);
                writer.append(savRes.toJSONString());
                writer.flush();
                writer.close();
                return "保存成功！";
            }else{
                return "保存失败！请重试！";
            }
        }else{
            return "权限错误，保存失败！";
        }

    }
}
