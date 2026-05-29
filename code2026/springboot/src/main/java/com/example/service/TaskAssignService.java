package com.example.service;

import com.example.entity.TaskAssign;
import com.example.mapper.TaskAssignMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskAssignService {

    @Resource
    private TaskAssignMapper taskAssignMapper;

    /**
     * 根据家长ID查询所有分配任务
     */
    public List<TaskAssign> getParentAssignments(Integer parentId) {
        return taskAssignMapper.selectByParentId(parentId);
    }

    // 如果需要分页，可以添加分页方法（使用 PageHelper）
    // public PageInfo<TaskAssign> getParentAssignmentsPage(Integer parentId, Integer pageNum, Integer pageSize) {
    //     PageHelper.startPage(pageNum, pageSize);
    //     List<TaskAssign> list = taskAssignMapper.selectByParentId(parentId);
    //     return PageInfo.of(list);
    // }
}