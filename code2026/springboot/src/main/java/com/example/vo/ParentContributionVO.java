package com.example.vo;

public class ParentContributionVO {
    private Integer parentId;
    private String parentName;
    private Integer taskCount;          // 参与任务总数
    private Integer completedListCount;  // 完成清单数
    private Double totalWorkload;        // 总工作量（小时）
    private Double avgScore;              // 平均评分

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public Integer getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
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

    public Double getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(Double avgScore) {
        this.avgScore = avgScore;
    }
}