package com.example.mapper;

import com.example.entity.Committee;
import com.example.entity.ParentCommitteeApply;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface ParentCommitteeApplyMapper {

    @Select("SELECT COUNT(*) FROM parent_committee_apply WHERE parent_id = #{parentId} AND type = '加入' AND status = '待审核'")
    long countJoiningApplying(@Param("parentId") Integer parentId);

    int insert(ParentCommitteeApply apply);

    int updateById(ParentCommitteeApply apply);

    ParentCommitteeApply selectById(Integer id);

    List<ParentCommitteeApply> selectAll(ParentCommitteeApply apply);

    // 根据家长ID查询最新的申请记录
    ParentCommitteeApply selectLatestByParentId(@Param("parentId") Integer parentId);

    // 根据家长ID查询所有申请记录
    List<ParentCommitteeApply> selectByParentId(@Param("parentId") Integer parentId);

    // 根据家委ID查询申请记录（教师端用）
    List<ParentCommitteeApply> selectByCommitteeId(@Param("committeeId") Integer committeeId,
                                                   @Param("status") String status);

    // 根据教师ID查询申请记录
    List<ParentCommitteeApply> selectByTeacherId(@Param("teacherId") Integer teacherId,
                                                 @Param("status") String status,
                                                 @Param("parentName") String parentName);

    /**
     * 获取教师负责的所有家委列表
     */
    List<Committee> selectCommitteeListByTeacherId(@Param("teacherId") Integer teacherId);

    /**
     * 获取待审核的退出申请
     */
    List<ParentCommitteeApply> selectExitApplys(@Param("committeeId") Integer committeeId,
                                                @Param("status") String status);
}