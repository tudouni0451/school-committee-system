package com.example.vo;

import com.example.entity.TaskList;

public class TaskListVO extends TaskList {
    private Boolean isAssigned;
    private String skillName;   // 显式添加

    public Boolean getIsAssigned() {
        return isAssigned;
    }

    public void setIsAssigned(Boolean isAssigned) {
        this.isAssigned = isAssigned;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }
}