package com.example.vo;

public class CommitteeActivityVO {
    private Integer committeeId;
    private String committeeName;
    private Integer taskCount;           // 任务发布数
    private Integer parentCount;          // 参与家长人数
    private Integer completedListCount;   // 完成清单总数
    private Double totalWorkload;         // 总工作量（小时）

    public Integer getCommitteeId() {
        return committeeId;
    }

    public void setCommitteeId(Integer committeeId) {
        this.committeeId = committeeId;
    }

    public String getCommitteeName() {
        return committeeName;
    }

    public void setCommitteeName(String committeeName) {
        this.committeeName = committeeName;
    }

    public Integer getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
    }

    public Integer getParentCount() {
        return parentCount;
    }

    public void setParentCount(Integer parentCount) {
        this.parentCount = parentCount;
    }

    public Integer getCompletedListCount() {
        return completedListCount;
    }

    public void setCompletedListCount(Integer completedListCount) {
        this.completedListCount = completedListCount;
    }

    public Double getTotalWorkload() {
        return totalWorkload;
    }

    public void setTotalWorkload(Double totalWorkload) {
        this.totalWorkload = totalWorkload;
    }
}