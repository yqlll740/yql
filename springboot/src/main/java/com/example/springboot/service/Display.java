package com.example.springboot.service;


import com.alibaba.fastjson.JSONArray;
import com.example.springboot.entity.info.*;
import com.example.springboot.entity.mysql.*;
import com.example.springboot.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;



//@Transactional
@Service
public class Display {
    @Autowired(required = false)
    private EmployeeMapper employeeMapper;
    @Autowired(required = false)
    private ForecastMapper forecastMapper;
    @Autowired(required = false)
    private PreferenceMapper preferenceMapper;
    @Autowired(required = false)
    private RuleMapper ruleMapper;
    @Autowired(required = false)
    private StoreMapper storeMapper;

//    --start-------------------规则设置----------------------------------------
    private void SetOpenRule(CurrentRule []currentRule,String value){
        String [] strings = value.split(",");
        currentRule[0].before = Double.parseDouble(strings[0]);
        currentRule[0].BeforeSizeDiv = Double.parseDouble(strings[1]);
    }

    private void SetCloseRule(CurrentRule []currentRule,String value){
        String [] strings = value.split(",");
        currentRule[0].after = Double.parseDouble(strings[0]);
        currentRule[0].AfterMinNum = Double.parseDouble(strings[1]);
        currentRule[0].AfterSizeDiv = Double.parseDouble(strings[2]);
    }

    private void SetTrafficRule(CurrentRule []currentRule,String value){
        String [] strings = value.split(",");
        currentRule[0].TrafficDiv = Double.parseDouble(strings[0]);
    }

    private void SetOrderRule(CurrentRule []currentRule,String value){
        String [] strings = value.split(",");
        currentRule[0].OrderTraffic = Double.parseDouble(strings[0]);
        currentRule[0].OrderNum = Double.parseDouble(strings[1]);
    }

    private void SetMinRule(CurrentRule []currentRules,String value){
        String [] strings = value.split(",");
        currentRules[0].MinNum = Double.parseDouble(strings[0]);
    }

    private void ScanRule(CurrentRule []currentRule,List<Rule> ruleList){
        for(Rule item:ruleList) {
            switch (item.getType()) {
                case "开店规则":
                    SetOpenRule(currentRule, item.getValue());
                    break;
                case "关店规则":
                    SetCloseRule(currentRule, item.getValue());
                    break;
                case "客流规则":
                    SetTrafficRule(currentRule, item.getValue());
                    break;
                case "秩序规则":
                    SetOrderRule(currentRule,item.getValue());
                    break;
                case "最少规则":
                    SetMinRule(currentRule,item.getValue());
                    break;
            }
        }
    }

    public CurrentRule SetRule(String Id){
        CurrentRule [] currentRule = {new CurrentRule()};
        //设置省缺规则
        List<Rule> DefRuleList = ruleMapper.SelectDefList();
        ScanRule(currentRule,DefRuleList);
        //设置门店规则
        List<Rule> SpeRuleList = ruleMapper.SelectBySId(Id);
        ScanRule(currentRule,SpeRuleList);
        return currentRule[0];
    }
//    ----end-----------------规则设置--------------------------------------



//    --start---------------班次安排-----------------------------------------
    //根据日期取得星期几
    public int GetWeek(Date date){
        int[] weeks = {7,1,2,3,4,5,6};
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int week_index = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if(week_index<0){
            week_index = 0;
        }
        return weeks[week_index];
    }
    //增加时间
    private Time UpdateTime(double value,Time SourceTime){
        String []strings = String.valueOf(SourceTime).split(":");
        int LongPart = (int)value;
        double DoublePart = new BigDecimal(String.valueOf(value))
                .subtract(new BigDecimal(LongPart)).doubleValue();
        strings[0] = String.valueOf(Integer.parseInt(strings[0])+LongPart);
        if(DoublePart!=0&&strings[1].equals("30")){
            strings[0] = String.valueOf(Integer.parseInt(strings[0])+1);
            strings[1] = "00";
        }else if(DoublePart!=0) {
            strings[1] = "30";
        }
        return Time.valueOf(strings[0]+":"+strings[1]+":"+strings[2]);
    }
    //处理预测表，按div划分
    private List<ProcessedForecast> ProcessForecast(List<Forecast> DayForecastList,double div,int week){
        double temp = div;
        double sum=0;
        if(week==6||week==7){
            DayForecastList.remove(0);
            DayForecastList.remove(0);
        }else{
            DayForecastList.remove(24);
            DayForecastList.remove(24);
        }
        List<ProcessedForecast> ProForeList = new ArrayList<>();
        ProcessedForecast one = new ProcessedForecast();
        one.StartTime = DayForecastList.get(0).getStartTime();
        for(Forecast item:DayForecastList){
            temp -=0.5;
            if(temp==0){
                one.EndTime = UpdateTime(div,one.StartTime);
                sum+=item.getTraffic();
                one.value = sum/2/div;
                ProForeList.add(one);
                one = new ProcessedForecast();
                temp = div;
                sum=0;
                one.StartTime = item.getEndTime();
            }else {
                sum +=item.getTraffic();
            }
        }
        return ProForeList;
    }
    //生成日班次
    public List<DayShift> CreateDayTimeSeg(String sId, Date date, CurrentRule currentRule){
        List<DayShift> DayShiftList = new ArrayList<>();
        List<Forecast> DayForecastList = forecastMapper.SelectByDate(sId,date);
        Store store = storeMapper.SelectBysId(sId);
        double div = 1;        //分割时段长
        int number = 0;    //班次数
        Time StartTime;
        Time EndTime;
        String time="";
        int num=0;//记录当前需要人数
        DayShift item;
        int week = GetWeek(date);
        //返回div划分后的预测数据
        List<ProcessedForecast> processedForecasts = ProcessForecast(DayForecastList,div,week);


        //开店
        //准备时间分解成整数部分和小数部分
        int BeforeLongPart = (int)currentRule.before;
        double BeforeDoublePart = new BigDecimal(String.valueOf(currentRule.before))
                .subtract(new BigDecimal(BeforeLongPart)).doubleValue();
        //开店前

        if(week==7 || week==6){
            if(BeforeDoublePart==0){
                time = String.format("%02d",10 - BeforeLongPart)+":00:00";
            }else{
                time = String.format("%02d",9 - BeforeLongPart)+":30:00";
            }
        }else{
            if(BeforeDoublePart==0){
                time = String.format("%02d",9 - BeforeLongPart)+":00:00";
            }else{
                time = String.format("%02d",8 - BeforeLongPart)+":30:00";
            }
        }
        StartTime = Time.valueOf(time);
        num = (int) (store.getSize()/currentRule.BeforeSizeDiv)+1;
        while(num!=0){
            item = new DayShift();
            item.StartTime = StartTime;
            item.number = number;
            number+=1;
            item.EndTime = processedForecasts.get(0).StartTime;
            DayShiftList.add(item);
            num-=1;
        }


        //开店中
        for(ProcessedForecast i:processedForecasts){
            //人数适配客流规则
            num+=i.value/currentRule.TrafficDiv+1;
            //人数适配最小规则
            num = Math.max(num,(int)currentRule.MinNum);
            //人数适配秩序规则
            if(i.value>=currentRule.OrderTraffic){
                num+=currentRule.OrderNum;
            }
            //动态调整班次,更新当前已经创建班次
            for(int j=0;j<DayShiftList.size();j++){
                DayShift itemDayShift = DayShiftList.get(j);
                if(!itemDayShift.finished) {
                    //判断当前班次剩余时间是否足够
                    if (!UpdateTime(4, itemDayShift.StartTime).before(i.EndTime)) {
                        itemDayShift.EndTime = i.EndTime;
                        num -= 1;

                        //拆分完全覆盖用餐时间的班次
                        if((!itemDayShift.StartTime.after(Time.valueOf("11:00:00"))
                                &&!itemDayShift.EndTime.before(Time.valueOf("14:00:00")))
                                ||(!itemDayShift.StartTime.after(Time.valueOf("17:00:00"))
                                &&!itemDayShift.EndTime.before(Time.valueOf("20:00:00")))){
                            DayShift item2 = new DayShift();
                            itemDayShift.EndTime = UpdateTime(div,itemDayShift.StartTime);
                            item2.EndTime = i.EndTime;
                            item2.StartTime = itemDayShift.EndTime;
                            item2.number = number;
                            item2.isEat = true;
                            number++;
                            DayShiftList.add(item2);
                        }

                        if (num == 0) {
                            break;
                        }
                    }else {
                        itemDayShift.finished = true;
                    }
                }
            }
            //当前班次不够创建新的班次
            while(num!=0){
                item = new DayShift();
                item.number = number;
                number+=1;
                item.StartTime = i.StartTime;
                item.EndTime = i.EndTime;


                DayShiftList.add(item);
                num-=1;
            }
        }

        //关店
        int AfterLongPart = (int)currentRule.after;
        double AfterDoublePart = new BigDecimal(String.valueOf(currentRule.after))
                .subtract(new BigDecimal(AfterLongPart)).doubleValue();
        if(week==7 || week==6){
            if(AfterDoublePart==0){
                time = String.format("%02d",22 + AfterLongPart)+":00:00";
            }else{
                time = String.format("%02d",22 + AfterLongPart)+":30:00";
            }
        }else{
            if(AfterDoublePart==0){
                time = String.format("%02d",21 + AfterLongPart)+":00:00";
            }else{
                time = String.format("%02d",21 + AfterLongPart)+":30:00";
            }
        }
        if(Integer.parseInt(time.split(":")[0])==24){
            time = "24:00:00";
        }
        EndTime = Time.valueOf(time);//关店打扫完的时间
        num = (int) (store.getSize()/currentRule.AfterSizeDiv)+1;
        num = (int) Math.max(num,currentRule.AfterMinNum);
        //动态调整班次,更新当前已经创建班次
        for(DayShift itemDayShift:DayShiftList){
            if(itemDayShift.finished) {
                //判断当前班次剩余时间是否足够
                if (UpdateTime(4, itemDayShift.StartTime).after(EndTime)) {
                    itemDayShift.EndTime = UpdateTime(div, itemDayShift.EndTime);
                    num -= 1;
                    if (num == 0) {
                        break;
                    }
                }
            }
        }
        //当前班次不够创建新的班次
        while(num!=0){
            item = new DayShift();
            item.number = number;
            number+=1;
            item.EndTime = EndTime;

            if(currentRule.after>=2){
                item.StartTime = DayForecastList.get(23).getEndTime();
            }else{
                item.StartTime = UpdateTime(div+currentRule.after-2,DayForecastList.get(23).getStartTime());
            }
            DayShiftList.add(item);
            num-=1;
        }

        //规范班次
        for(DayShift itemDayShift:DayShiftList){
            //加日期，星期
            itemDayShift.date = date;
            itemDayShift.week = GetWeek(date);
            //班次时长>=2
            if(UpdateTime(2, itemDayShift.StartTime).after(itemDayShift.EndTime)){
                if(itemDayShift.EndTime==UpdateTime(currentRule.after,DayForecastList.get(23).getEndTime())){
                    itemDayShift.StartTime = UpdateTime(-2,itemDayShift.EndTime);
                }else {
                    itemDayShift.EndTime = UpdateTime(2,itemDayShift.StartTime);
                }
            }
        }



        return DayShiftList;
    }
//---end--------------------生成日班次-------------------------------------------


//---start----------------------生成日排班,班次绑定员工id---------------------------------------------
    public double calculateTimeGapHour(String time1, String time2) {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "HH:mm:ss");
        double hour = 0;
        try {
            java.util.Date date1, date2;
            date1 = simpleDateFormat.parse(time1);
            date2 = simpleDateFormat.parse(time2);
            double millisecond = date2.getTime() - date1.getTime();
            hour = millisecond / (60 * 60 * 1000);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return hour;
    }

    private boolean SuitWorkDayPreference(Employee employee,DayShift dayShift){
        if(employee.getPreferenceList()!=null) {
            for(Preference item:employee.getPreferenceList()) {
                if (item != null&&item.getType().equals("工作日偏好")) {
                    String[] strings = item.getValue().split(",");
                    int week = GetWeek(dayShift.date);
                    for (String s : strings) {
                        if (Integer.parseInt(s) == week) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean SuitWorkTimePreference(Employee employee,DayShift dayShift){
        if(employee.getPreferenceList()!=null) {
            for(Preference item:employee.getPreferenceList()) {
                if (item != null&&item.getType().equals("工作时间偏好")) {
                    String[] strings = item.getValue().split(",");
                    for (String s : strings) {
                        String[] ss = s.split("-");
                        int week = GetWeek(dayShift.date);
                        return !dayShift.StartTime.after(Time.valueOf(ss[0] + ":00")) && !dayShift.EndTime.before(Time.valueOf(ss[1] + ":00"));
                    }
                }
            }
        }
        return false;
    }

    private boolean SuitTimeLengthPreference(Employee employee,DayShift dayShift){
        if(employee.getPreferenceList()!=null) {
            for (Preference item : employee.getPreferenceList()) {
                if (item != null&&item.getType().equals("班次时长偏好")) {
                    double hours = calculateTimeGapHour(String.valueOf(dayShift.StartTime), String.valueOf(dayShift.EndTime));
                    return hours == Integer.parseInt(item.getValue());
                }
            }
        }
        return false;
    }

    private int GetScore(Employee employee,DayShift dayShift){
        int score=0;
        if(SuitTimeLengthPreference(employee, dayShift)) score+=1;
        if(SuitWorkDayPreference(employee, dayShift)) score+=1;
        if(SuitWorkTimePreference(employee, dayShift)) score+=1;
        return score;
    }
    //判断员工是否合适
    private boolean SuitEmployee(DayShift dayShift,CurrentEmployeeWork currentEmployeeWork){
        double gapHour = calculateTimeGapHour(String.valueOf(dayShift.StartTime),String.valueOf(dayShift.EndTime));
        if(String.valueOf(dayShift.EndTime).equals("00:00:00")){
            gapHour = 24- Double.parseDouble(String.valueOf(dayShift.StartTime).split(":")[0]);
            if(String.valueOf(dayShift.StartTime).split(":")[1].equals("30")) gapHour-=0.5;
        }

        if(currentEmployeeWork.weekTime+gapHour>40){//一周大于40
            return false;
        }
        if(currentEmployeeWork.dayTime[dayShift.week]+gapHour>8){//一天大于8
            return false;
        }
        if(currentEmployeeWork.workRecords!=null) {
            for (WorkRecord record : currentEmployeeWork.workRecords) {
                //持续工作超过4小时
                if (record.date == dayShift.date && record.EndTime == dayShift.StartTime
                        && calculateTimeGapHour(String.valueOf(record.StartTime), String.valueOf(dayShift.EndTime)) > 4) {
                    return false;
                }
                //排到重叠时段
                if(record.date==dayShift.date){
                    if(!(record.EndTime.before(dayShift.StartTime)||record.StartTime.after(dayShift.EndTime))) return false;

                }
            }
        }

        return true;
    }
    //安排员工，更新员工工作信息
    private void SetEmployee(CurrentEmployeeWork currentEmployeeWork,DayShift dayShift){
        dayShift.employee=currentEmployeeWork.employee;
        dayShift.score=currentEmployeeWork.score;
        //加入工作记录
        WorkRecord item=new WorkRecord();
        item.date=dayShift.date;
        item.week=dayShift.week;
        item.StartTime=dayShift.StartTime;
        item.EndTime=dayShift.EndTime;
        item.score=currentEmployeeWork.score;
        item.number=dayShift.number;
        currentEmployeeWork.workRecords.add(item);
        //更新周、日时长
        double hours = calculateTimeGapHour(String.valueOf(dayShift.StartTime),String.valueOf(dayShift.EndTime));
        if(String.valueOf(dayShift.EndTime).equals("00:00:00")){
            hours = 24- Double.parseDouble(String.valueOf(dayShift.StartTime).split(":")[0]);
            if(String.valueOf(dayShift.StartTime).split(":")[1].equals("30")) hours-=0.5;
        }
        currentEmployeeWork.dayTime[dayShift.week]+=hours;
        currentEmployeeWork.weekTime+=hours;

        //记录上一个选的员工
        PreEmp = currentEmployeeWork.employee;
    }
    private void Back(CurrentEmployeeWork currentEmployeeWork,WorkRecord workRecord){
        double hours = calculateTimeGapHour(String.valueOf(workRecord.StartTime),String.valueOf(workRecord.EndTime));
        if(String.valueOf(workRecord.EndTime).equals("00:00:00")){
            hours = 24- Double.parseDouble(String.valueOf(workRecord.StartTime).split(":")[0]);
            if(String.valueOf(workRecord.StartTime).split(":")[1].equals("30")) hours-=0.5;
        }
        currentEmployeeWork.weekTime-=hours;
        currentEmployeeWork.dayTime[workRecord.week]-=hours;
        currentEmployeeWork.workRecords.remove(workRecord);
    }
    //检查记录是否有更优排班
    private void CheckRecord(CurrentEmployeeWork currentEmployeeWork,List<List<DayShift>> shift,List<CurrentEmployeeWork> currentEmployeeWorks){
        for(int i=0;i<currentEmployeeWork.workRecords.size();i++){
            WorkRecord item = currentEmployeeWork.workRecords.get(i);
            if(item.score<currentEmployeeWork.score){
//                WorkRecord temp = item;
                Back(currentEmployeeWork,item);
                if(SuitEmployee(shift.get(item.week-1).get(item.number),currentEmployeeWork)) {
                    SetEmployee(currentEmployeeWork, shift.get(item.week-1).get(item.number));
                    //深拷贝
                    List<CurrentEmployeeWork> newCur = new ArrayList<>();
                    CollectionUtils.mergeArrayIntoCollection(new Object[currentEmployeeWorks.size()], newCur);
                    Collections.copy(newCur, currentEmployeeWorks);

                    //赋分
                    for (CurrentEmployeeWork empWorkItem : newCur) {
                        empWorkItem.score = GetScore(empWorkItem.employee, shift.get(item.week-1).get(item.number));
                    }
                    //排序
                    Collections.reverse(newCur);
                    //为空出的班次重新安排
                    for (CurrentEmployeeWork empWorkItem : currentEmployeeWorks) {
                        if (empWorkItem.score > 0) {
                            if (SuitEmployee(shift.get(item.week-1).get(item.number), empWorkItem)) {
                                SetEmployee(empWorkItem, shift.get(item.week-1).get(item.number));
                                break;
                            }
                        }
                    }
                }else{
                    SetEmployee(currentEmployeeWork,shift.get(item.week-1).get(item.number));
                }
            }
        }
    }

    static Employee PreEmp=new Employee();
    // 创建一周班次列表
    public List<List<DayShift>> CreateDayShiftList(String sId, Date date, CurrentRule currentRule){
        //获取当前日期所在周的班次安排,0为周一6为周日
        int week = GetWeek(date);
        List<List<DayShift>> shift = new ArrayList<>();//装入一周的班次安排
        for(int i=1;i<8;i++){
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.DATE,i-week);
            List<DayShift> DayShiftList = CreateDayTimeSeg(sId, new java.sql.Date(cal.getTime().getTime()), currentRule);
            shift.add(DayShiftList);
        }

        List<Employee> employeeList = employeeMapper.SelectEmployeePreferenceBysId(sId);
        
        //初始化员工安排
        List<CurrentEmployeeWork> currentEmployeeWorks = new ArrayList<>();
        for(Employee i:employeeList){
            CurrentEmployeeWork j = new CurrentEmployeeWork();
            j.employee = i;
            currentEmployeeWorks.add(j);
        }
        for(List<DayShift> dayShifts:shift){
            for(DayShift dayShift:dayShifts){
                //赋分
                for(CurrentEmployeeWork empWorkItem:currentEmployeeWorks){
                    empWorkItem.score = GetScore(empWorkItem.employee,dayShift);
                }
                //排序
                Collections.reverse(currentEmployeeWorks);
                //判断员工是否合适
                boolean have=false;
                for(CurrentEmployeeWork empWorkItem:currentEmployeeWorks){
                    if(dayShift.isEat&&empWorkItem.employee.equals(PreEmp)) continue;
                    if(empWorkItem.score>0) {
                        if (SuitEmployee(dayShift, empWorkItem)) {
                            have=true;
                            SetEmployee(empWorkItem, dayShift);
                            break;
                        }
                    }
                }
                //没有员工则找是否有更合适的调班
                if(!have){
                    for(CurrentEmployeeWork empWorkItem:currentEmployeeWorks){
                        if(empWorkItem.score>0) {
                            if (!SuitEmployee(dayShift, empWorkItem)) {
                                CheckRecord(empWorkItem,shift,currentEmployeeWorks);
                                break;
                            }
                        }
                    }
                }
            }
        }
        return shift;
    }

    // 调整返回格式为Json
    public JSONObject ReturnData(List<List<DayShift>> DayShiftList){
        JSONObject jsonObject = new JSONObject();
        List<JSONObject> columnList = new ArrayList<>();
        JSONArray tableData = new JSONArray();

        String[] xingqi = {"monday","tuesday","wednesday","thursday","friday","saturday","sunday"};
        String[] xingqi2 = {"周一","周二","周三","周四","周五","周六","周日"};
        for (int i = 0; i < 7; i++) {
            JSONObject iCol = new JSONObject();
            iCol.put("prop",xingqi[i]);
            if(!DayShiftList.get(i).isEmpty())
            iCol.put("label",xingqi2[i]+'\n'+DayShiftList.get(i).get(0).date.toString());

            columnList.add(iCol);
        }
        List<List<RShift>> sL = new ArrayList<>();
        for(int i=0;i<8;i++){
            List<RShift> m = new ArrayList<>();
            sL.add(m);
        }
        Time start;
        Time end;
        for(List<DayShift> i:DayShiftList){
            int num =1;
            if(!i.isEmpty()) {
                start = i.get(0).StartTime;
                end = i.get(0).EndTime;
                RShift r = new RShift();
                for (DayShift j : i) {
                    if (j.StartTime.equals(start) && j.EndTime.equals(end)) {
                        r.num = num;
                        if (j.employee == null) {
                            r.emp.add("待定员工");
                        } else {
                            r.emp.add(j.employee.getEName());
                        }
                        r.start = j.StartTime;
                        r.end = j.EndTime;
                    } else {
                        sL.get(j.week).add(r);
                        r = new RShift();
                        num = num + 1;
                        r.num = num;
                        if (j.employee == null) {
                            r.emp.add("待定员工");
                        } else {
                            r.emp.add(j.employee.getEName());
                        }
                        r.start = j.StartTime;
                        r.end = j.EndTime;
                    }
                    start = j.StartTime;
                    end = j.EndTime;
                }
            }
        }

        for(int i=0;i<15;i++){
            JSONObject iTab = new JSONObject();
            for(int j=0;j<7;j++){
                String x="";
                if(i<sL.get(j+1).size()){
                    x = x+sL.get(j+1).get(i).start.toString()+"~"+sL.get(j+1).get(i).end.toString()+"\n";
                    for(String item:sL.get(j+1).get(i).emp){
                        x = x+item+"\n";
                    }
                }
                iTab.put(xingqi[j],x);

            }

            tableData.add(iTab);
        }

        jsonObject.put("columnList",columnList);
        jsonObject.put("tableData",tableData);


        return jsonObject;
    }

    //获取当天属于一年的第几周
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
    //返回周表
    public JSONObject ResultByWeek(List<List<DayShift>> DayShiftList,String sid) throws IOException {
        JSONObject jsonObject = new JSONObject();
        jsonObject  = ReturnData(DayShiftList);
        File file = new File("src/Results/Week/"+sid+GetWeekOfYear(DayShiftList.get(0).get(0).date.toString())+".txt");
        if (!file.exists()) {
            System.out.println("not exist");
            JSONObject jsonObj=new JSONObject();
            file.createNewFile();
            FileWriter writer = new FileWriter(file, false);
            writer.append(jsonObject.toJSONString());
            writer.flush();
            writer.close();
            return jsonObject;
        } else {
            System.out.println("exist");
            String content = "";
            InputStreamReader streamReader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            BufferedReader bufferedReader = new BufferedReader(streamReader);
            String builder = "";
            while ((content = bufferedReader.readLine()) != null)
                builder = builder + content;
            jsonObject = JSON.parseObject(builder);
            
            return jsonObject;
        }
    }

    //修改周表格式，加入show字段
    public JSONObject ChangeWeekResForm(JSONObject respond){
        JSONArray ja = (JSONArray) respond.get("tableData");
        for(int i=0;i<15;i++){

            for(Map.Entry<String,Object> entry:ja.getJSONObject(i).entrySet()){
                JSONObject j = new JSONObject();
                j.put("content",entry.getValue());
                j.put("show",true);
                entry.setValue(j);
            }

        }
        return respond;
    }

    //返回个人周表
    public JSONObject ResultByWeekAndEmp(JSONObject jsonObject,List<String> name){
        JSONArray ja = (JSONArray) jsonObject.getJSONArray("tableData");
        for(int i=0;i<15;i++){
            JSONObject j = ja.getJSONObject(i);
            for (Map.Entry<String,Object> entry : j.entrySet()) {
                if(!entry.getValue().toString().isEmpty()) {
                    String s = entry.getValue().toString().substring(0, 16);
                    boolean flag = false;
                    for (String n : name) {
                        if (entry.getValue().toString().contains(n)) {
                            s = s + "\n" + n;
                            flag = true;
                        }
                    }
                    if (flag) {
                        entry.setValue(s);
                    } else {
                        entry.setValue("");
                    }
                }

            }
        }
        return jsonObject;
    }

    //返回日表
    public JSONObject ResultByDay(List<List<DayShift>> DayShiftList,Date date,String sid) throws IOException {
        JSONObject jsonObject = new JSONObject();
        jsonObject  = ReturnData(DayShiftList);
        File file = new File("src/Results/Week/"+sid+GetWeekOfYear(DayShiftList.get(0).get(0).date.toString())+".txt");
        if (!file.exists()) {
            JSONObject jsonObj=new JSONObject();
            file.createNewFile();
            FileWriter writer = new FileWriter(file, false);
            writer.append(jsonObject.toJSONString());
            writer.flush();
            writer.close();
        } else {
            String content = "";
            InputStreamReader streamReader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            BufferedReader bufferedReader = new BufferedReader(streamReader);
            String builder = "";
            while ((content = bufferedReader.readLine()) != null)
                builder = builder + content;
            jsonObject = JSON.parseObject(builder);
        }
        String[] xingqi = {"monday","tuesday","wednesday","thursday","friday","saturday","sunday"};
        String[] xingqi2 = {"周一","周二","周三","周四","周五","周六","周日"};
        JSONObject newJ = new JSONObject();
        JSONObject iJ = new JSONObject();
        int w = GetWeek(date);
        JSONArray J = new JSONArray();
        Time st = Time.valueOf("07:00:00");
        for(int i=1;i<34;i++){
            iJ.put("prop",String.valueOf(i));
            iJ.put("label",st.toString().substring(0,5));
            st = UpdateTime(0.5,st);
            J.add(iJ);
            iJ = new JSONObject();
        }

        newJ.put("columnList2",J);
        iJ = new JSONObject();
        J = new JSONArray();        //name
        int[] icolList = new int[3];   //list
        List<int[]> colList = new ArrayList<>();
        JSONArray ja = (JSONArray) jsonObject.get("tableData");




        int colT=0;
        for(int i=0;i<15;i++){
            String s = ja.getJSONObject(i).get(xingqi[w-1]).toString().replace("\n"," ");

            String[] strings = s.split(" ");
            String[] stringT = strings[0].split("~");
            JSONArray tJ =  newJ.getJSONArray("columnList2");

            String a = "";
            String b = "";
            for (int j=0;j<tJ.size();j++) {
                if(!stringT[0].isEmpty() && !stringT[1].isEmpty()) {

                    if (tJ.getJSONObject(j).get("label").equals(stringT[0].substring(0,5)))
                        a = a+tJ.getJSONObject(j).get("prop").toString();
                    if (tJ.getJSONObject(j).get("label").equals(stringT[1].substring(0,5)))
                        b = b+tJ.getJSONObject(j).get("prop").toString();
                }
            }
            for(int j=1;j<strings.length;j++){
                if(!a.isEmpty() && !b.isEmpty()){
                    icolList[0] = Integer.parseInt(a);
                    icolList[1] = Integer.parseInt(b)-1;
                    icolList[2] = colT;
                    colList.add(icolList);
                    icolList = new int[3];
                    int x = Integer.parseInt(a);
                    for(int y=0;y<strings[j].length();y++){
                        iJ.put(String.valueOf(x+y),strings[j].substring(y,y+1));
                        
                    }
                    J.add(iJ);
                    iJ = new JSONObject();
                }
            }
            colT = colT+1;

        }
        newJ.put("tableData2",J);
        newJ.put("colList",colList);
        return newJ;
    }

    //返回满足条件的名字列表
    public List<String> ReturnNameList(String name){
        List<String> nameList = new ArrayList<>();
        String[] position = {"经理","副经理","小组长","店员"};
        Pattern pattern = Pattern.compile("^-?\\d+(\\.\\d+)?$");
        if(Arrays.asList(position).contains(name)){
            nameList = employeeMapper.SelectNameByPosition(name);
        }else if(pattern.matcher(name).matches()){
            nameList = employeeMapper.SelectNameById(name);
        }else{
            nameList.add(name);
        }

        return  nameList;
    }

    //返回按日分组
    public JSONObject DayByEmp(JSONObject data,List<String> nameList){
        JSONArray table = data.getJSONArray("tableData2");
        JSONArray colList = data.getJSONArray("colList");
        JSONArray rT = new JSONArray();
        JSONArray rC = new JSONArray();
        for(int i=0;i<table.size();i++){
            int s = colList.getJSONArray(i).getIntValue(0);
            String item = "";
            do {
                item = item+table.getJSONObject(i).getString(String.valueOf(s));
                s = s + 1;
                if(table.getJSONObject(i).getString(String.valueOf(s))==null) break;
            } while (!table.getJSONObject(i).getString(String.valueOf(s)).isEmpty());
            boolean f = false;
            for(String name:nameList){
                if(item.equals(name)){
                    f = true;
                }
            }
            if(f){
                rT.add(table.getJSONObject(i));
                rC.add(colList.getJSONArray(i));
            }
        }
        data.put("tableData2",rT);
        data.put("colList",rC);
        return data;
    }

    //返回工时清单
    public JSONArray GetWorkTime(JSONObject data,String sid){
        List<String> nameList = employeeMapper.SelectNameBysId(sid);
        JSONArray res = new JSONArray();
        double[][] workTime = new double[nameList.size()][8];
        //初始化时长为0
        for (int i = 0; i < nameList.size(); i++) {
            Arrays.fill(workTime[i], 0);
        }
        Dictionary<String,Object> dic = new Hashtable<>();
        dic.put("monday",0);
        dic.put("tuesday",1);
        dic.put("wednesday",2);
        dic.put("thursday",3);
        dic.put("friday",4);
        dic.put("saturday",5);
        dic.put("sunday",6);
        dic.put("total",7);



        JSONArray ja = data.getJSONArray("tableData");
        String[] key = ja.getJSONObject(0).keySet().toArray(new String[0]);
        //根据周表赋值时长
        for(int i=0;i<15;i++){
            JSONObject j = ja.getJSONObject(i);
            for(Map.Entry<String,Object> entry:j.entrySet()){
                for(int p=0;p<nameList.size();p++){
                    if(entry.getValue().toString().contains(nameList.get(p))){
                       String s = entry.getValue().toString().substring(0,8);
                       String e = entry.getValue().toString().substring(9,17);
                       double gap = calculateTimeGapHour(s,e);
                       workTime[p][(int) dic.get(entry.getKey().toString())] +=gap;
                    }
                }
            }
        }
        String[] xingqi = {"monday","tuesday","wednesday","thursday","friday","saturday","sunday"};
        //构造返回数组
        for(int i=0;i<nameList.size();i++){
            JSONObject ij = new JSONObject();
            ij.put("name",nameList.get(i));
            double total = 0;
            for(int j=0;j<7;j++){
                ij.put(xingqi[j],workTime[i][j]);
                total +=workTime[i][j];
            }
            ij.put("total",total);
            res.add(ij);
        }
        res.sort(Comparator.comparing(obj -> ((JSONObject) obj).getBigDecimal("total")));
        return res;
    }

    //排序日表
    public JSONObject sortDayCal(JSONObject data){
        JSONObject res = new JSONObject();
        res.put("columnList2",data.get("columnList2"));
        JSONArray tableData2 = data.getJSONArray("tableData2");
        List<int[]> colList = data.getJSONArray("colList").toJavaList(int[].class);
        JSONArray rT = new JSONArray();
        List<int[]> rC = new ArrayList<>();
        boolean[] flag = new boolean[tableData2.size()];
        for(int i=0;i<tableData2.size();i++) flag[i] = true;
        for(int i=0;i<tableData2.size();i++){
            int min = Integer.MAX_VALUE;
            int index = Integer.MAX_VALUE;
            for(int j=0;j<tableData2.size();j++){
                if(min>colList.get(j)[0]&&flag[j]){
                    index = j;
                    min = colList.get(j)[0];
                    flag[j] = false;
                }
            }
            if(index!=Integer.MAX_VALUE){
                rT.add(tableData2.get(index));
                rC.add(colList.get(index));
            }
        }
        res.put("tableData2",rT);
        res.put("colList",rC);

        return res;
    }

}

