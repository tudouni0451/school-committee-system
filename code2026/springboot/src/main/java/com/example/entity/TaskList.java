package com.example.entity;

import java.math.BigDecimal;

/**
 * 任务清单实体
 */
public class TaskList {
    private Integer id;          // 清单ID
    private Integer taskId;     // 关联任务ID
    private String content;     // 工作内容
    private Integer skillId;    // 技能标签ID
    private BigDecimal workloadHours; // 工作量（小时）
    private Skill skill;        // 用于前端展示的技能详情（非数据库字段）
    private String skillName;   // 新增：技能名称（匹配Mapper里的s.name as skillName）

    private String status; // 待完成 / 完成

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // 原有GETTER/SETTER保留，新增skillName的GET/SET
    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    // 原有GET/SET方法...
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSkillId() {
        return skillId;
    }

    public void setSkillId(Integer skillId) {
        this.skillId = skillId;
    }

    public BigDecimal getWorkloadHours() {
        return workloadHours;
    }

    public void setWorkloadHours(BigDecimal workloadHours) {
        this.workloadHours = workloadHours;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }
}