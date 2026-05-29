package com.example.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CancelApply {
    private Integer id;
    private Integer taskAssignId;
    private Integer parentId;
    private String reason;
    private String status;        // 待审核、已通过、已驳回
    private LocalDateTime applyTime;
    private String replyReason;

    // 关联字段（用于展示）
    private String taskName;       // 任务名称
    private String taskListContent; // 清单内容
    private String parentName;      // 家长姓名

    private Integer taskId;
    private Integer taskListId;

    private String skillName;      // 技能名称
    private BigDecimal workloadHours; // 工作量（注意类型与数据库一致，通常为 BigDecimal）
    private String taskImg;          // 任务图片

    private Integer submitId;        // 提交记录ID
    private String submitContent;    // 提交内容
    private String submitImages;     // 提交图片
    private String submitStatus;     // 提交状态（如需展示）

    public Integer getSubmitId() {
        return submitId;
    }

    public void setSubmitId(Integer submitId) {
        this.submitId = submitId;
    }

    public String getSubmitContent() {
        return submitContent;
    }

    public void setSubmitContent(String submitContent) {
        this.submitContent = submitContent;
    }

    public String getSubmitImages() {
        return submitImages;
    }

    public void setSubmitImages(String submitImages) {
        this.submitImages = submitImages;
    }

    public String getSubmitStatus() {
        return submitStatus;
    }

    public void setSubmitStatus(String submitStatus) {
        this.submitStatus = submitStatus;
    }

    public String getTaskImg() {
        return taskImg;
    }

    public void setTaskImg(String taskImg) {
        this.taskImg = taskImg;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public BigDecimal getWorkloadHours() {
        return workloadHours;
    }

    public void setWorkloadHours(BigDecimal workloadHours) {
        this.workloadHours = workloadHours;
    }

    // 生成对应的 getter 和 setter


    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public Integer getTaskListId() {
        return taskListId;
    }

    public void setTaskListId(Integer taskListId) {
        this.taskListId = taskListId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTaskAssignId() {
        return taskAssignId;
    }

    public void setTaskAssignId(Integer taskAssignId) {
        this.taskAssignId = taskAssignId;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public String getReplyReason() {
        return replyReason;
    }

    public void setReplyReason(String replyReason) {
        this.replyReason = replyReason;
    }

    public String getTaskListContent() {
        return taskListContent;
    }

    public void setTaskListContent(String taskListContent) {
        this.taskListContent = taskListContent;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }
}