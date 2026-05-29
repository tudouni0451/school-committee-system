package com.example.service;  // 修改这里

import com.example.entity.ParentSkill;
import com.example.mapper.ParentSkillMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParentSkillService {

    /**
     * 根据ID更新
     */
    @Transactional
    public void updateById(ParentSkill parentSkill) {
        parentSkillMapper.updateById(parentSkill);
    }

    /**
     * 根据ID查询
     */
    public ParentSkill selectById(Integer id) {
        return parentSkillMapper.selectById(id);
    }

    /**
     * 查询所有（带条件）
     */
    public List<ParentSkill> selectAll(ParentSkill parentSkill) {
        return parentSkillMapper.selectAll(parentSkill);
    }

    /**
     * 分页查询
     */
    public PageInfo<ParentSkill> selectPage(ParentSkill parentSkill, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParentSkill> list = parentSkillMapper.selectAll(parentSkill);
        return PageInfo.of(list);
    }

    @Resource
    private ParentSkillMapper parentSkillMapper;

    /**
     * 添加单个家长技能关联
     */
    @Transactional
    public void add(ParentSkill parentSkill) {
        parentSkillMapper.insert(parentSkill);
    }

    /**
     * 根据ID删除单个家长技能关联
     */
    @Transactional
    public void deleteById(Integer id) {
        parentSkillMapper.deleteById(id);
    }

    /**
     * 根据家长ID查询已选的技能ID列表
     */
    public List<Integer> selectSkillIdsByParentId(Integer parentId) {
        return parentSkillMapper.selectSkillIdsByParentId(parentId);
    }

    /**
     * 更新家长的技能关联（先删除，后插入）
     */
    @Transactional
    public void updateParentSkills(Integer parentId, List<Integer> skillIds) {
        // 先删除该家长的所有技能关联
        parentSkillMapper.deleteByParentId(parentId);

        // 如果技能列表不为空，则批量插入
        if (skillIds != null && !skillIds.isEmpty()) {
            for (Integer skillId : skillIds) {
                ParentSkill parentSkill = new ParentSkill();
                parentSkill.setParentId(parentId);
                parentSkill.setSkillId(skillId);
                parentSkillMapper.insert(parentSkill);
            }
        }
    }

    /**
     * 批量插入家长技能关联
     */
    @Transactional
    public void addParentSkills(Integer parentId, List<Integer> skillIds) {
        if (skillIds != null && !skillIds.isEmpty()) {
            for (Integer skillId : skillIds) {
                ParentSkill parentSkill = new ParentSkill();
                parentSkill.setParentId(parentId);
                parentSkill.setSkillId(skillId);
                parentSkillMapper.insert(parentSkill);
            }
        }
    }

    /**
     * 删除家长的所有技能关联
     */
    @Transactional
    public void deleteByParentId(Integer parentId) {
        parentSkillMapper.deleteByParentId(parentId);
    }
}