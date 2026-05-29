package com.example.controller;

import com.example.common.Result;
import com.example.entity.Classroom;
import com.example.mapper.ClassroomMapper;  // 导入
import com.example.service.ClassroomService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// 标记这是控制器，且返回JSON数据（@RestController = @Controller + @ResponseBody）
@RestController
// 所有接口的基础路径：前端调/api/classroom/xxx，这里对应@RequestMapping("/classroom")
@RequestMapping("/classroom")
public class ClassroomController {

    // 依赖注入：把ClassroomService的实例注入进来（不用自己new）
    @Resource
    private ClassroomService classroomService;

    // 依赖注入：把ClassroomMapper的实例注入进来
    @Resource
    private ClassroomMapper classroomMapper;  // 添加这行

    // 新增班级接口：POST请求，路径/add；@RequestBody把前端传的JSON转成Classroom对象
    @PostMapping("/add")
    public Result add(@RequestBody Classroom classroom) {
        // 调用服务层的add方法（新增班级）
        classroomService.add(classroom);
        // 返回成功结果（Result.success()是自定义方法，返回{code:200, msg:"成功", data:null}）
        return Result.success();
    }

    //删除班级接口：DELETE请求，路径/delete/{id}；@PathVariable把URL里的id取出来
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        // 调用服务层的deleteById方法（删除指定id的班级）
        classroomService.deleteById(id);
        return Result.success();
    }

    //修改班级接口：PUT请求，路径/update；@RequestBody接收前端传的Classroom对象
    @PutMapping("/update")
    public Result updateById(@RequestBody Classroom classroom) {
        // 调用服务层的updateById方法（修改班级）
        classroomService.updateById(classroom);
        return Result.success();
    }

    //根据ID查询班级接口：GET请求，路径/selectById/{id}
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        // 调用服务层的selectById方法，查单个班级
        Classroom classroom = classroomService.selectById(id);
        // 返回成功结果，把班级数据放在data里
        return Result.success(classroom);
    }

    //查询所有班级接口：GET请求，路径/selectAll；Classroom是查询条件（前端可传grade等）
    @GetMapping("/selectAll")
    public Result selectAll(Classroom classroom) {
        // 调用服务层的selectAll方法，查所有班级（带条件）
        List<Classroom> list = classroomService.selectAll(classroom);
        return Result.success(list);
    }

    //分页查询班级接口：GET请求，路径/selectPage
    @GetMapping("/selectPage")
    public Result selectPage(Classroom classroom,
                             //@RequestParam：前端传的pageNum，默认1
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             //前端传的pageSize，默认10
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        //调用服务层的selectPage方法，分页查询
        PageInfo<Classroom> page = classroomService.selectPage(classroom, pageNum, pageSize);
        //返回分页结果（PageInfo里包含list、total、pageNum等）
        return Result.success(page);
    }

    @GetMapping("/selectWithoutCommittee")
    public Result selectWithoutCommittee() {
        List<Classroom> list = classroomService.selectWithoutCommittee();
        return Result.success(list);
    }

    @GetMapping("/selectAvailableForTeacher")
    public Result selectAvailableForTeacher() {
        List<Classroom> list = classroomService.selectAvailableForTeacher();
        return Result.success(list);
    }

    /**
     * 获取班级邀请码
     */
    @GetMapping("/inviteCode/{id}")
    public Result getInviteCode(@PathVariable Integer id) {
        Classroom classroom = classroomService.selectById(id);
        if (classroom == null) {
            return Result.error("班级不存在");
        }
        return Result.success(classroom.getInviteCode());
    }

    /**
     * 根据邀请码查询班级信息（家长注册时使用）
     */
    @GetMapping("/findByInviteCode/{code}")
    public Result findByInviteCode(@PathVariable String code) {
        Classroom classroom = classroomService.selectByInviteCode(code);
        if (classroom == null) {
            return Result.error("邀请码无效");
        }
        classroom.setInviteCode(null); // 不暴露邀请码
        return Result.success(classroom);
    }

    /**
     * 手动触发年级升级接口：POST请求，路径/manualUpgrade
     */
    @PostMapping("/manualUpgrade")
    public Result manualUpgrade() {
        //1.查所有班级
        List<Classroom> allClassrooms = classroomService.selectAll(null);
        //初始化统计数：升级数、毕业数、跳过数
        int upgradedCount = 0;
        int graduatedCount = 0;
        int skippedCount = 0;
        //2.遍历每个班级，逐个处理
        for (Classroom classroom : allClassrooms) {
            //如果已经是毕业班（isGraduated=1），跳过
            if (classroom.getIsGraduated() == 1) {
                skippedCount++;
                continue; // 跳过当前循环，处理下一个班级
            }
            //获取年级数字（gradeLevel）
            String gradeLevel = classroom.getGradeLevel();
            // 如果gradeLevel为空，把汉字年级转成数字（比如“一”转“1”）
            if (gradeLevel == null || gradeLevel.isEmpty()) {
                gradeLevel = convertChineseToNumber(classroom.getGrade());
                classroom.setGradeLevel(gradeLevel);
            }
            // 如果gradeLevel还是空，跳过（无效年级）
            if (gradeLevel == null) continue;
            //把gradeLevel转成整数（比如“1”转1）
            int level = Integer.parseInt(gradeLevel);
            //3.处理非毕业班：
            if (level < 6) {
                //年级+1（比如1→2，5→6）
                level++;
                //数字转汉字（比如2→“二”）
                String newGrade = convertNumberToChinese(level);
                //更新班级信息：
                classroom.setGrade(newGrade); //年级改新的
                classroom.setGradeLevel(String.valueOf(level)); // 年级数字改新的
                classroom.setIsGraduated(0); //还是非毕业班
                classroom.setGraduateYear(null); //清空毕业年份
                classroom.setDisplayName(newGrade + "（" + classroom.getRoom() + "）班"); // 更新展示名
                upgradedCount++; //升级数+1
                //立即更新到数据库
                classroomService.updateById(classroom);
            } else if (level == 6) { //4.处理六年级：标记为毕业班
                //拿当前年份（比如2025），拼“2025届”
                int currentYear = LocalDate.now().getYear();
                String graduateYear = currentYear + "届";
                //更新班级信息：
                classroom.setIsGraduated(1);
                classroom.setGraduateYear(graduateYear);
                classroom.setGradeLevel("0");
                classroom.setDisplayName(graduateYear + "（" + classroom.getRoom() + "）班");
                graduatedCount++;
                //立即更新到数据库
                classroomService.updateById(classroom);
            }
        }
        //5.返回统计结果
        return Result.success("升级完成，非毕业班升级：" + upgradedCount + "个，毕业班：" + graduatedCount + "个，已毕业班级跳过：" + skippedCount + "个");
    }

    /**
     * 工具方法：将中文年级转换为数字（比如“一”→“1”）
     * @param chinese
     * @return
     */
    private String convertChineseToNumber(String chinese) {
        if (chinese == null) return null;
        switch (chinese) {
            case "一": return "1";
            case "二": return "2";
            case "三": return "3";
            case "四": return "4";
            case "五": return "5";
            case "六": return "6";
            default: return null;
        }
    }

    /**
     * 将数字转换为中文
     * @param number
     * @return
     */
    private String convertNumberToChinese(int number) {
        switch (number) {
            case 1: return "一";
            case 2: return "二";
            case 3: return "三";
            case 4: return "四";
            case 5: return "五";
            case 6: return "六";
            default: return String.valueOf(number);
        }
    }

    /**
     * 生成展示名
     * @param classroom
     * @return
     */
    private String generateDisplayName(Classroom classroom) {
        if (classroom.getIsGraduated() == 1) {
            return classroom.getGraduateYear() + "（" + classroom.getRoom() + "）班";
        } else {
            return classroom.getGrade() + "（" + classroom.getRoom() + "）班";
        }
    }

}