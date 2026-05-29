package com.example.controller;

import com.example.entity.Teacher;
import com.example.entity.Parent;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.service.AdminService;
import com.example.service.ParentService;
import com.example.service.TeacherService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;  // 导入
import org.springframework.web.bind.annotation.*;

@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private TeacherService teacherService;
    @Resource
    private ParentService parentService;

    //默认请求接口
    @GetMapping("/")
    public Result hello() {
        return Result.success();
    }

    //登录
    //映射路径 /login，接收 POST 请求。请求体 JSON 自动映射到 Account 对象（包含 username、password、role 等字段）
    @PostMapping("/login")
    public Result login(@RequestBody Account account, HttpServletRequest request) {
        Account ac = null;

        //判断前端传来的role是否为“管理员”
        //调用adminService.login(account)，传入用户名、密码
        //如果返回非空（登录成功），将用户对象存入 Session，key 为 "user"，同时单独存储 adminId
        if ("管理员".equals(account.getRole())) {
            ac = adminService.login(account);
            if (ac != null) {
                request.getSession().setAttribute("user", ac);
                request.getSession().setAttribute("adminId", ac.getId());
            }
        }

        if ("教师".equals(account.getRole())) {
            ac = teacherService.login(account);
            if (ac != null) {
                request.getSession().setAttribute("user", ac);
                request.getSession().setAttribute("teacherId", ac.getId());

                if ("禁用".equals(((Teacher)ac).getStatus())) {
                    return Result.error("账号已被禁用，请联系管理员");
                }
            }
        }

        //与教师类似，同样是先存Session再检查状态
        if ("家长".equals(account.getRole())) {
            ac = parentService.login(account);
            if (ac != null) {
                request.getSession().setAttribute("user", ac);
                request.getSession().setAttribute("parentId", ac.getId());

                if ("禁用".equals(((Parent)ac).getStatus())) {
                    return Result.error("账号已被禁用，请联系管理员");
                }
            }
        }

        //如果三个角色分支都未成功赋值ac（即adminService.login 等返回 null），则返回错误“登陆失败,用户不存在”
        if (ac == null) {
            return Result.error("登陆失败,用户不存在");
        }

        return Result.success(ac);
    }

    //注册
    //只允许注册家长角色
    @PostMapping("/register")
    public Result register(@RequestBody Parent parent) {
        //校验前端传来的 password 和 newPassword 是否一致
        if (!parent.getPassword().equals(parent.getNewPassword())) {
            return Result.error("两次输入的密码不一致");
        }
        //调用 parentService.add(parent) 保存家长信息
        parentService.add(parent);
        return Result.success();
    }

    //修改密码
    //根据角色调用不同Service的updatePassword方法
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if ("管理员".equals(account.getRole())) {
            adminService.updatePassword(account);
        }
        if ("教师".equals(account.getRole())) {
            teacherService.updatePassword(account);
        }
        if ("家长".equals(account.getRole())) {
            parentService.updatePassword(account);
        }
        return Result.success();
    }
}