package com.example.mapper;

import com.example.entity.TaskSubmit;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TaskSubmitMapper {
    int insert(TaskSubmit submit);

    int updateById(TaskSubmit submit);

    TaskSubmit selectById(Integer id);

    List<TaskSubmit> selectByParentId(@Param("parentId") Integer parentId, @Param("status") String status);

    List<TaskSubmit> selectByStatus(@Param("status") String status); // 教师端按状态查询

    List<TaskSubmit> selectByTaskAssignId(@Param("taskAssignId") Integer taskAssignId);

    TaskSubmit selectLatestByTaskAssignId(@Param("taskAssignId") Integer taskAssignId);

}