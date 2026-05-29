package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.*;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private OrderDetailMapper orderDetailMapper;
    @Resource
    private CartMapper cartMapper;
    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private SkillMapper skillMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper;
    @Resource
    private TaskSubmitMapper taskSubmitMapper;  // 添加这一行

    /**
     * 从购物车创建订单
     * @param orders
     */
    @Transactional
    public void add(Orders orders) {
        List<Cart> cartList = orders.getCartList();
        //检查每个清单是否已被其他家长申请（保持不变）
        //并发检查–防止同一任务清单被多人同时申请
        for (Cart cart : cartList) {
            if (cart.getTaskListId() != null) {
                OrderDetail existing = orderDetailMapper.selectByTaskListIdAndStatus(cart.getTaskListId());
                if (existing != null) {
                    throw new RuntimeException("该任务清单已被其他家长申请，请选择其他清单");
                }
            }
        }
        //创建订单主表
        orders.setStatus("待审核");
        orders.setTime(DateUtil.now());
        ordersMapper.insert(orders);
        //将自增主键赋值给orders.id，然后取出作为orderId
        Integer orderId = orders.getId();
        //每个购物车项对应一条order_detail记录
        for (Cart cart : cartList) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orderId);
            // 设置任务信息
            if (cart.getTaskListId() != null) {
                // 清单级申请
                TaskList taskList = taskListMapper.selectById(cart.getTaskListId());
                if (taskList != null) {
                    orderDetail.setTaskListId(cart.getTaskListId());
                    orderDetail.setTaskListContent(taskList.getContent());
                    Task task = taskMapper.selectById(taskList.getTaskId());
                    orderDetail.setTaskId(task.getId());
                    orderDetail.setTaskName(task.getName());
                    orderDetail.setTaskImg(task.getImg());
                    //某些任务可能由系统自动分配给了家长，此时task_assign表中已经有一条记录
                    TaskAssign assign = taskAssignMapper.selectByTaskListIdAndParentId(
                            cart.getTaskListId(), orders.getParentId());
                    if (assign != null) {
                        orderDetail.setTaskAssignId(assign.getId());
                    }
                }
            } else {
                //任务级申请（没有清单）
                Task task = taskMapper.selectById(cart.getTaskId());
                orderDetail.setTaskId(cart.getTaskId());
                orderDetail.setTaskName(task.getName());
                orderDetail.setTaskImg(task.getImg());
            }
            orderDetailMapper.insert(orderDetail);
            //删除购物车项
            if (cart.getId() != null) {
                cartMapper.deleteById(cart.getId());
            }
        }
    }

    /**
     *
     * @param orders
     */
    @Transactional
    public void review(Orders orders) {
        Orders dbOrders = ordersMapper.selectById(orders.getId());
        if (dbOrders == null) {
            throw new RuntimeException("订单不存在");
        }

        String oldStatus = dbOrders.getStatus();
        dbOrders.setStatus(orders.getStatus());

        // 如果状态变为"已通过"，创建分配记录
        if ("已通过".equals(orders.getStatus()) && !"已通过".equals(oldStatus)) {
            List<OrderDetail> detailList = orderDetailMapper.selectByOrderId(orders.getId());

            for (OrderDetail detail : detailList) {
                // 检查是否已经有分配记录
                TaskAssign existingAssign = taskAssignMapper.selectByTaskListIdAndParentId(detail.getTaskListId(), dbOrders.getParentId());
                if (existingAssign != null) {
                    continue;
                }

                TaskAssign assign = new TaskAssign();
                assign.setTaskId(detail.getTaskId());
                assign.setTaskListId(detail.getTaskListId());
                assign.setParentId(dbOrders.getParentId());

                Parent parent = parentMapper.selectById(dbOrders.getParentId());
                assign.setParentName(parent != null ? parent.getName() : "");

                TaskList taskList = taskListMapper.selectById(detail.getTaskListId());
                if (taskList != null) {
                    assign.setAssignedWorkload(taskList.getWorkloadHours());
                    if (taskList.getSkillId() != null) {
                        Skill skill = skillMapper.selectById(taskList.getSkillId());
                        assign.setSkillName(skill != null ? skill.getName() : "");
                    }
                }

                taskAssignMapper.insert(assign);
            }
        }

        ordersMapper.updateById(dbOrders);
    }

    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    public void updateById(Orders orders) {
        ordersMapper.updateById(orders);
    }

    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);

        for (Orders o : list) {
            List<OrderDetail> orderDetailList = orderDetailMapper.selectByOrderId(o.getId());
            for (OrderDetail detail : orderDetailList) {
                if (detail.getTaskListId() != null) {
                    TaskList taskList = taskListMapper.selectById(detail.getTaskListId());
                    if (taskList != null) {
                        detail.setTaskListContent(taskList.getContent());
                        detail.setWorkloadHours(taskList.getWorkloadHours());
                        if (taskList.getSkillId() != null) {
                            Skill skill = skillMapper.selectById(taskList.getSkillId());
                            detail.setSkillName(skill != null ? skill.getName() : "");
                        }
                    }
                }

                // 修改：从 submit 表查询提交状态（订单提交）
                Submit submit = orderDetailMapper.selectLatestSubmit(o.getId(), detail.getTaskId());
                if (submit != null) {
                    detail.setSubmitStatus(submit.getStatus());
                }
            }
            o.setOrderDetailList(orderDetailList);
        }
        return PageInfo.of(list);
    }
}