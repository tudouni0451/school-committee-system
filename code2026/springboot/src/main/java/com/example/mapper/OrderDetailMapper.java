package com.example.mapper;

import com.example.entity.OrderDetail;
import com.example.entity.Submit;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// 操作订单信息相关数据接口
public interface OrderDetailMapper {

        //新增
        int insert(OrderDetail orderDetail);

        // 删除
        int deleteById(Integer id);

        // 修改
        int updateById(OrderDetail orderDetail);

        // 根据ID查询
        OrderDetail selectById(Integer id);

        // 查询所有
        List<OrderDetail> selectAll(OrderDetail orderDetail);

        List<OrderDetail> selectByOrderId(Integer orderId);

        OrderDetail selectByTaskListIdAndStatus(Integer taskListId);

        Submit selectLatestSubmit(@Param("orderId") Integer orderId, @Param("taskId") Integer taskId);

        // OrderDetailMapper.java
        OrderDetail selectByOrderIdAndTaskId(@Param("orderId") Integer orderId, @Param("taskId") Integer taskId);

        @Select("select od.* from order_detail od " +
                "left join orders o on od.order_id = o.id " +
                "where od.task_list_id = #{taskListId} " +
                "and o.status in ('待审核', '已通过')")
        List<OrderDetail> selectByTaskListIdAndStatusList(@Param("taskListId") Integer taskListId);
}