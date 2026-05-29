package com.example.ai;

/**
 * AI 聊天请求 DTO
 */
public class AIChatRequest {
    private String question;      // 用户问题
    private Integer userId;       // 当前用户ID
    private String role;          // 当前用户角色：管理员/教师/家长
    private Integer teacherId;    // 教师ID（教师使用）
    private Integer committeeId;  // 家委ID（用于数据过滤）

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
    public Integer getCommitteeId() { return committeeId; }
    public void setCommitteeId(Integer committeeId) { this.committeeId = committeeId; }
}
