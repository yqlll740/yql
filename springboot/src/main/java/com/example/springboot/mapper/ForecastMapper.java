package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.mysql.Forecast;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.sql.Date;
import java.util.List;

@Mapper
public interface ForecastMapper extends BaseMapper<Forecast> {

    @Select("select * from forecast where date = #{date} and s_id = #{sId}")
    List<Forecast> SelectByDate(String sId,Date date);
}
