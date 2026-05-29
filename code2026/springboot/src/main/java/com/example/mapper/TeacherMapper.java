package com.example.mapper;

import com.example.entity.Teacher;

import java.util.List;

public interface TeacherMapper {

    // 根据姓名模糊查询
    List<Teacher> selectAll(String name);

    // 删除
    int deleteById(Integer id);

    // 新增
    int insert(Teacher teacher);

    // 按姓名查询
    Teacher selectByUsername(String username);

    // 修改/更新
    void updateById(Teacher teacher);

    // 根据ID查询
    Teacher selectById(Integer id);

    //根据多个条件查询 姓名 班级...
    List<Teacher> selectAll(Teacher teacher);

}
