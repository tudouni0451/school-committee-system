package com.example.mapper;

import com.example.entity.Parent;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ParentMapper {


    //仅根据家委会ID查询家长列表
    List<Parent> selectByCommitteeIdOnly(@Param("committeeId") Integer committeeId);

    //根据家委会ID和技能ID查询拥有该技能的家长列表
    List<Parent> selectByCommitteeIdAndSkill(@Param("committeeId") Integer committeeId, @Param("skillId") Integer skillId);

    //根据班级ID查询所有家长
    List<Parent> selectByClassroomId(Integer classroomId);

    //根据家长ID和技能ID查询匹配的家长
    List<Parent> selectBySkillId(Integer classroomId, Integer skillId);

    //查询所有（支持按姓名和班级ID过滤）
    List<Parent> selectAll(@Param("name") String name, @Param("classroomId") Integer classroomId);

    //删除
    void deleteById(Integer id);

    //新增
    void insert(Parent parent);

    //按用户名查询
    Parent selectByUsername(String username);

    //修改
    int updateById(Parent parent);

    //根据ID查询
    Parent selectById(Integer id);

    /**
     * 只清空家长的家委信息
     */
    int clearCommitteeInfo(@Param("parentId") Integer parentId);

    /**
     * 只更新家长的家委相关信息
     */
    int updateCommitteeInfo(Parent parent);

    // ========== 新增的方法 ==========

    /**
     * 根据多个班级ID查询家长（教师端用）
     * @param classroomIds 班级ID列表
     * @param name 家长姓名（可选）
     * @return 家长列表
     */
    List<Parent> selectByClassroomIds(@Param("classroomIds") List<Integer> classroomIds,
                                      @Param("name") String name);

    /**
     * 根据家委ID查询家长列表
     */
    List<Parent> selectByCommitteeId(@Param("committeeId") Integer committeeId,
                                     @Param("parentName") String parentName);

    void updateStatus(Parent parent);

    /**
     * 选择性更新家长信息（只更新非null字段）
     */
    int updateSelective(Parent parent);

}