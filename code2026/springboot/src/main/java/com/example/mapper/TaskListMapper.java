package com.example.mapper;

import com.example.entity.TaskList;
import com.example.vo.TaskListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 任务清单数据操作接口
 */
public interface TaskListMapper {

    List<TaskList> selectByTaskIdAndParentId(@Param("taskId") Integer taskId, @Param("parentId") Integer parentId);

    int updateById(TaskList taskList);

    // 新增单条清单
    int insert(TaskList taskList);

    // 批量新增清单
    int batchInsert(@Param("list") List<TaskList> taskList);

    // 根据ID删除清单
    int deleteById(Integer id);

    // 根据任务ID删除所有清单
    int deleteByTaskId(Integer taskId);

    // 根据任务ID查询所有清单
    List<TaskList> selectByTaskId(Integer taskId);

    // 根据ID查询清单
    TaskList selectById(Integer id);

    List<TaskListVO> selectByTaskIdWithParent(@Param("taskId") Integer taskId, @Param("parentId") Integer parentId);
}