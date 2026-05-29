package com.example.mapper;

import com.example.entity.ParentSkill;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ParentSkillMapper {

    // 基础CRUD（已有）
    int insert(ParentSkill parentSkill);
    int deleteById(Integer id);
    int updateById(ParentSkill parentSkill);
    ParentSkill selectById(Integer id);
    List<ParentSkill> selectAll(ParentSkill parentSkill);

    // ========== 新增的自定义方法 ==========

    /**
     * 根据家长ID查询已选的技能ID列表
     * @param parentId 家长ID
     * @return 技能ID列表
     */
    List<Integer> selectSkillIdsByParentId(Integer parentId);

    /**
     * 根据家长ID删除所有关联（清空）
     * @param parentId 家长ID
     * @return 删除条数
     */
    int deleteByParentId(Integer parentId);

    /**
     * 根据家长ID和技能ID删除单个关联
     * @param parentId 家长ID
     * @param skillId 技能ID
     * @return 删除条数
     */
    int deleteByParentIdAndSkillId(@Param("parentId") Integer parentId, @Param("skillId") Integer skillId);
}