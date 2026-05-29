package com.example.controller;

import com.example.common.Result;
import com.example.entity.*;
import com.example.mapper.CommitteeMapper;
import com.example.mapper.ParentMapper;
import com.example.service.ParentService;
import com.example.service.TaskAllocationService;
import com.example.service.TaskService;
import com.example.service.ParentCommitteeApplyService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 任务操作接口
@RestController
@RequestMapping("/task")
public class TaskController {

    @Resource
    private TaskService taskService;
    @Resource
    private CommitteeMapper committeeMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private ParentCommitteeApplyService applyService;
    @Resource
    private TaskAllocationService taskAllocationService;  // 注入分配服务
    @Resource
    private ParentService parentService;

    /**
     * 管理员分页查询所有任务
     * @param task
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/admin/selectPage")
    //Spring MVC自动将请求参数（如name、committeeId等）绑定到Task对象的对应字段
    public Result adminSelectPage(Task task,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            //Result.success(PageInfo<Task>)，PageInfo包含list和total
            PageInfo<Task> page = taskService.selectPage(task, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 管理员新增任务
     * @param task
     * @return
     */
    @PostMapping("/admin/add")
    //接收前端提交的JSON，包含任务基本信息及taskList数组
    public Result adminAdd(@RequestBody Task task) {
        try {
            taskService.add(task);
            return Result.success("任务新增成功");
        } catch (Exception e) {
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    /**
     * 管理员编辑任务
     * @param task
     * @return
     */
    @PutMapping("/admin/update")
    public Result adminUpdate(@RequestBody Task task) {
        try {
            taskService.updateById(task);
            return Result.success("任务修改成功");
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 管理员删除任务
     * @param id
     * @return
     */
    //路径参数id对应任务主键
    @DeleteMapping("/admin/delete/{id}")
    public Result adminDelete(@PathVariable Integer id) {
        try {
            taskService.deleteById(id);
            return Result.success("任务删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 管理员获取所有家委列表（用于筛选）
     * @return
     */
    @GetMapping("/admin/committeeList")
    public Result adminCommitteeList() {
        try {
            List<Committee> list = committeeMapper.selectAll(null);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 任务归档
     * @param teacherId
     * @param name
     * @param status
     * @param committeeId
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/archive/teacher/list")
    public Result teacherArchive(@RequestParam Integer teacherId,
                                 @RequestParam(required = false) String name,
                                 @RequestParam(required = false) String status,
                                 @RequestParam(required = false) Integer committeeId,
                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageInfo<Task> page = taskService.getTeacherArchive(teacherId, name, status, committeeId, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 任务归档
     * @param parentId
     * @param name
     * @param status
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/archive/parent/list")
    public Result parentArchive(@RequestParam Integer parentId,
                                @RequestParam(required = false) String name,
                                @RequestParam(required = false) String status,
                                @RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageInfo<Task> page = taskService.getParentArchive(parentId, name, status, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 发布任务（自动分配家长）
     * @param taskId
     * @return
     */
    @PostMapping("/publish/{taskId}")
    public Result publish(@PathVariable Integer taskId) {
        try {
            taskAllocationService.publish(taskId);  // 改为调用分配服务的 publish
            return Result.success("任务发布成功，已自动分配家长");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询任务分配结果
     * @param taskId
     * @return
     */
    @GetMapping("/assign/{taskId}")
    public Result getAssign(@PathVariable Integer taskId) {
        try {
            List<TaskAssign> list = taskService.getTaskAssign(taskId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询分配结果失败：" + e.getMessage());
        }
    }

    /**
     * 手动调整分配结果
     * @param taskAssign
     * @return
     */
    @PutMapping("/assign/adjust")
    public Result adjustAssign(@RequestBody TaskAssign taskAssign) {
        try {
            taskService.adjustAssign(taskAssign);
            return Result.success("分配结果调整成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


    /**
     * 查询任务关联的家长列表（用于分配结果页）
     * @param taskId
     * @return
     */
    @GetMapping("/getParentList/{taskId}")
    public Result getParentList(@PathVariable Integer taskId) {
        try {
            //1.查询任务关联的家委
            Task task = taskService.selectById(taskId);
            if (task == null || task.getCommitteeId() == null) {
                return Result.error("任务未关联家委");
            }
            Integer committeeId = task.getCommitteeId();

            // 2. 直接按家委ID查询已通过的家委成员（不限制班级）
            List<Parent> parentList = parentMapper.selectByCommitteeId(committeeId, null);
            return Result.success(parentList);
        } catch (Exception e) {
            return Result.error("查询家长列表失败：" + e.getMessage());
        }
    }

    /**
     * 新增 - 状态由Service自动计算
     * @param task
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody Task task) {
        try {
            taskService.add(task);
            return Result.success("任务新增成功");
        } catch (Exception e) {
            return Result.error("任务新增失败：" + e.getMessage());
        }
    }

    /**
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        try {
            taskService.deleteById(id);
            return Result.success("任务删除成功");
        } catch (Exception e) {
            return Result.error("任务删除失败：" + e.getMessage());
        }
    }

    /**
     * 修改 - 状态由Service自动计算
     * @param task
     * @return
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Task task) {
        try {
            taskService.updateById(task);
            return Result.success("任务修改成功");
        } catch (Exception e) {
            return Result.error("任务修改失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询
     * @param id
     * @return
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        try {
            Task task = taskService.selectById(id);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error("查询任务失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询
     * @param task
     * @param pageNum
     * @param pageSize
     * @param committeeId
     * @return
     */
    @GetMapping("/selectPage")
    public Result selectPage(Task task,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) Integer committeeId) {
        try {
            // 如果committeeId为null，直接返回空结果
            if (committeeId == null) {
                PageInfo<Task> emptyPage = new PageInfo<>(new ArrayList<>());
                return Result.success(emptyPage);
            }
            task.setCommitteeId(committeeId);
            PageInfo<Task> page = taskService.selectPage(task, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询所有
     * @param task
     * @param committeeId
     * @param status
     * @param recommend
     * @return
     */
    @GetMapping("/selectAll")
    public Result selectAll(Task task,
                            @RequestParam(required = false) Integer committeeId,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String recommend) {
        try {
            // 如果没有传任何过滤条件，返回所有任务（用于下拉框）
            if (committeeId == null && status == null && recommend == null) {
                List<Task> list = taskService.selectAll(new Task()); // 无条件查询
                for (Task t : list) {
                    taskService.calculateStatus(t);
                }
                return Result.success(list);
            }
            // 否则按原逻辑：committeeId必须存在
            if (committeeId == null) {
                return Result.success(new ArrayList<>());
            }
            task.setCommitteeId(committeeId);
            if (status != null) {
                task.setStatus(status);
            }
            if (recommend != null) {
                task.setRecommend(recommend);
            }
            List<Task> list = taskService.selectAll(task);
            for (Task t : list) {
                taskService.calculateStatus(t);
            }
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询任务列表失败：" + e.getMessage());
        }
    }

    /**
     * 单独更新任务推荐状态（仅修改 recommend 字段）
     * @param task
     * @return
     */
    @PutMapping("/updateRecommend")
    public Result updateRecommend(@RequestBody Task task) {
        try {
            taskService.updateRecommend(task);
            return Result.success("推荐状态更新成功");
        } catch (Exception e) {
            return Result.error("推荐状态更新失败：" + e.getMessage());
        }
    }

    /**
     * 教师端 - 分页查询申请列表
     * @param pageNum
     * @param pageSize
     * @param teacherId
     * @param status
     * @param parentName
     * @return
     */
    @GetMapping("/committee/applyPage")
    public Result getApplyPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer teacherId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String parentName) {

        try {
            PageInfo<ParentCommitteeApply> page = applyService.selectByTeacherId(teacherId, status, parentName, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询申请列表失败：" + e.getMessage());
        }
    }

    /**
     * 通过申请
     * @param params
     * @return
     */
    @PostMapping("/committee/approve")
    public Result approveApply(@RequestBody Map<String, Object> params) {
        try {
            Integer applyId = (Integer) params.get("applyId");
            String replyReason = (String) params.get("replyReason");
            applyService.approve(applyId, replyReason);
            return Result.success("申请审批通过");
        } catch (Exception e) {
            return Result.error("审批失败：" + e.getMessage());
        }
    }


    /**
     * 拒绝申请
     * @param params
     * @return
     */
    @PostMapping("/committee/reject")
    public Result rejectApply(@RequestBody Map<String, Object> params) {
        try {
            Integer applyId = (Integer) params.get("applyId");
            String replyReason = (String) params.get("replyReason");
            applyService.reject(applyId, replyReason);
            return Result.success("申请已拒绝");
        } catch (Exception e) {
            return Result.error("拒绝申请失败：" + e.getMessage());
        }
    }

}