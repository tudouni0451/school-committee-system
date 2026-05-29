package com.example.mapper;

import com.example.entity.Cart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// 操作购物车相关数据接口
public interface CartMapper {

        // 新增
        int insert(Cart cart);

        // 删除
        int deleteById(Integer id);

        // 修改
        int updateById(Cart cart);

        // 根据ID查询
        Cart selectById(Integer id);

        // 查询所有
        List<Cart> selectAll(Cart cart);

        // 根据任务ID和家长ID查询
        // 加@Param 可以直接用参数名
        @Select("select * from cart where task_id = #{taskId} and parent_id = #{parentId}")
        Cart selectByTaskIdAndParentId(@Param("taskId") Integer taskId, @Param("parentId") Integer parentId);

        // 根据任务ID删除
        @Delete("delete from cart where task_id = #{taskId}")
        void deleteByTaskId(Integer taskId);

        // 根据任务清单ID和家长ID查询
        @Select("select * from cart where task_list_id = #{taskListId} and parent_id = #{parentId}")
        Cart selectByTaskListIdAndParentId(@Param("taskListId") Integer taskListId, @Param("parentId") Integer parentId);
}