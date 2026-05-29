package com.example.entity;

public class Classroom {
    private Integer id; // 主键ID（班级的唯一标识，比如1、2、3）
    private String grade; // 年级（汉字：一、二...六）
    private String room; // 班级（数字字符串：1、2...10）
    private String teacherName; // 管理者姓名（比如“张老师”）

    // 新增字段
    private String displayName;      // 展示名，如"三（3）班"
    private String graduateYear;     // 毕业年份，如"2025届"
    private Integer isGraduated;     // 是否毕业班 0-否 1-是
    private String gradeLevel;       // 年级数字（用于自动升级），如 1-6
    private String remark;           // 班级备注信息
    private String inviteCode;       // 班级邀请码（家长注册时使用）

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    // 备注的getter：获取remark字段值（MyBatis/前端需要读这个值时调用）
    public String getRemark() {
        return remark;
    }

    // 备注的setter：设置remark字段值（保存/修改时给这个字段赋值）
    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getGrade() {
        return grade;
    }

    // 年级的setter：特殊逻辑——设置grade时自动给gradeLevel赋值
    public void setGrade(String grade) {
        this.grade = grade;
        // 根据年级汉字设置年级数字（比如设grade为“一”，gradeLevel自动设为“1”）
        if ("一".equals(grade)) this.gradeLevel = "1";
        else if ("二".equals(grade)) this.gradeLevel = "2";
        else if ("三".equals(grade)) this.gradeLevel = "3";
        else if ("四".equals(grade)) this.gradeLevel = "4";
        else if ("五".equals(grade)) this.gradeLevel = "5";
        else if ("六".equals(grade)) this.gradeLevel = "6";
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getGraduateYear() {
        return graduateYear;
    }

    public void setGraduateYear(String graduateYear) {
        this.graduateYear = graduateYear;
    }

    public Integer getIsGraduated() {
        return isGraduated;
    }

    public void setIsGraduated(Integer isGraduated) {
        this.isGraduated = isGraduated;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
}