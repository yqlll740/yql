package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.mysql.Employee;
import com.example.springboot.entity.mysql.Preference;
import com.example.springboot.entity.mysql.Rule;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface PreferenceMapper extends BaseMapper<Preference> {
    @Select("select * from preference where e_id = #{eid}")
    List<Preference> SelectByEId(String eid);

    @Select("select * from preference where e_id = #{eId} and type = #{type}")
    Preference SelectByeIdPreType(String eId,String type);
}
