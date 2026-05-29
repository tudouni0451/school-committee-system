package com.example.controller;

import com.example.common.Result;
import com.example.entity.Committee;
import com.example.service.CommitteeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/committee") // 所有接口都以/committee 为前缀，返回JSON格式数据
public class CommitteeController {

    @Resource
    private CommitteeService committeeService;

    // 新增/根据ID删除/更新/根据ID查询
    @PostMapping("/add")
    public Result add(@RequestBody Committee committee) {
        committeeService.add(committee);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        committeeService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Committee committee) {
        committeeService.updateById(committee);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Committee committee = committeeService.selectById(id);
        return Result.success(committee);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Committee committee) {
        List<Committee> list = committeeService.selectAll(committee);
        return Result.success(list);
    }


    /**
     * 分页查询所有家委
     * @param committee
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/selectPage")
    public Result selectPage(Committee committee,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Committee> page = committeeService.selectPage(committee, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据班级ID查询单个家委
     * @param classroomId
     * @return
     */
    @GetMapping("/selectByClassroomId/{classroomId}")
    public Result selectByClassroomId(@PathVariable Integer classroomId) {
        // 关键修复：方法名改为 selectSingleByClassroomId
        Committee committee = committeeService.selectSingleByClassroomId(classroomId);
        return Result.success(committee);
    }

    /**
     * 根据班级 ID 查询家委列表 List版本
     * @param classroomId
     * @return
     */
    @GetMapping("/selectListByClassroomId/{classroomId}")
    public Result selectListByClassroomId(@PathVariable Integer classroomId) {
        List<Committee> list = committeeService.selectListByClassroomId(classroomId);
        return Result.success(list);
    }

    /**
     * 根据教师 ID 查询其负责班级的家委列表
     * @param teacherId
     * @return
     */
    @GetMapping("/selectByTeacherId/{teacherId}")
    public Result selectByTeacherId(@PathVariable Integer teacherId) {
        List<Committee> list = committeeService.selectByTeacherId(teacherId);
        return Result.success(list);
    }
}