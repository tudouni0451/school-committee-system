package com.example.mapper;

import com.example.entity.CancelApply;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CancelApplyMapper {
    int insert(CancelApply apply);
    int updateById(CancelApply apply);
    int deleteById(Integer id);
    CancelApply selectById(Integer id);
    List<CancelApply> selectByParentId(@Param("parentId") Integer parentId, @Param("status") String status);
    List<CancelApply> selectByStatus(@Param("status") String status); // 教师查询
    List<CancelApply> selectByTeacher(@Param("parentName") String parentName,
                                      @Param("status") String status);
}