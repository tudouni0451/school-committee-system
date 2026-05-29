package com.example.mapper;

import com.example.entity.Classroom;
import com.example.entity.TeacherClassroom;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TeacherClassroomMapper {

    // 基础CRUD
    int insert(TeacherClassroom teacherClassroom);

    int deleteById(Integer id);

    int deleteByTeacherId(Integer teacherId);

    List<Integer> selectClassroomIdsByTeacherId(Integer teacherId);

    List<TeacherClassroom> selectByTeacherId(Integer teacherId);

    // 根据教师ID查询班级列表
    List<Classroom> selectClassroomsByTeacherId(Integer teacherId);

    // 批量插入
    int batchInsert(@Param("teacherId") Integer teacherId, @Param("classroomIds") List<Integer> classroomIds);
}