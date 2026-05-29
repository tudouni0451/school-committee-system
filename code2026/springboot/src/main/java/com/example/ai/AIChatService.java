package com.example.ai;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.example.entity.*;
import com.example.mapper.*;
import jakarta.annotation.Resource;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * RAG 智能助手核心服务
 *
 * 流程：分析问题 → 检索上下文数据 → 拼装 Prompt → 调用通义千问 → 返回
 *
 * 使用 OkHttp 直调 DashScope API，不依赖 Spring AI 框架，
 * 方便面试时解释 HTTP 请求细节。
 */
@Service
public class AIChatService {

    private static final Log log = LogFactory.get();

    @Value("${spring.ai.dashscope.api-key:your-api-key-here}")
    private String apiKey;

    @Value("${spring.ai.dashscope.chat.options.model:qwen-plus}")
    private String model;

    private static final String API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    @Resource
    private TaskMapper taskMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper;
    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private CommitteeMapper committeeMapper;
    @Resource
    private SubmitMapper submitMapper;

    /**
     * 系统提示词
     */
    private static final String SYSTEM_PROMPT = """
        你是「中小学家委会任务管理系统」的智能助手。你的职责是：
        1. 帮助家长了解自己的任务进度、待办事项
        2. 帮助教师了解班级任务完成情况、家长参与度
        3. 回答关于任务管理的常见问题

        回答要求：
        - 用简洁友好的中文回答
        - 如果有具体数据，用列表或表格清晰展示
        - 如果无法确定答案，诚实说明并建议联系班主任
        - 不要编造不存在的数据
        """;

    public String chat(AIChatRequest request) {
        String context = buildContext(request);

        String userPrompt = """
            以下是系统当前数据（仅用于回答参考，不要编造没有的数据）：
            %s

            用户问题：%s
            """.formatted(context, request.getQuestion());

        return callDashScope(SYSTEM_PROMPT, userPrompt);
    }

    /**
     * HTTP 调用通义千问 API（兼容 OpenAI 接口格式）
     */
    private String callDashScope(String systemPrompt, String userPrompt) {
        try {
            JSONObject body = new JSONObject();
            body.set("model", model);

            JSONArray messages = new JSONArray();
            JSONObject sysMsg = new JSONObject();
            sysMsg.set("role", "system");
            sysMsg.set("content", systemPrompt);
            messages.add(sysMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.set("role", "user");
            userMsg.set("content", userPrompt);
            messages.add(userMsg);

            body.set("messages", messages);
            body.set("temperature", 0.7);
            body.set("max_tokens", 1000);

            Request httpRequest = new Request.Builder()
                    .url(API_URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json")))
                    .build();

            try (Response response = client.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    log.error("AI API 返回错误: HTTP {} body={}", response.code(), errorBody);
                    return "AI 服务返回错误 (HTTP " + response.code()
                            + ")。请检查 API Key 是否正确配置。";
                }

                String respBody = response.body().string();
                JSONObject respJson = new JSONObject(respBody);

                // 解析 OpenAI 兼容格式：choices[0].message.content
                JSONArray choices = respJson.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject choice = choices.getJSONObject(0);
                    JSONObject message = choice.getJSONObject("message");
                    return message.getStr("content");
                }

                log.error("AI 返回格式异常: {}", respBody);
                return "AI 返回了无法解析的响应，请稍后重试。";
            }
        } catch (IOException e) {
            log.error("AI API 调用失败", e);
            return "AI 服务暂时不可用，请检查网络连接和 API Key 配置。\n错误：" + e.getMessage();
        }
    }

    /**
     * RAG 检索：根据用户角色和问题关键词，从 MySQL 查询上下文数据
     */
    private String buildContext(AIChatRequest request) {
        StringBuilder ctx = new StringBuilder();
        String role = request.getRole();
        String question = request.getQuestion() != null ? request.getQuestion() : "";

        if ("家长".equals(role) && request.getUserId() != null) {
            List<TaskAssign> assigns = taskAssignMapper.selectByParentId(request.getUserId());
            if (assigns != null && !assigns.isEmpty()) {
                ctx.append("【该家长的任务分配】\n");
                for (TaskAssign a : assigns) {
                    Submit search = new Submit();
                    search.setTaskAssignId(a.getId());
                    List<Submit> submits = submitMapper.selectAll(search);
                    String submitStatus = submits != null && !submits.isEmpty()
                            ? submits.get(0).getStatus() : "未提交";

                    ctx.append("- 任务清单ID:").append(a.getTaskListId())
                       .append(", 技能:").append(a.getSkillName())
                       .append(", 工作量:").append(a.getAssignedWorkload()).append("小时")
                       .append(", 提交状态:").append(submitStatus).append("\n");
                }
            } else {
                ctx.append("该家长暂无任务分配。\n");
            }

            Parent parent = parentMapper.selectById(request.getUserId());
            if (parent != null && parent.getCommitteeId() != null) {
                Committee c = committeeMapper.selectById(parent.getCommitteeId());
                ctx.append("所属家委:").append(c != null ? c.getName() : "未知").append("\n");
            }

        } else if ("教师".equals(role) && request.getTeacherId() != null) {
            ctx.append("【该教师管理的任务概况】\n");
            Task condition = new Task();
            condition.setCommitteeId(request.getCommitteeId());
            List<Task> tasks = taskMapper.selectAll(condition);
            if (tasks != null && !tasks.isEmpty()) {
                int completed = 0, ongoing = 0, pending = 0;
                for (Task t : tasks) {
                    String status = t.getStatus();
                    if ("已完成".equals(status)) completed++;
                    else if ("进行中".equals(status)) ongoing++;
                    else pending++;
                }
                ctx.append("总任务数:").append(tasks.size())
                   .append(", 已完成:").append(completed)
                   .append(", 进行中:").append(ongoing)
                   .append(", 未开始:").append(pending).append("\n");

                ctx.append("进行中任务:\n");
                for (Task t : tasks) {
                    if ("进行中".equals(t.getStatus())) {
                        List<TaskAssign> assigns = taskAssignMapper.selectByTaskId(t.getId());
                        int submitted = 0;
                        for (TaskAssign a : assigns) {
                            Submit s = new Submit();
                            s.setTaskAssignId(a.getId());
                            List<Submit> subs = submitMapper.selectAll(s);
                            if (subs != null && !subs.isEmpty() && "已通过".equals(subs.get(0).getStatus())) {
                                submitted++;
                            }
                        }
                        ctx.append("  - ").append(t.getName())
                           .append(" (分配").append(assigns.size()).append("人, 已通过").append(submitted).append("人, 截止")
                           .append(t.getDeadline()).append(")\n");
                    }
                }
            } else {
                ctx.append("暂无任务数据。\n");
            }

        } else if ("管理员".equals(role)) {
            ctx.append("【系统概况】\n");
            List<Task> allTasks = taskMapper.selectAll(new Task());
            if (allTasks != null) {
                long completed = allTasks.stream().filter(t -> "已完成".equals(t.getStatus())).count();
                long ongoing = allTasks.stream().filter(t -> "进行中".equals(t.getStatus())).count();
                ctx.append("任务总数:").append(allTasks.size())
                   .append(", 已完成:").append(completed)
                   .append(", 进行中:").append(ongoing).append("\n");
            }
            List<Committee> committees = committeeMapper.selectAll(null);
            if (committees != null) {
                ctx.append("家委总数:").append(committees.size()).append("\n");
            }
        }

        // 如果问题涉及待提交，补充详细状态
        if (question.contains("待提交") || question.contains("未提交")) {
            if ("家长".equals(role) && request.getUserId() != null) {
                ctx.append("\n【待提交清单】\n");
                List<TaskAssign> assigns = taskAssignMapper.selectByParentId(request.getUserId());
                if (assigns != null) {
                    for (TaskAssign a : assigns) {
                        Submit s = new Submit();
                        s.setTaskAssignId(a.getId());
                        List<Submit> subs = submitMapper.selectAll(s);
                        if (subs == null || subs.isEmpty()) {
                            TaskList tl = taskListMapper.selectById(a.getTaskListId());
                            ctx.append("- ").append(tl != null ? tl.getContent() : "任务清单" + a.getTaskListId()).append("\n");
                        }
                    }
                }
            }
        }

        return ctx.toString();
    }
}
