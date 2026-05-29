//package com.example.controller;
//
//import com.example.common.Result;
//import com.example.entity.*;
//import com.example.service.*;
//import com.github.pagehelper.PageInfo;
//import jakarta.annotation.Resource;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//// 家长操作接口
//@RestController
//@RequestMapping("/parent")
//public class ParentController {
//
//    @Resource
//    private ParentService parentService;
//
//    @Resource
//    private SkillService skillService;
//
//    @Resource
//    private ParentSkillService parentSkillService;
//
//    @Resource
//    private CommitteeService committeeService;
//
//    @Resource
//    private ParentCommitteeApplyService applyService;
//
//    /**
//     * 家长申请退出家委
//     */
//    @PostMapping("/committee/applyExit")
//    public Result applyExit(@RequestBody ParentCommitteeApply apply) {
//        applyService.applyExit(apply.getParentId(), apply.getCommitteeId(),
//                apply.getCommitteeName(), apply.getReason());
//        return Result.success();
//    }
//
//    /**
//     * 获取家委详细信息
//     */
//    @GetMapping("/committee/myCommittee")
//    public Result getMyCommittee(@RequestParam Integer committeeId) {
//        Committee committee = committeeService.selectById(committeeId);
//        return Result.success(committee);
//    }
//
//    /**
//     * 获取家长可申请的家委列表（只显示当前家长所在班级的家委）
//     */
//    @GetMapping("/committee/selectPage")
//    public Result selectCommitteePage(
//            @RequestParam(defaultValue = "1") Integer pageNum,
//            @RequestParam(defaultValue = "10") Integer pageSize,
//            @RequestParam Integer parentId) {
//
//        // 1. 查询家长信息，获取所在班级
//        Parent parent = parentService.selectById(parentId);
//        if (parent == null || parent.getClassroomId() == null) {
//            return Result.success(new PageInfo<>()); // 返回空列表
//        }
//
//        // 2. 查询该班级的家委
//        Committee condition = new Committee();
//        condition.setClassroomId(parent.getClassroomId());
//        PageInfo<Committee> page = committeeService.selectPage(condition, pageNum, pageSize);
//
//        return Result.success(page);
//    }
//
//    /**
//     * 获取家长当前的申请状态
//     */
//    @GetMapping("/committee/myApplication")
//    public Result getMyApplication(@RequestParam Integer parentId) {
//        ParentCommitteeApply apply = applyService.getCurrentApply(parentId);
//        return Result.success(apply);
//    }
//
//    /**
//     * 家长申请加入家委
//     */
//    @PostMapping("/committee/apply")
//    public Result applyCommittee(@RequestBody ParentCommitteeApply apply) {
//        applyService.apply(apply.getParentId(), apply.getCommitteeId(), apply.getCommitteeName());
//        return Result.success();
//    }
//
//    /**
//     * 获取家长的申请记录
//     */
//    @GetMapping("/committee/myRecords")
//    public Result getMyRecords(@RequestParam Integer parentId) {
//        List<ParentCommitteeApply> list = applyService.getRecords(parentId);
//        return Result.success(list);
//    }
//
//    @GetMapping("/selectPage")
//    public Result selectPage(
//            @RequestParam(defaultValue = "1") Integer pageNum,
//            @RequestParam(defaultValue = "10") Integer pageSize,
//            @RequestParam(required = false) String name,
//            @RequestParam(required = false) List<Integer> classroomIds) {  // 加上这个参数
//
//        Parent parent = new Parent();
//        parent.setName(name);
//        parent.setClassroomIds(classroomIds);
//
//        PageInfo<Parent> pageInfo = parentService.selectPage(parent, pageNum, pageSize);
//        return Result.success(pageInfo);
//    }
//
//    /**
//     * 专门更新家长状态
//     */
//    @PutMapping("/updateStatus")
//    public Result updateStatus(@RequestBody Parent parent) {
//        parentService.updateStatus(parent.getId(), parent.getStatus());
//        return Result.success();
//    }
//
//    // 删除
//    @DeleteMapping("/delete/{id}")
//    public Result delete(@PathVariable Integer id) {
//        parentService.deleteById(id);
//        return Result.success();
//    }
//
//    //新增
//    @PostMapping("/add")
//    public Result add(@RequestBody Parent parent) {
//        parentService.add(parent);
//        return Result.success();
//    }
//
//    // 修改/更新（包含技能关联）
//    @PutMapping("/update")
//    public Result update(@RequestBody Parent parent) {
//        parentService.update(parent);
//        // 更新技能关联
//        if (parent.getSkillIds() != null) {
//            parentSkillService.updateParentSkills(parent.getId(), parent.getSkillIds());
//        }
//        return Result.success();
//    }
//
//    // 按id查询
//    @GetMapping("/selectById/{id}")
//    public Result selectById(@PathVariable Integer id) {
//        Parent parent = parentService.selectById(id);
//        // 查询该家长已选的技能ID列表
//        List<Integer> skillIds = parentSkillService.selectSkillIdsByParentId(id);
//        parent.setSkillIds(skillIds);
//        return Result.success(parent);
//    }
//
//    /**
//     * 获取所有启用的技能标签（用于下拉框）
//     */
//    @GetMapping("/selectAllSkills")
//    public Result selectAllSkills() {
//        Skill skill = new Skill();
//        skill.setStatus("启用");
//        List<Skill> list = skillService.selectAll(skill);
//        return Result.success(list);
//    }
//
//
//}
package com.example.controller;

import com.example.common.Result;
import com.example.entity.*;
import com.example.service.*;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 家长操作接口
@RestController
@RequestMapping("/parent")
public class ParentController {

    @Resource
    private ParentService parentService;

    @Resource
    private SkillService skillService;

    @Resource
    private ParentSkillService parentSkillService;

    @Resource
    private CommitteeService committeeService;

    @Resource
    private ParentCommitteeApplyService applyService;

    //新增：注入HttpServletRequest，用于获取登录家长的Session
    @Resource
    private HttpServletRequest request;

    /**
     * 新增
     * @return
     */
    private Parent getCurrentParent() {
        //从Session中取出 user对象
        Parent parent = (Parent) request.getSession().getAttribute("user");
        if (parent == null) {
            throw new RuntimeException("请先登录");
        }
        return parent;
    }

    /**
     * 家长申请退出家委
     * @param apply
     * @return
     */
    @PostMapping("/committee/applyExit")
    public Result applyExit(@RequestBody ParentCommitteeApply apply) {
        // 改造：从Session取家长ID，不用前端传
        Parent currentParent = getCurrentParent();
        applyService.applyExit(currentParent.getId(), apply.getCommitteeId(),
                apply.getCommitteeName(), apply.getReason());
        return Result.success();
    }

    /**
     * 获取家委详细信息
     * @param committeeId
     * @return
     */
    @GetMapping("/committee/myCommittee")
    public Result getMyCommittee(@RequestParam Integer committeeId) {
        Committee committee = committeeService.selectById(committeeId);
        return Result.success(committee);
    }


    /**
     * 获取家长可申请的家委列表（只显示当前家长所在班级的家委）
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/committee/selectPage")
    public Result selectCommitteePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) { // 移除parentId参数
        //从Session取家长ID，不用前端传
        Parent currentParent = getCurrentParent();
        if (currentParent.getClassroomId() == null) {
            return Result.success(new PageInfo<>()); // 返回空列表
        }
        //查询该班级的家委
        Committee condition = new Committee();
        condition.setClassroomId(currentParent.getClassroomId());
        PageInfo<Committee> page = committeeService.selectPage(condition, pageNum, pageSize);

        return Result.success(page);
    }

    /**
     * 获取家长当前的申请状态
     * @return
     */
    @GetMapping("/committee/myApplication")
    public Result getMyApplication() { // 移除parentId参数
        //从Session取家长ID
        Parent currentParent = getCurrentParent();
        ParentCommitteeApply apply = applyService.getCurrentApply(currentParent.getId());
        return Result.success(apply);
    }

    /**
     * 家长申请加入家委
     * @param apply
     * @return
     */
    @PostMapping("/committee/apply")
    public Result applyCommittee(@RequestBody ParentCommitteeApply apply) {
        //从Session取家长ID
        Parent currentParent = getCurrentParent();
        applyService.apply(currentParent.getId(), apply.getCommitteeId(), apply.getCommitteeName());
        return Result.success();
    }

    /**
     * 获取家长的申请记录
     * @return
     */
    @GetMapping("/committee/myRecords")
    public Result getMyRecords() { // 移除parentId参数
        //从Session取家长ID
        Parent currentParent = getCurrentParent();
        List<ParentCommitteeApply> list = applyService.getRecords(currentParent.getId());
        return Result.success(list);
    }

    /**
     * 分页查询
     * @param pageNum
     * @param pageSize
     * @param name
     * @param classroomIds
     * @return
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<Integer> classroomIds) {
        Parent parent = new Parent();
        parent.setName(name);
        parent.setClassroomIds(classroomIds);
        PageInfo<Parent> pageInfo = parentService.selectPage(parent, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 专门更新家长状态
     * @param parent
     * @return
     */
    @PutMapping("/updateStatus")
    public Result updateStatus(@RequestBody Parent parent) {
        parentService.updateStatus(parent.getId(), parent.getStatus());
        return Result.success();
    }

    /**
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        parentService.deleteById(id);
        return Result.success();
    }

    /**
     * 新增
     * @param parent
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody Parent parent) {
        parentService.add(parent);
        return Result.success();
    }

    /**
     * 修改/更新（包含技能关联）
     * @param parent
     * @return
     */
    @PutMapping("/update")
    public Result update(@RequestBody Parent parent) {
        parentService.update(parent);
        // 更新技能关联
        if (parent.getSkillIds() != null) {
            parentSkillService.updateParentSkills(parent.getId(), parent.getSkillIds());
        }
        return Result.success();
    }

    /**
     * 按id查询
     * @param id
     * @return
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Parent parent = parentService.selectById(id);
        //查询该家长已选的技能ID列表
        List<Integer> skillIds = parentSkillService.selectSkillIdsByParentId(id);
        parent.setSkillIds(skillIds);
        return Result.success(parent);
    }

    /**
     * 获取所有启用的技能标签（用于下拉框）
     */
    @GetMapping("/selectAllSkills")
    public Result selectAllSkills() {
        Skill skill = new Skill();
        skill.setStatus("启用");
        List<Skill> list = skillService.selectAll(skill);
        return Result.success(list);
    }
}
