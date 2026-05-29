package com.example.service;

import com.example.entity.CancelApply;
import com.example.mapper.CancelApplyMapper;
import com.example.mapper.TaskAssignMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CancelApplyService {

    @Resource
    private CancelApplyMapper cancelApplyMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper; // 可能需要操作分配记录

    public List<CancelApply> getByTeacher(String parentName, String status) {
        // 需要修改 Mapper 方法，添加 status 条件
        return cancelApplyMapper.selectByTeacher(parentName, status);
    }

    // 删除申请记录
    public void deleteById(Integer id) {
        cancelApplyMapper.deleteById(id);
    }

    /**
     * 家长提交取消申请
     */
    public void addApply(CancelApply apply) {
        apply.setStatus("待审核");
        apply.setApplyTime(LocalDateTime.now());
        cancelApplyMapper.insert(apply);
    }

    /**
     * 家长查询自己的申请记录
     */
    public List<CancelApply> getByParentId(Integer parentId, String status) {
        return cancelApplyMapper.selectByParentId(parentId, status);
    }

    /**
     * 教师查询所有申请（可按状态过滤）
     */
    public List<CancelApply> getByStatus(String status) {
        return cancelApplyMapper.selectByStatus(status);
    }

    /**
     * 教师审核申请
     * @param id 申请ID
     * @param approve true=通过，false=驳回
     * @param replyReason 审核回复
     */
    @Transactional
    public void review(Integer id, boolean approve, String replyReason) {
        CancelApply apply = cancelApplyMapper.selectById(id);
        if (apply == null) {
            throw new RuntimeException("申请不存在");
        }
        apply.setStatus(approve ? "已通过" : "已驳回");
        apply.setReplyReason(replyReason);
        cancelApplyMapper.updateById(apply);

        // 审核通过时，删除对应的分配记录
        if (approve) {
            taskAssignMapper.deleteById(apply.getTaskAssignId());
        }
    }
}