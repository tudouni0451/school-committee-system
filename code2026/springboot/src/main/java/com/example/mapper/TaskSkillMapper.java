package com.example.mapper;

import com.example.entity.Skill;
import com.example.entity.TaskSkill;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TaskSkillMapper {

    // 基础CRUD
    int insert(TaskSkill taskSkill);
    int deleteById(Integer id);
    int updateById(TaskSkill taskSkill);
    TaskSkill selectById(Integer id);
    List<TaskSkill> selectAll(TaskSkill taskSkill);

    // 自定义方法
    List<Integer> selectSkillIdsByTaskId(Integer taskId);
    List<TaskSkill> selectByTaskId(Integer taskId);
    int deleteByTaskId(Integer taskId);
    int deleteByTaskIdAndSkillId(@Param("taskId") Integer taskId, @Param("skillId") Integer skillId);

    List<Skill> selectSkillsByTaskId(Integer taskId);
}