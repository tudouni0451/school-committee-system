package com.example.controller;

import com.example.common.Result;
import com.example.entity.TaskAssign;
import com.example.service.TaskAssignService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parent/task")
public class ParentTaskController {

    @Resource
    private TaskAssignService taskAssignService;

    /**
     * 家长查询自己的分配任务列表
     * 家长ID从登录信息中获取（这里假设前端传递 parentId 参数，实际可从 token 或 session 中获取）
     */
    @GetMapping("/assignList")
    public Result getAssignList(@RequestParam Integer parentId) {
        try {
            List<TaskAssign> list = taskAssignService.getParentAssignments(parentId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    // 如果后续需要分页，可以添加带分页参数的接口
}