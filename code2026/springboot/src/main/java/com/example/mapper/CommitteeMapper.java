package com.example.mapper;

import com.example.entity.Committee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommitteeMapper {

    // 基础CRUD
    int insert(Committee committee);
    int deleteById(Integer id);
    int updateById(Committee committee);

    List<Committee> selectAll(Committee committee);

    //单个版本 根据班级ID查询家委（用于新增时校验唯一性，返回单个）
    Committee selectSingleByClassroomId(Integer classroomId);

    //List版本 根据班级ID查询所有家委（家长端用，返回列表）
    List<Committee> selectListByClassroomId(Integer classroomId);

    //根据教师负责的班级查询家委（教师端用）- 带分页/名称过滤
    List<Committee> selectByTeacherId(@Param("teacherId") Integer teacherId, @Param("name") String name);

    //根据教师ID查询所有家委（不带分页）
    List<Committee> selectListByTeacherId(Integer teacherId);

    //关键：删除了上面的@Select注解，只保留方法定义（XML里已有完整映射）
    Committee selectById(Integer id);

}