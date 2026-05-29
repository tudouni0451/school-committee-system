package com.example.entity;

import java.math.BigDecimal;

public class TaskAssign {
    private Integer id;          // 主键ID
    private Integer taskId;     // 关联任务ID
    private Integer taskListId; // 关联任务清单ID
    private Integer parentId;   // 分配的家长ID
    private String parentName;  // 家长姓名（冗余，方便展示）
    private BigDecimal assignedWorkload; // 分配的工作量（小时）
    private String createTime;  // 创建时间
    private String skillName;   // 匹配的技能名称
    private String taskName;          // 任务名称
    private String taskListContent;    // 清单工作内容
    // TaskAssign.java
    private String cancelApplyStatus; // 待审核 或 null
    private String submitStatus; // 待审批、已通过、已驳回、null表示未提交

    public String getSubmitStatus() {
        return submitStatus;
    }

    public void setSubmitStatus(String submitStatus) {
        this.submitStatus = submitStatus;
    }

    public String getCancelApplyStatus() {
        return cancelApplyStatus;
    }

    public void setCancelApplyStatus(String cancelApplyStatus) {
        this.cancelApplyStatus = cancelApplyStatus;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskListContent() {
        return taskListContent;
    }

    public void setTaskListContent(String taskListContent) {
        this.taskListContent = taskListContent;
    }

    // 无参构造
    public TaskAssign() {}

    // 全参构造
    public TaskAssign(Integer id, Integer taskId, Integer taskListId, Integer parentId,
                      String parentName, BigDecimal assignedWorkload, String createTime, String skillName) {
        this.id = id;
        this.taskId = taskId;
        this.taskListId = taskListId;
        this.parentId = parentId;
        this.parentName = parentName;
        this.assignedWorkload = assignedWorkload;
        this.createTime = createTime;
        this.skillName = skillName;
    }

    // Getter & Setter 方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    // 关键：补充setParentName
    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public BigDecimal getAssignedWorkload() {
        return assignedWorkload;
    }

    public void setAssignedWorkload(BigDecimal assignedWorkload) {
        this.assignedWorkload = assignedWorkload;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getSkillName() {
        return skillName;
    }

    // 关键：补充setSkillName
    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }
}