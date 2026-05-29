package com.example.controller;

import com.example.common.Result;
import com.example.entity.CancelApply;
import com.example.service.CancelApplyService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/cancelApply")
public class CancelApplyController {

    @Resource
    private CancelApplyService cancelApplyService;

    /**
     * 删除取消申请记录
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        try {
            cancelApplyService.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 家长提交取消申请
     * @param apply
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody CancelApply apply) {
        try {
            cancelApplyService.addApply(apply);
            return Result.success("申请提交成功");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 家长查询自己的申请记录
     * @param parentId 家长ID
     * @param status 状态（可选）
     */
    @GetMapping("/list")
    public Result list(@RequestParam Integer parentId,
                       @RequestParam(required = false) String status) {
        try {
            List<CancelApply> list = cancelApplyService.getByParentId(parentId, status);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 教师端分页查询取消申请（支持按家长姓名和状态过滤）
     */
    @GetMapping("/teacher/list")
    public Result teacherList(@RequestParam(required = false) String parentName,
                              @RequestParam(required = false) String status,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<CancelApply> list = cancelApplyService.getByTeacher(parentName, status);
            PageInfo<CancelApply> pageInfo = new PageInfo<>(list);
            return Result.success(pageInfo);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }


    /**
     * 教师审核申请
     */
    @PostMapping("/review")
    public Result review(@RequestParam Integer id,
                         @RequestParam Boolean approve,
                         @RequestParam String replyReason) {
        try {
            cancelApplyService.review(id, approve, replyReason);
            return Result.success("审核完成");
        } catch (Exception e) {
            return Result.error("审核失败：" + e.getMessage());
        }
    }
}