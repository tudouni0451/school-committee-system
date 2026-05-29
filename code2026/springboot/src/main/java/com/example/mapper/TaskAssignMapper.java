package com.example.mapper;

import com.example.entity.TaskAssign;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskAssignMapper {
    // 批量插入分配记录
    int batchInsert(List<TaskAssign> list);

    // 根据任务ID查询分配记录
    List<TaskAssign> selectByTaskId(Integer taskId);

    // 修改分配记录（手动调整）
    int updateById(TaskAssign taskAssign);

    List<TaskAssign> selectByParentId(@Param("parentId") Integer parentId);

    void deleteByTaskId(@Param("taskId") Integer taskId);

    void deleteByTaskListId(@Param("taskListId") Integer taskListId);

    List<TaskAssign> selectByTaskListId(@Param("taskListId") Integer taskListId);

    void insert(TaskAssign taskAssign);

    int deleteById(Integer id);

    TaskAssign selectById(Integer id);

    // 根据清单ID和家长ID查询分配记录 - 只保留方法声明，删除 @Select 注解
    TaskAssign selectByTaskListIdAndParentId(@Param("taskListId") Integer taskListId, @Param("parentId") Integer parentId);
}