package com.example.service;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.example.entity.Task;
import com.example.entity.TaskAssign;
import com.example.entity.TaskList;
import com.example.entity.TaskSubmit;
import com.example.mapper.TaskAssignMapper;
import com.example.mapper.TaskListMapper;
import com.example.mapper.TaskMapper;
import com.example.mapper.TaskSubmitMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskSubmitService {

    private static final Log log = LogFactory.get();

    @Resource
    private TaskAssignMapper taskAssignMapper;
    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private TaskSubmitMapper taskSubmitMapper;

    public void addSubmit(TaskSubmit submit) {
        submit.setStatus("待审批");
        submit.setSubmitTime(LocalDateTime.now());
        taskSubmitMapper.insert(submit);
    }

    public List<TaskSubmit> getByParentId(Integer parentId, String status) {
        return taskSubmitMapper.selectByParentId(parentId, status);
    }

    public List<TaskSubmit> getByTaskAssignId(Integer taskAssignId) {
        return taskSubmitMapper.selectByTaskAssignId(taskAssignId);
    }

    public List<TaskSubmit> getByStatus(String status) {
        return taskSubmitMapper.selectByStatus(status);
    }

    @Transactional
    public void review(Integer id, String status, Integer score, String teacherComment) {
        TaskSubmit submit = taskSubmitMapper.selectById(id);
        if (submit == null) throw new RuntimeException("提交记录不存在");
        submit.setStatus(status);
        submit.setScore(score);
        submit.setTeacherComment(teacherComment);
        submit.setReviewTime(LocalDateTime.now());
        taskSubmitMapper.updateById(submit);

        if ("已通过".equals(status)) {
            TaskAssign assign = taskAssignMapper.selectById(submit.getTaskAssignId());
            if (assign != null) {
                TaskList taskList = taskListMapper.selectById(assign.getTaskListId());
                if (taskList != null && !"完成".equals(taskList.getStatus())) {
                    taskList.setStatus("完成");
                    taskListMapper.updateById(taskList);
                    log.info("任务清单 {} 审核通过，自动标记为完成", taskList.getId());

                    // 检查该任务下所有清单是否都已完成
                    List<TaskList> allLists = taskListMapper.selectByTaskId(taskList.getTaskId());
                    boolean allCompleted = allLists.stream().allMatch(tl -> "完成".equals(tl.getStatus()));
                    if (allCompleted) {
                        Task task = taskMapper.selectById(taskList.getTaskId());
                        if (task != null && !"已完成".equals(task.getStatus())) {
                            task.setStatus("已完成");
                            taskMapper.updateById(task);
                            log.info("任务 {} 所有清单已完成，自动标记为已完成", task.getId());
                        }
                    }
                }
            }
        }
    }
}