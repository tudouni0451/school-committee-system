package com.example.controller;

import com.example.common.Result;
import com.example.entity.Classroom;
import com.example.entity.Committee;
import com.example.entity.Teacher;
import com.example.service.CommitteeService;
import com.example.service.TeacherService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // 返回JSON数据
@RequestMapping("/teacher/committee") // 教师权限接口前缀
public class TeacherCommitteeController {

    @Resource
    private CommitteeService committeeService;

    @Resource
    private TeacherService teacherService;

    @Resource
    private HttpServletRequest request;

    // 获取当前登录的教师（权限基础）
    private Teacher getCurrentTeacher() {
        // 从session获取教师信息
        Teacher teacher = (Teacher) request.getSession().getAttribute("user");

        // 添加调试信息
        System.out.println("=== 获取当前教师 ===");
        System.out.println("Session ID: " + request.getSession().getId());
        System.out.println("从Session获取的user: " + teacher);

        if (teacher == null) {
            // 尝试用teacherId获取
            Integer teacherId = (Integer) request.getSession().getAttribute("teacherId");
            System.out.println("从Session获取的teacherId: " + teacherId);

            if (teacherId != null) {
                teacher = teacherService.selectById(teacherId);
                System.out.println("根据teacherId查询的教师: " + teacher);
            }
        }

        if (teacher == null) {
            throw new RuntimeException("教师未登录");
        }
        return teacher;
    }

    // 分页查询：只查自己负责班级的家委
    @GetMapping("/selectPage")
    public Result selectPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {

        Teacher teacher = getCurrentTeacher();

        // 调用service，只查询该教师负责班级的家委
        PageInfo<Committee> page = committeeService.selectPageByTeacherId(teacher.getId(), name, pageNum, pageSize);
        return Result.success(page);
    }

    // 新增：只能新增自己班级的家委
    @PostMapping("/add")
    public Result add(@RequestBody Committee committee) {
        Teacher teacher = getCurrentTeacher();
        // 检查这个班级是否属于当前教师
        boolean isMyClass = teacherService.checkClassroomBelongToTeacher(teacher.getId(), committee.getClassroomId());
        if (!isMyClass) {
            return Result.error("只能为您负责的班级创建家委");
        }
        committeeService.add(committee);
        return Result.success();
    }

    /**
     * 修改家委
     */
    @PutMapping("/update")
    public Result update(@RequestBody Committee committee) {
        Teacher teacher = getCurrentTeacher();
        // 查询原家委信息
        Committee exist = committeeService.selectById(committee.getId());
        if (exist == null) {
            return Result.error("家委不存在");
        }
        // 检查原班级是否属于当前教师
        boolean isMyClass = teacherService.checkClassroomBelongToTeacher(teacher.getId(), exist.getClassroomId());
        if (!isMyClass) {
            return Result.error("只能修改您负责班级的家委");
        }
        // 如果修改了班级，检查新班级是否属于当前教师
        if (committee.getClassroomId() != null && !committee.getClassroomId().equals(exist.getClassroomId())) {
            boolean isNewClassMine = teacherService.checkClassroomBelongToTeacher(teacher.getId(), committee.getClassroomId());
            if (!isNewClassMine) {
                return Result.error("只能将家委转移到您负责的班级");
            }
        }

        committeeService.updateById(committee);
        return Result.success();
    }

    /**
     * 删除家委
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        Teacher teacher = getCurrentTeacher();

        Committee exist = committeeService.selectById(id);
        if (exist == null) {
            return Result.error("家委不存在");
        }

        // 检查这个家委的班级是否属于当前教师
        boolean isMyClass = teacherService.checkClassroomBelongToTeacher(teacher.getId(), exist.getClassroomId());
        if (!isMyClass) {
            return Result.error("只能删除您负责班级的家委");
        }

        committeeService.deleteById(id);
        return Result.success();
    }


    // 获取自己的可用班级
    @GetMapping("/availableClassrooms")
    public Result getAvailableClassrooms(@RequestParam(required = false) Integer currentCommitteeId) {
        Teacher teacher = getCurrentTeacher();

        List<Classroom> list = teacherService.selectAvailableClassrooms(teacher.getId(), currentCommitteeId);
        return Result.success(list);
    }

    /**
     * 根据ID查询单个家委
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Teacher teacher = getCurrentTeacher();

        Committee committee = committeeService.selectById(id);
        if (committee == null) {
            return Result.error("家委不存在");
        }

        // 检查是否有权限查看
        boolean isMyClass = teacherService.checkClassroomBelongToTeacher(teacher.getId(), committee.getClassroomId());
        if (!isMyClass) {
            return Result.error("无权查看其他班级的家委");
        }

        return Result.success(committee);
    }
}