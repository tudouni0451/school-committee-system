package com.example.controller;

import com.example.common.Result;
import com.example.entity.Parent;
import com.example.entity.TaskAssign;
import com.example.entity.TaskList;
import com.example.mapper.ParentMapper;
import com.example.mapper.TaskAssignMapper;
import com.example.mapper.TaskListMapper;
import com.example.service.TaskListService;
import com.example.vo.TaskListVO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/taskList")
public class TaskListController {

    @Resource
    private TaskListService taskListService;

    @Resource
    private TaskAssignMapper taskAssignMapper;

    @Resource
    private TaskListMapper taskListMapper;

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private HttpServletRequest request;   // 添加这一行

    @PostMapping("/assign/save")
    @Transactional
    public Result saveAssign(@RequestBody Map<String, Object> params) {
        try {
            Integer taskListId = (Integer) params.get("taskListId");
            List<Map<String, Object>> assignList = (List<Map<String, Object>>) params.get("assignList");

            //1.查询任务清单的原始工作量
            TaskList taskList = taskListMapper.selectById(taskListId);
            if (taskList == null) {
                return Result.error("任务清单不存在");
            }
            BigDecimal listWorkload = taskList.getWorkloadHours(); // 清单总工作量
            if (listWorkload == null) {
                listWorkload = BigDecimal.ZERO;
            }

            //2.计算新分配的总工作量
            BigDecimal totalAssigned = BigDecimal.ZERO;
            for (Map<String, Object> item : assignList) {
                Object workloadObj = item.get("assignedWorkload");
                BigDecimal workload = workloadObj instanceof Number
                        ? BigDecimal.valueOf(((Number) workloadObj).doubleValue())
                        : new BigDecimal(workloadObj.toString());
                totalAssigned = totalAssigned.add(workload);
            }

            //3.校验总工作量不能超过清单工作量
            if (totalAssigned.compareTo(listWorkload) > 0) {
                return Result.error("分配总工作量不能超过清单工作量 " + listWorkload + " 小时");
            }

            // 4. 删除原分配
            taskAssignMapper.deleteByTaskListId(taskListId);

            // 5. 插入新分配
            for (Map<String, Object> item : assignList) {
                TaskAssign assign = new TaskAssign();
                assign.setTaskListId(taskListId);
                assign.setParentId((Integer) item.get("parentId"));
                assign.setTaskId(taskList.getTaskId());

                BigDecimal workload = new BigDecimal(item.get("assignedWorkload").toString());
                assign.setAssignedWorkload(workload);

                Parent parent = parentMapper.selectById(assign.getParentId());
                if (parent == null) {
                    throw new RuntimeException("家长不存在");
                }
                assign.setParentName(parent.getName());
                assign.setSkillName(taskList.getSkillName());

                taskAssignMapper.insert(assign);
            }
            return Result.success("分配保存成功");
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }

    @GetMapping("/selectByTaskIdAndParent/{taskId}")
    public Result selectByTaskIdAndParent(@PathVariable Integer taskId,
                                          @RequestParam Integer parentId) {
        try {
            List<TaskList> list = taskListService.selectByTaskIdAndParent(taskId, parentId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据任务清单ID查询分配记录
     */
    @GetMapping("/assign/{taskListId}")
    public Result getAssignByTaskList(@PathVariable Integer taskListId) {
        try {
            List<TaskAssign> list = taskAssignMapper.selectByTaskListId(taskListId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据任务ID查询清单
     * @param taskId
     * @return
     */
    @GetMapping("/selectByTaskId/{taskId}")
    public Result selectByTaskId(@PathVariable Integer taskId) {
        try {
            //从session获取当前登录用户，判断是否为 Parent，若是则获取其parentId
            Object currentUser = request.getSession().getAttribute("user");
            Integer parentId = null;
            if (currentUser instanceof Parent) {
                parentId = ((Parent) currentUser).getId();
            }
            // 调用 Service 的方法
            List<TaskListVO> list = taskListService.getTaskListWithAssignStatus(taskId, parentId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        try {
            TaskList taskList = taskListService.selectById(id);
            return Result.success(taskList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}