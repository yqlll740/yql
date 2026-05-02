package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.mysql.Store;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface StoreMapper extends BaseMapper<Store> {
    @Select("select * from store where s_id = #{sId}")
    Store SelectBysId(String sId);
}
