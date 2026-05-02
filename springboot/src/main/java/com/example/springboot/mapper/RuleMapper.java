package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.learning.course;
import com.example.springboot.entity.mysql.Rule;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface RuleMapper extends BaseMapper<Rule> {
    @Select("select * from rule where s_id is null")
    List<Rule> SelectDefList();

    @Select("select * from rule where s_id = #{sid}")
    List<Rule> SelectBySId(String sid);
}
