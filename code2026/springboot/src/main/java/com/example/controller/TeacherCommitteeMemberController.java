package com.example.controller;

import com.example.common.Result;
import com.example.entity.Committee;
import com.example.entity.Parent;
import com.example.entity.ParentCommitteeApply;
import com.example.service.ParentCommitteeApplyService;
import com.example.service.ParentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teacher/committee")
public class TeacherCommitteeMemberController {

    @Resource
    private ParentCommitteeApplyService applyService;

    @Resource
    private ParentService parentService;

    /**
     * 获取教师负责的所有家委列表
     */
    @GetMapping("/list")
    public Result getCommitteeList(@RequestParam Integer teacherId) {
        // 现在 getCommitteeListByTeacherId 返回 List<Committee>
        List<Committee> list = applyService.getCommitteeListByTeacherId(teacherId);
        return Result.success(list);
    }

    /**
     * 获取家委成员列表（分页）
     */
    @GetMapping("/members")
    public Result getMembers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer committeeId,
            @RequestParam(required = false) String parentName) {

        PageInfo<Parent> page = parentService.selectByCommitteeId(committeeId, parentName, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取待审核的退出申请
     */
    @GetMapping("/exitApplys")
    public Result getExitApplys(
            @RequestParam Integer committeeId,
            @RequestParam(required = false) String status) {

        List<ParentCommitteeApply> list = applyService.selectExitApplys(committeeId, status);
        return Result.success(list);
    }

    /**
     * 移出成员（教师手动移出）
     */
    @PostMapping("/removeMember")
    public Result removeMember(@RequestBody Map<String, Object> params) {
        Integer parentId = (Integer) params.get("parentId");
        Integer committeeId = (Integer) params.get("committeeId");
        String reason = (String) params.get("reason");

        applyService.removeMember(parentId, committeeId, reason);
        return Result.success();
    }

    /**
     * 同意退出申请
     */
    @PostMapping("/approveExit")
    public Result approveExit(@RequestBody Map<String, Object> params) {
        Integer applyId = (Integer) params.get("applyId");
        String replyReason = (String) params.get("replyReason");

        applyService.approveExit(applyId, replyReason);
        return Result.success();
    }

    /**
     * 拒绝退出申请
     */
    @PostMapping("/rejectExit")
    public Result rejectExit(@RequestBody Map<String, Object> params) {
        Integer applyId = (Integer) params.get("applyId");
        String replyReason = (String) params.get("replyReason");

        applyService.rejectExit(applyId, replyReason);
        return Result.success();
    }
}