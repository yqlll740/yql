package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.learning.course;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface courseMapper extends BaseMapper<course> {

    @Select("select * from course where uid = #{uid}")
    List<course> selectbyuid(int uid);
}
