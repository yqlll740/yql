package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.mysql.Employee;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
    @Select("select * from employee where s_id = #{sId}")
    @Results(
            {
                    @Result(column = "e_id", property = "eId"),
                    @Result(column = "e_name",property = "eName"),
                    @Result(column = "email",property = "email"),
                    @Result(column = "s_id",property = "sId"),
                    @Result(column = "e_id",property = "preferenceList",javaType = List.class,
                    many = @Many(select = "com.example.springboot.mapper.PreferenceMapper.SelectByEId")),
            }
    )
    List<Employee> SelectEmployeePreferenceBysId(String sId);

    @Select("select e_name from employee where position = #{position}")
    List<String> SelectNameByPosition(String position);

    @Select("select e_name from employee where e_id = #{eId}")
    List<String> SelectNameById(String eId);

    @Select("select e_name from employee where s_id = #{sId}")
    List<String> SelectNameBysId(String sId);
}
