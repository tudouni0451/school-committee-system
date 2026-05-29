package com.example.service;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class TaskService {

    private static final Log log = LogFactory.get();

    @Resource
    private TaskMapper taskMapper;
    @Resource
    private CartMapper cartMapper;
    @Resource
    private TaskSkillMapper taskSkillMapper;
    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private CommitteeMapper committeeMapper;
    @Resource
    private ParentSkillMapper parentSkillMapper;

    private final TaskAllocationService taskAllocationService;

    public PageInfo<Task> getTeacherArchive(Integer teacherId, String name, String status, Integer committeeId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Task> list = taskMapper.selectTeacherArchive(teacherId, name, status, committeeId);
        return PageInfo.of(list);
    }

    public PageInfo<Task> getParentArchive(Integer parentId, String name, String status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Task> list = taskMapper.selectParentArchive(parentId, name, status);
        return PageInfo.of(list);
    }

    public TaskService(TaskAllocationService taskAllocationService) {
        this.taskAllocationService = taskAllocationService;
    }

    /**
     * 更新推荐状态
     * @param task
     */
    @CacheEvict(value = "taskList", allEntries = true)
    @Transactional
    public void updateRecommend(Task task) {
        taskMapper.updateRecommend(task);
    }

    public List<Task> findUnstartedAndStartTimeBeforeNow() {
        List<Task> tasks = taskMapper.selectByStatus("未开始");
        List<Task> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Task task : tasks) {
            String startStr = task.getStart();
            if (startStr == null || startStr.trim().isEmpty()) continue;
            startStr = startStr.replace(".", "-");
            try {
                LocalDate startDate = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                if (!startDate.isAfter(today)) {
                    result.add(task);
                }
            } catch (DateTimeParseException e) {
                log.warn("任务 {} 开始日期格式错误: {}", task.getId(), startStr);
            }
        }
        return result;
    }

    /**
     * 定时发布任务每分钟执行一次
     * 查询状态为“未开始”但开始时间已过当前时间的任务
     */
    @Scheduled(fixedDelay = 60000)
    public void autoStartTasks() {
        List<Task> tasks = findUnstartedAndStartTimeBeforeNow();
        for (Task task : tasks) {
            try {
                taskAllocationService.publish(task.getId());
            } catch (Exception e) {
                log.error("任务 {} 自动分配失败", task.getId(), e);
            }
        }
    }

    public List<TaskAssign> getTaskAssign(Integer taskId) {
        return taskAssignMapper.selectByTaskId(taskId);
    }

    @Transactional
    public void adjustAssign(TaskAssign taskAssign) {
        if (taskAssign.getId() == null) {
            throw new CustomException("分配记录ID不能为空");
        }
        taskAssignMapper.updateById(taskAssign);
    }

    // 核心：根据开始/截止时间计算任务状态，但若任务已是“已完成”，则保持不变
    public void calculateStatus(Task task) {
        // 如果任务已经是“已完成” 不再重新计算
        if ("已完成".equals(task.getStatus())) {
            return;
        }

        String startStr = task.getStart();
        String deadlineStr = task.getDeadline();
        if (startStr == null || deadlineStr == null
                || startStr.trim().length() < 8 // 过滤长度不足的无效值（比如"1"）
                || deadlineStr.trim().length() < 8) {
            return; // 无效数据直接跳过，不修改状态
        }
        //字符串替换 兼容旧格式：把"2026.2.26"转换成"2026-02-26"
        startStr = startStr.replace(".", "-");
        deadlineStr = deadlineStr.replace(".", "-");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate start = LocalDate.parse(startStr, formatter);
            LocalDate deadline = LocalDate.parse(deadlineStr, formatter);
            LocalDate now = LocalDate.now();

            if (now.isBefore(start)) {
                task.setStatus("未开始");
            } else if (now.isAfter(deadline)) {
                task.setStatus("已结束");
            } else {
                task.setStatus("进行中");
            }
        } catch (DateTimeParseException e) {
            log.warn("任务 {} 日期格式错误, start={}, deadline={}", task.getId(), startStr, deadlineStr);
        }
    }

    /**
     * 新增任务
     * @param task
     */
    @CacheEvict(value = "taskList", allEntries = true)
    @Transactional
    public void add(Task task) {
        calculateStatus(task);
        if (task.getDescription() != null) {
            task.setDescription(task.getDescription().replaceAll("<[^>]*>", ""));
        }
        task.setViews(0);
        taskMapper.insert(task);

        //处理技能关联（去重后插入task_skill）
        if (task.getTaskList() != null && !task.getTaskList().isEmpty()) {
            Set<Integer> skillIdSet = new HashSet<>();
            for (TaskList list : task.getTaskList()) {
                if (list.getSkillId() != null) {
                    skillIdSet.add(list.getSkillId());
                }
            }
            for (Integer skillId : skillIdSet) {
                TaskSkill ts = new TaskSkill();
                ts.setTaskId(task.getId());
                ts.setSkillId(skillId);
                taskSkillMapper.insert(ts);
            }
            //插入任务清单
            for (TaskList list : task.getTaskList()) {
                list.setTaskId(task.getId());
                taskListMapper.insert(list);
            }
        }
        taskAllocationService.publish(task.getId());  // 新增：创建后立即分配
    }

    /**
     * 删除任务
     * @param id
     */
    @CacheEvict(value = "taskList", allEntries = true)
    @Transactional
    //事务注解 删除任务时 也要清理掉购物车的任务
    public void deleteById(Integer id) {
        //删除任务
        taskMapper.deleteById(id);
        //删除任务单对应的任务
        cartMapper.deleteByTaskId(id);
        //删除技能标签关联
        taskSkillMapper.deleteByTaskId(id);
        //删除任务清单关联
        taskListMapper.deleteByTaskId(id);
        //删除分配记录
        taskAssignMapper.deleteByTaskId(id);
    }

    /**
     * 更新任务
     * @param task
     */
    @CacheEvict(value = "taskList", allEntries = true)
    @Transactional
    public void updateById(Task task) {
        calculateStatus(task);
        taskMapper.updateById(task);
        if (Objects.equals(task.getStatus(), "已结束")) {
            //任务结束后清除任务单
            cartMapper.deleteByTaskId(task.getId());
        }
        //删除旧技能关联和重新插入
        taskSkillMapper.deleteByTaskId(task.getId());
        //重新从任务清单中提取技能ID
        //更新任务清单（先删后加）
        if (task.getTaskList() != null && !task.getTaskList().isEmpty()) {
            Set<Integer> skillIdSet = new HashSet<>();
            for (TaskList list : task.getTaskList()) {
                if (list.getSkillId() != null) {
                    skillIdSet.add(list.getSkillId());
                }
            }
            for (Integer skillId : skillIdSet) {
                TaskSkill ts = new TaskSkill();
                ts.setTaskId(task.getId());
                ts.setSkillId(skillId);
                taskSkillMapper.insert(ts);
            }
        }

        // 更新任务清单（先删后加）
        taskListMapper.deleteByTaskId(task.getId());
        if (task.getTaskList() != null && !task.getTaskList().isEmpty()) {
            for (TaskList list : task.getTaskList()) {
                list.setTaskId(task.getId());
                taskListMapper.insert(list);
            }
        }
    }

    /**
     * 根据ID查询（包含清单数据）
     * @param id
     * @return
     */
    public Task selectById(Integer id) {
        Task task = taskMapper.selectById(id);
        if (task != null) {
            // 查询这个任务需要的技能
            List<Skill> skillList = taskSkillMapper.selectSkillsByTaskId(id);
            task.setSkillList(skillList);
            // 查询任务清单
            List<TaskList> taskList = taskListMapper.selectByTaskId(id);
            // 为清单补充技能详情
            for (TaskList list : taskList) {
                for (Skill skill : skillList) {
                    if (skill.getId().equals(list.getSkillId())) {
                        list.setSkill(skill);
                        break;
                    }
                }
            }
            task.setTaskList(taskList);
        }
        return task;
    }

    public List<Task> selectAll(Task task) {
        return taskMapper.selectAll(task);
    }

    /**
     *管理员分页查询任务
     * @param task
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageInfo<Task> selectPage(Task task, Integer pageNum, Integer pageSize) {
        //使用PageHelper插件，自动生成分页 SQL
        PageHelper.startPage(pageNum, pageSize);
        List<Task> list = taskMapper.selectAll(task);
        //遍历每个任务，调用calculateStatus(t)

        for (Task t : list) {
            //根据当前时间与起止时间动态设置t.status属性。
            //前端展示计算后的状态
            calculateStatus(t);
            //额外查询每个任务关联的技能列表
            List<Skill> skillList = taskSkillMapper.selectSkillsByTaskId(t.getId());
            t.setSkillList(skillList);
        }

        return PageInfo.of(list);
    }
}