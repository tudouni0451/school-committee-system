package com.example.mapper;

import com.example.entity.Collect;

import java.util.List;

//数据库操作接口：只定义方法，不写实现
public interface CollectMapper {

        //新增
        int insert(Collect collect);

        //删除
        int deleteById(Integer id);

        //修改
        int updateById(Collect collect);

        //根据ID查询
        Collect selectById(Integer id);

        //查询所有
        List<Collect> selectAll(Collect collect);

    }