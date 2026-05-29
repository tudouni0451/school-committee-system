package com.example.entity;

import java.math.BigDecimal;

public class Cart {
    private Integer id;
    private Integer taskId;        // 保留，用于显示任务名称
    private Integer taskListId;    // 新增：关联的任务清单ID
    private String taskName;
    private String taskImg;
    private Integer parentId;

    private String taskListContent;
    private BigDecimal workloadHours;
    private String skillName;

    public String getTaskListContent() {
        return taskListContent;
    }

    public void setTaskListContent(String taskListContent) {
        this.taskListContent = taskListContent;
    }

    public BigDecimal getWorkloadHours() {
        return workloadHours;
    }

    public void setWorkloadHours(BigDecimal workloadHours) {
        this.workloadHours = workloadHours;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public Integer getTaskListId() {
        return taskListId;
    }

    public void setTaskListId(Integer taskListId) {
        this.taskListId = taskListId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskImg() {
        return taskImg;
    }

    public void setTaskImg(String taskImg) {
        this.taskImg = taskImg;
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

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }
}
