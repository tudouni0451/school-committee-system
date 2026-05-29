package com.example.entity;

public class Carousel {

    private Integer id; // 轮播图ID（自增）
    private Integer taskId; // 关联任务ID（存到数据库）
    private String taskName; // 任务名称（查询时关联出来，不存库）
    private String img; // 轮播图片路径（存到数据库）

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

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }
}
