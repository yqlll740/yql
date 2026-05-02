package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.learning.user;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface userMapper extends BaseMapper<user> {
//    @Select("select * from user")
//    public List<user> find();

    @Select("select * from user")
    @Results(
            {
                    @Result(column = "id",property = "id"),
                    @Result(column = "name",property = "name"),
                    @Result(column = "password",property = "password"),
                    @Result(column = "id",property = "courses",javaType = List.class,
                    many=@Many(select = "com.example.springboot.mapper.courseMapper.selectbyuid")),

            }
    )
    List<user> ReadUserAndCourse();
}
