package com.example.mapper;

import com.example.entity.Classroom;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// Mapper接口：MyBatis会根据这个接口的方法名，匹配XML里的SQL
public interface ClassroomMapper {

    // 新增班级：返回影响的行数（比如1=插入成功）
    int insert(Classroom classroom);

    // 删除班级：根据ID，返回影响的行数
    int deleteById(Integer id);

    // 修改班级：根据ID，返回影响的行数
    int updateById(Classroom classroom);

    // 根据ID查询班级：返回Classroom对象
    Classroom selectById(Integer id);

    // 查询所有班级（带条件）：返回List<Classroom>
    List<Classroom> selectAll(Classroom classroom);

    // 查询没有家委的班级
    List<Classroom> selectWithoutCommittee();

    // 查询可用于教师下拉框的班级（未被任何教师关联）
    List<Classroom> selectAvailableForTeacher();

    /**
     * 根据班级ID列表查询可用的班级（没有家委的）
     * @param classroomIds 班级ID列表
     * @param currentCommitteeId 当前编辑的家委ID（为null时排除所有有家委的班级）
     */
    List<Classroom> selectAvailableByClassroomIds(@Param("classroomIds") List<Integer> classroomIds,
                                                  @Param("currentCommitteeId") Integer currentCommitteeId);
    /**
     * 根据年级和班级精确查询
     */
    Classroom selectByGradeAndRoom(@Param("grade") String grade, @Param("room") String room);

    Classroom selectByInviteCode(@Param("inviteCode") String inviteCode);

}