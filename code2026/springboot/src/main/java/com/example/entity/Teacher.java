package com.example.entity;

import java.util.List;

//教师实体类
public class Teacher extends Account{
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String avatar;
    private String role;
    private String phone;
    //账号状态（例如“正常”或“禁用”），在登录时后端会检查此字段
    private String status;
    //用于接收前端传来的班级 ID 列表（比如给教师分配多个班级时）
    private List<Integer> classroomIds;
    //用于返回班级的详细信息（前端展示时用），不与数据库字段直接映射，而是通过联表查询后组装
    private List<Classroom> classroomList;

    public List<Integer> getClassroomIds() {
        return classroomIds;
    }

    public void setClassroomIds(List<Integer> classroomIds) {
        this.classroomIds = classroomIds;
    }

    public List<Classroom> getClassroomList() {
        return classroomList;
    }

    public void setClassroomList(List<Classroom> classroomList) {
        this.classroomList = classroomList;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public String getAvatar() {

        return avatar;
    }

    public void setAvatar(String avatar) {

        this.avatar = avatar;
    }

    public Integer getId() {

        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {

        return username;
    }

    public void setUsername(String username) {

        this.username = username;
    }

    public String getPassword() {

        return password;
    }

    public void setPassword(String password) {

        this.password = password;
    }

    public String getName() {

        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public String getRole() {

        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {

        return phone;
    }

    public void setPhone(String phone) {

        this.phone = phone;
    }
}
