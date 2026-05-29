package com.example.controller;

import com.example.common.Result;
import com.example.entity.Skill;
import com.example.service.SkillService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//技能标签操作接口
@RestController
//所有接口以/skill开头，返回JSON
@RequestMapping("/skill")
public class SkillController {

    @Resource
    private SkillService skillService;

    // 新增
    @PostMapping("/add")
    public Result add(@RequestBody Skill skill) {
        skillService.add(skill);
        return Result.success();
    }

    //删除 路径参数id，删除指定技能
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        skillService.deleteById(id);
        return Result.success();
    }

    //修改
    @PutMapping("/update")
    public Result updateById(@RequestBody Skill skill) {
        skillService.updateById(skill);
        return Result.success();
    }

    //根据ID查询 返回单个技能
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Skill skill = skillService.selectById(id);
        return Result.success(skill);
    }

    //查询所有
    @GetMapping("/selectAll")
    public Result selectAll(Skill skill) {
        List<Skill> list = skillService.selectAll(skill);
        return Result.success(list);
    }

    //分页查询
    @GetMapping("/selectPage")
    public Result selectPage(Skill skill,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Skill> page = skillService.selectPage(skill, pageNum, pageSize);
        return Result.success(page);
    }

}