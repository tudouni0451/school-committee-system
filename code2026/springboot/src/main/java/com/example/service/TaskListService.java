package com.example.service;

import com.example.entity.TaskList;
import com.example.mapper.TaskListMapper;
import com.example.vo.TaskListVO;
import jakarta.annotation.Resource; // 修正为jakarta包
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务清单服务层
 */
@Service
public class TaskListService {

    @Resource
    private TaskListMapper taskListMapper;

    public List<TaskList> selectByTaskIdAndParent(Integer taskId, Integer parentId) {
        return taskListMapper.selectByTaskIdAndParentId(taskId, parentId);
    }

    /**
     * 根据任务ID查询所有清单
     */
    public List<TaskList> selectByTaskId(Integer taskId) {
        return taskListMapper.selectByTaskId(taskId);
    }

    // 其他方法（新增/删除）如果需要可以保留，核心先实现查询
    public int insert(TaskList taskList) {
        return taskListMapper.insert(taskList);
    }

    public int batchInsert(List<TaskList> list) {
        return taskListMapper.batchInsert(list);
    }

    public int deleteById(Integer id) {
        return taskListMapper.deleteById(id);
    }

    public int deleteByTaskId(Integer taskId) {
        return taskListMapper.deleteByTaskId(taskId);
    }

    public TaskList selectById(Integer id) {
        return taskListMapper.selectById(id);
    }

    public List<TaskListVO> getTaskListWithAssignStatus(Integer taskId, Integer parentId) {
        if (parentId == null) {
            //管理员或教师调用，返回所有清单，不包含是否已分配给当前家长的信息
            List<TaskList> list = taskListMapper.selectByTaskId(taskId);
            return list.stream().map(tl -> {
                TaskListVO vo = new TaskListVO();
                BeanUtils.copyProperties(tl, vo);
                vo.setSkillName(tl.getSkillName());   // 手动设置
                vo.setIsAssigned(null);
                return vo;
            }).collect(Collectors.toList());
        } else {
            //家长调用，返回清单并附带该家长是否已被分配
            List<TaskListVO> list = taskListMapper.selectByTaskIdWithParent(taskId, parentId);
            return list;
        }
    }
}