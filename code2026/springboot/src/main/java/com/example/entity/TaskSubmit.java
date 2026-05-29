package com.example.entity;

import java.time.LocalDateTime;

public class TaskSubmit {
    private Integer id;
    private Integer taskAssignId;
    private Integer parentId;
    private String content;
    private String images;        // 多张图片用逗号分隔
    private String status;         // 待审批、已通过、已驳回
    private Integer score;         // 评分1-5
    private String teacherComment; // 教师评语
    private LocalDateTime submitTime;
    private LocalDateTime reviewTime;
    private String taskImg;

    public String getTaskImg() {
        return taskImg;
    }

    public void setTaskImg(String taskImg) {
        this.taskImg = taskImg;
    }

    // 关联字段（用于展示）
    private String taskName;
    private String taskListContent;
    private String parentName;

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(LocalDateTime submitTime) {
        this.submitTime = submitTime;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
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

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }
}