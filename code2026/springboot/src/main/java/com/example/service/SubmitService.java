package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.example.entity.Submit;
import com.example.entity.TaskAssign;
import com.example.entity.TaskList;
import com.example.mapper.SubmitMapper;
import com.example.mapper.TaskAssignMapper;
import com.example.mapper.TaskListMapper;
import com.example.mapper.TaskMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmitService {

    private static final Log log = LogFactory.get();

    @Resource
    private SubmitMapper submitMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper;
    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private TaskMapper taskMapper;

    // 新增
    public void add(Submit submit) {
        submit.setTime(DateUtil.now());
        submitMapper.insert(submit);
    }

    // 删除
    public void deleteById(Integer id) {
        submitMapper.deleteById(id);
    }

    @Transactional
    public void updateById(Submit submit) {
        log.info("更新提交记录, id={}, status={}", submit.getId(), submit.getStatus());

        // 修复：前端可能不传 taskAssignId，从数据库补全，确保后续清单状态更新逻辑能拿到
        if (submit.getTaskAssignId() == null) {
            Submit dbSubmit = submitMapper.selectById(submit.getId());
            if (dbSubmit != null) {
                submit.setTaskAssignId(dbSubmit.getTaskAssignId());
            }
        }

        submitMapper.updateById(submit);

        if ("已通过".equals(submit.getStatus())) {
            updateTaskListStatusIfAllCompleted(submit);
        }
    }

    private void updateTaskListStatusIfAllCompleted(Submit submit) {
        try {
            Integer taskAssignId = submit.getTaskAssignId();
            if (taskAssignId == null) return;
            TaskAssign taskAssign = taskAssignMapper.selectById(taskAssignId);
            if (taskAssign == null) return;

            Integer taskListId = taskAssign.getTaskListId();
            List<TaskAssign> assignList = taskAssignMapper.selectByTaskListId(taskListId);

            boolean allCompleted = true;
            for (TaskAssign assign : assignList) {
                Submit latestSubmit = getLatestSubmitByTaskAssignId(assign.getId());
                if (latestSubmit == null || !"已通过".equals(latestSubmit.getStatus())) {
                    allCompleted = false;
                    break;
                }
            }

            if (allCompleted) {
                TaskList taskList = taskListMapper.selectById(taskListId);
                if (taskList != null && !"完成".equals(taskList.getStatus())) {
                    taskList.setStatus("完成");
                    taskListMapper.updateById(taskList);
                    log.info("任务清单 {} 所有提交已通过, 自动标记为完成", taskListId);
                    updateTaskStatusIfAllListsCompleted(taskList.getTaskId());
                }
            }
        } catch (Exception e) {
            log.error("更新任务清单状态失败", e);
        }
    }


    /**
     * 如果任务的所有清单都完成，则更新任务状态为"已完成"
     */
    private void updateTaskStatusIfAllListsCompleted(Integer taskId) {
        try {
            List<TaskList> taskLists = taskListMapper.selectByTaskId(taskId);
            if (taskLists == null || taskLists.isEmpty()) return;

            boolean allCompleted = taskLists.stream().allMatch(tl -> "完成".equals(tl.getStatus()));

            if (allCompleted) {
                com.example.entity.Task task = taskMapper.selectById(taskId);
                if (task != null && !"已完成".equals(task.getStatus())) {
                    task.setStatus("已完成");
                    taskMapper.updateById(task);
                    log.info("任务 {} 所有清单已完成, 自动标记为已完成", taskId);
                }
            }
        } catch (Exception e) {
            log.error("自动更新任务状态失败, taskId={}", taskId, e);
        }
    }

    /**
     * 根据任务分配ID获取最新的提交记录
     */
    private Submit getLatestSubmitByTaskAssignId(Integer taskAssignId) {
        Submit search = new Submit();
        search.setTaskAssignId(taskAssignId);
        List<Submit> list = submitMapper.selectAll(search);
        if (list != null && !list.isEmpty()) {
            // 按时间倒序排序，取最新的
            list.sort((a, b) -> b.getTime().compareTo(a.getTime()));
            return list.get(0);
        }
        return null;
    }

    // 根据ID查询
    public Submit selectById(Integer id) {
        return submitMapper.selectById(id);
    }

    // 查询所有
    public List<Submit> selectAll(Submit submit) {
        return submitMapper.selectAll(submit);
    }

    // 分页查询
    public PageInfo<Submit> selectPage(Submit submit, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Submit> list = submitMapper.selectAll(submit);
        return PageInfo.of(list);
    }
}