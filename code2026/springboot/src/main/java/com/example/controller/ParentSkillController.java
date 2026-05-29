package com.example.controller;

import com.example.common.Result;
import com.example.entity.ParentSkill;
import com.example.entity.Skill;
import com.example.service.ParentSkillService;
import com.example.service.SkillService;
import com.example.mapper.ParentSkillMapper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parentSkill")
public class ParentSkillController {

    @Resource
    private ParentSkillService parentSkillService;

    @Resource
    private SkillService skillService;

    @Resource
    private ParentSkillMapper parentSkillMapper;

    //基础CRUD
    //新增
    @PostMapping("/add")
    public Result add(@RequestBody ParentSkill parentSkill) {
        parentSkillService.add(parentSkill);
        return Result.success();
    }

    //删除
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        parentSkillService.deleteById(id);
        return Result.success();
    }

    //修改
    @PutMapping("/update")
    public Result updateById(@RequestBody ParentSkill parentSkill) {
        parentSkillService.updateById(parentSkill);
        return Result.success();
    }

    //根据ID查询
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ParentSkill parentSkill = parentSkillService.selectById(id);
        return Result.success(parentSkill);
    }

    //查询所有
    @GetMapping("/selectAll")
    public Result selectAll(ParentSkill parentSkill) {
        List<ParentSkill> list = parentSkillService.selectAll(parentSkill);
        return Result.success(list);
    }

    //分页查询
    @GetMapping("/selectPage")
    public Result selectPage(ParentSkill parentSkill,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ParentSkill> page = parentSkillService.selectPage(parentSkill, pageNum, pageSize);
        return Result.success(page);
    }

    //业务接口

    /**
     * 获取所有启用的技能标签
     * 供家长选择时使用
     */
    @GetMapping("/getAvailableSkills")
    public Result getAvailableSkills() {
        Skill condition = new Skill();
        condition.setStatus("启用");
        List<Skill> list = skillService.selectAll(condition);
        return Result.success(list);
    }

    /**
     * 获取家长已选的技能ID列表
     * @param parentId 家长ID
     */
    @GetMapping("/getParentSkills/{parentId}")
    public Result getParentSkills(@PathVariable Integer parentId) {
        List<Integer> skillIds = parentSkillMapper.selectSkillIdsByParentId(parentId);
        return Result.success(skillIds);
    }

    /**
     * 保存家长技能（先删后加）
     * @param request 包含家长ID和技能ID列表
     */
    @PostMapping("/saveParentSkills")
    public Result saveParentSkills(@RequestBody SaveParentSkillsRequest request) {
        // 1. 先删除该家长的所有旧关联
        parentSkillMapper.deleteByParentId(request.getParentId());

        // 2. 再插入新的关联
        for (Integer skillId : request.getSkillIds()) {
            ParentSkill ps = new ParentSkill();
            ps.setParentId(request.getParentId());
            ps.setSkillId(skillId);
            parentSkillMapper.insert(ps);
        }
        return Result.success();
    }

    /**
     * 删除单个技能关联（取消选择时用）
     * @param parentId 家长ID
     * @param skillId 技能ID
     */
    @DeleteMapping("/deleteOne")
    public Result deleteOne(@RequestParam Integer parentId, @RequestParam Integer skillId) {
        parentSkillMapper.deleteByParentIdAndSkillId(parentId, skillId);
        return Result.success();
    }
}

/**
 * 保存家长技能的请求体类
 * 必须定义在同一个文件中，或者单独建一个类文件
 */
class SaveParentSkillsRequest {
    private Integer parentId;
    private List<Integer> skillIds;

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public List<Integer> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Integer> skillIds) {
        this.skillIds = skillIds;
    }
}