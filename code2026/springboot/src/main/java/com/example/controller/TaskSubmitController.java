package com.example.controller;

import com.example.common.Result;
import com.example.entity.TaskSubmit;
import com.example.service.TaskSubmitService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/taskSubmit")
public class TaskSubmitController {

    @Resource
    private TaskSubmitService taskSubmitService;


    /**
     * 新增
     * @param submit
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody TaskSubmit submit) {
        try {
            taskSubmitService.addSubmit(submit);
            return Result.success("提交成功");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    /**
     *
     * @param status
     * @param taskAssignId
     * @return
     */
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String status,
                       @RequestParam(required = false) Integer taskAssignId) {
        try {
            List<TaskSubmit> list;
            if (taskAssignId != null) {
                list = taskSubmitService.getByTaskAssignId(taskAssignId);
            } else {
                list = taskSubmitService.getByStatus(status);
            }
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     *
     * @param id
     * @param status
     * @param score
     * @param teacherComment
     * @return
     */
    @PostMapping("/review")
    public Result review(@RequestParam Integer id,
                         @RequestParam String status,
                         @RequestParam(required = false) Integer score,
                         @RequestParam(required = false) String teacherComment) {
        try {
            taskSubmitService.review(id, status, score, teacherComment);
            return Result.success("审核完成");
        } catch (Exception e) {
            return Result.error("审核失败：" + e.getMessage());
        }
    }

    /**
     * 根据任务分配ID查询提交记录
     */
    @GetMapping("/selectByTaskAssignId")
    public Result selectByTaskAssignId(@RequestParam Integer taskAssignId) {
        try {
            List<TaskSubmit> list = taskSubmitService.getByTaskAssignId(taskAssignId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}