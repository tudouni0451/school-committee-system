package com.example.entity;

import java.math.BigDecimal;

public class OrderDetail {
    private Integer id;
    private Integer orderId;
    private Integer taskId;
    private Integer taskListId;      // 新增：关联的任务清单ID
    private String taskName;
    private String taskImg;
    private String taskListContent;   // 新增：清单内容
    private String submitStatus;      // 提交状态
    private String skillName;        // 技能名称
    private BigDecimal workloadHours; // 工作量
    private Integer taskAssignId;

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

    public Integer getTaskListId() {
        return taskListId;
    }

    public void setTaskListId(Integer taskListId) {
        this.taskListId = taskListId;
    }

    public String getTaskListContent() {
        return taskListContent;
    }

    public void setTaskListContent(String taskListContent) {
        this.taskListContent = taskListContent;
    }

    public String getSubmitStatus() {
        return submitStatus;
    }

    public void setSubmitStatus(String submitStatus) {
        this.submitStatus = submitStatus;
    }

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

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getTaskImg() {
        return taskImg;
    }

    public void setTaskImg(String taskImg) {
        this.taskImg = taskImg;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public Integer getTaskAssignId() {return taskAssignId;}

    public void setTaskAssignId(Integer taskAssignId) {this.taskAssignId = taskAssignId;}
}
