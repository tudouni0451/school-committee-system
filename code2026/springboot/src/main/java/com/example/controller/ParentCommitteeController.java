package com.example.controller;

import com.example.common.Result;
import com.example.entity.Parent;
import com.example.entity.ParentCommitteeApply;
import com.example.entity.Committee;
import com.example.service.ParentCommitteeApplyService;
import com.example.service.CommitteeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parent/committee/v2") //核心修改：添加/v2前缀，彻底避免所有路径冲突
public class ParentCommitteeController {

    @Resource
    private ParentCommitteeApplyService applyService;

    @Resource
    private CommitteeService committeeService;

    @Resource
    private HttpServletRequest request;

    /**
     * 获取当前登录家长信息（从Session中读取）
     * @return
     */
    private Parent getCurrentParent() {
        Parent parent = (Parent) request.getSession().getAttribute("user");
        if (parent == null) {
            throw new RuntimeException("家长未登录，请先登录");
        }
        return parent;
    }

    /**
     * 家长端：查询可申请的家委列表（当前班级的所有家委）
     */
    @GetMapping("/selectPage")
    public Result selectCommitteeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Parent parent = getCurrentParent();
        // 查询该家长所在班级的所有家委
        List<Committee> list = committeeService.selectListByClassroomId(parent.getClassroomId());
        // 封装分页对象（兼容前端分页逻辑）
        PageInfo<Committee> pageInfo = new PageInfo<>(list);
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        pageInfo.setTotal(list.size());
        return Result.success(pageInfo);
    }

    /**
     * 家长端：获取我的最新申请状态（解决myApplication接口）
     */
    @GetMapping("/myApplication")
    public Result getMyApplication() {
        Parent parent = getCurrentParent();
        ParentCommitteeApply apply = applyService.getCurrentApply(parent.getId());
        return Result.success(apply);
    }

    /**
     * 家长端：获取我的所有申请记录（核心修复：只返回当前家长的记录）
     */
    @GetMapping("/myRecords")
    public Result getMyRecords() {
        Parent parent = getCurrentParent();
        List<ParentCommitteeApply> records = applyService.getRecords(parent.getId());
        return Result.success(records);
    }

    /**
     * 家长端：申请加入家委
     */
    @PostMapping("/apply")
    public Result applyJoin(@RequestParam Integer committeeId) {
        Parent parent = getCurrentParent();
        Committee committee = committeeService.selectById(committeeId);
        if (committee == null) {
            return Result.error("家委不存在");
        }
        // 调用已有的申请逻辑（自动过滤parentId）
        applyService.apply(parent.getId(), committeeId, committee.getName());
        return Result.success("申请提交成功，等待审核");
    }

    /**
     * 家长端：申请退出家委
     */
    @PostMapping("/applyExit")
    public Result applyExit(@RequestParam Integer committeeId, @RequestParam String reason) {
        Parent parent = getCurrentParent();
        Committee committee = committeeService.selectById(committeeId);
        if (committee == null) {
            return Result.error("家委不存在");
        }
        applyService.applyExit(parent.getId(), committeeId, committee.getName(), reason);
        return Result.success("退出申请提交成功，等待审核");
    }

    /**
     * 家长端：根据ID查询家委详情（兼容原有myCommittee接口）
     */
    @GetMapping("/myCommittee")
    public Result getMyCommittee(@RequestParam Integer committeeId) {
        Committee committee = committeeService.selectById(committeeId);
        if (committee == null) {
            return Result.error("家委不存在");
        }
        return Result.success(committee);
    }
}