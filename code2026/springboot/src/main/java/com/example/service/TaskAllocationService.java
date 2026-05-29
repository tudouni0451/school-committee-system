package com.example.service;

import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class TaskAllocationService {

    private final TaskMapper taskMapper;
    private final TaskListMapper taskListMapper;
    private final TaskAssignMapper taskAssignMapper;
    private final ParentMapper parentMapper;

    public TaskAllocationService(TaskMapper taskMapper,
                                 TaskListMapper taskListMapper,
                                 TaskAssignMapper taskAssignMapper,
                                 ParentMapper parentMapper) {
        this.taskMapper = taskMapper;
        this.taskListMapper = taskListMapper;
        this.taskAssignMapper = taskAssignMapper;
        this.parentMapper = parentMapper;
    }

    @Transactional
    public void publish(Integer taskId) {
        //1.查询任务详情
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new CustomException("任务不存在");
        }
        if ("已结束".equals(task.getStatus())) {
            throw new CustomException("任务已结束，无法发布");
        }
        if ("进行中".equals(task.getStatus())) {
            List<TaskAssign> existing = taskAssignMapper.selectByTaskId(taskId);
            if (!existing.isEmpty()) {
                System.out.println("任务 " + taskId + " 已分配过，跳过");
                return;
            }
        }
        if (task.getCommitteeId() == null) {
            throw new CustomException("任务未关联家委，无法发布");
        }
        Integer committeeId = task.getCommitteeId();
        //2.查询该家委下所有已通过且账号启用的家长
        List<Parent> allParents = parentMapper.selectByCommitteeIdOnly(committeeId);
        if (allParents.isEmpty()) {
            throw new CustomException("该家委下没有可用的家长成员");
        }
        //3.查询任务的所有清单
        List<TaskList> taskLists = taskListMapper.selectByTaskId(taskId);
        if (taskLists.isEmpty()) {
            throw new CustomException("任务暂无清单，无法分配");
        }
        //4.初始化家长累计工作量
        Map<Integer, BigDecimal> parentTotalWorkload = new HashMap<>();
        for (Parent p : allParents) {
            parentTotalWorkload.put(p.getId(), BigDecimal.ZERO);
        }
        //5.准备分配结果列表
        List<TaskAssign> assignList = new ArrayList<>();
        //6.遍历每个清单，为每个清单分配一个家长（按技能匹配 + 工作量均衡）
        for (TaskList tl : taskLists) {
            Integer skillId = tl.getSkillId();
            BigDecimal needWorkload = tl.getWorkloadHours() == null ? BigDecimal.ZERO : tl.getWorkloadHours();
            //确定候选家长列表
            List<Parent> candidates;
            if (skillId != null) {
                candidates = parentMapper.selectByCommitteeIdAndSkill(committeeId, skillId);
                if (candidates.isEmpty()) {
                    throw new CustomException("清单【" + tl.getContent() + "】要求的技能（ID:" + skillId + "）没有家长拥有，无法自动分配。请手动分配或修改任务清单。");
                }
            } else {
                //如果没有技能要求，则所有家长均可
                candidates = new ArrayList<>(allParents);
            }
            if (candidates.isEmpty()) {
                throw new CustomException("清单【" + tl.getContent() + "】无可用家长");
            }
            //从候选家长中选取当前累计工作量最小的家长
            Parent selected = null;
            BigDecimal minWorkload = null;
            for (Parent p : candidates) {
                BigDecimal cur = parentTotalWorkload.get(p.getId());
                if (minWorkload == null || cur.compareTo(minWorkload) < 0) {
                    minWorkload = cur;
                    selected = p;
                }
            }
            //更新累计工作量
            parentTotalWorkload.merge(selected.getId(), needWorkload, BigDecimal::add);
            //创建分配记录
            TaskAssign assign = new TaskAssign();
            assign.setTaskId(taskId);
            assign.setTaskListId(tl.getId());
            assign.setParentId(selected.getId());
            assign.setParentName(selected.getName() == null ? "" : selected.getName());
            assign.setAssignedWorkload(needWorkload);
            assign.setSkillName(tl.getSkillName() == null ? "" : tl.getSkillName());
            assignList.add(assign);
        }
        //7.删除原有分配记录
        taskAssignMapper.deleteByTaskId(taskId);
        //8.批量插入新分配记录
        if (!assignList.isEmpty()) {
            taskAssignMapper.batchInsert(assignList);
        }
        //9.更新任务状态为“进行中”（如果当前是“未开始”）
        if ("未开始".equals(task.getStatus())) {
            Task updateTask = new Task();
            updateTask.setId(taskId);
            updateTask.setStatus("进行中");
            taskMapper.updateById(updateTask);
        }
    }
}