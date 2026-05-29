package com.example.mapper;

import com.example.entity.Admin;
import com.example.entity.Skill;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// 操作技能相关数据接口 标准的CRUD方法
public interface SkillMapper {

        //新增
        int insert(Skill skill);

        //删除
        int deleteById(Integer id);

        //修改
        int updateById(Skill skill);

        //根据ID查询
        Skill selectById(Integer id);

        //查询所有
        List<Skill> selectAll(Skill skill);
    }