package com.example.mapper;

import com.example.entity.Task;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 操作任务相关数据接口
public interface TaskMapper {
        // 新增
        int insert(Task task);
        // 删除
        int deleteById(Integer id);
        // 修改
        int updateById(Task task);
        // 根据ID查询
        Task selectById(Integer id);
        // 查询所有（必须存在）
        List<Task> selectAll(Task task);

        int updateRecommend(Task task);

        List<Task> selectByStatus(@Param("status") String status);

        List<Task> selectTeacherArchive(@Param("teacherId") Integer teacherId,
                                        @Param("name") String name,
                                        @Param("status") String status,
                                        @Param("committeeId") Integer committeeId);

        List<Task> selectParentArchive(@Param("parentId") Integer parentId,
                                       @Param("name") String name,
                                       @Param("status") String status);

}