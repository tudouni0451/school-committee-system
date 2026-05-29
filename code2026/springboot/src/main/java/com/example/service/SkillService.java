package com.example.service;

import com.example.entity.Skill;
import com.example.mapper.SkillMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

// 技能业务处理 几乎没有添加任何业务逻辑
@Service
public class SkillService {

    @Resource
    private SkillMapper skillMapper;

    /**
     * 新增
     * @param skill
     */
    public void add(Skill skill) {
        skillMapper.insert(skill);
    }

    /**
     * 删除
     * @param id
     */
    public void deleteById(Integer id) {
        skillMapper.deleteById(id);
    }

    /**
     * 修改
     * @param skill
     */
    public void updateById(Skill skill) {
        skillMapper.updateById(skill);
    }

    /**
     * 根据ID查询
     * @param id
     * @return
     */
    public Skill selectById(Integer id) {
        return skillMapper.selectById(id);
    }

    /**
     * 查询所有
     * @param skill
     * @return
     */
    public List<Skill> selectAll(Skill skill) {
        return skillMapper.selectAll(skill);
    }

    /**
     * 分页查询
     * @param skill
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageInfo<Skill> selectPage(Skill skill, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Skill> list = skillMapper.selectAll(skill);
        return PageInfo.of(list);
    }

}