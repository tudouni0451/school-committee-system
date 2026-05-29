package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Collect;
import com.example.mapper.CollectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

//收藏业务处理
@Service
public class CollectService {

    @Resource // 注入数据库操作对象
    private CollectMapper collectMapper;

    //新增：自动设置收藏时间，再插入数据库
    public void add(Collect collect) {
        collect.setTime(DateUtil.now()); // 设置当前时间
        collectMapper.insert(collect);
    }

    //删除
    public void deleteById(Integer id) {
        collectMapper.deleteById(id);
    }

    //修改
    public void updateById(Collect collect) {
        collectMapper.updateById(collect);
    }

    //根据ID查询
    public Collect selectById(Integer id) {
        return collectMapper.selectById(id);
    }

    //查询所有
    public List<Collect> selectAll(Collect collect) {
        return collectMapper.selectAll(collect);
    }

    //分页查询
    public PageInfo<Collect> selectPage(Collect collect, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize); //开启分页
        List<Collect> list = collectMapper.selectAll(collect);
        return PageInfo.of(list); //封装分页结果返回
    }

}