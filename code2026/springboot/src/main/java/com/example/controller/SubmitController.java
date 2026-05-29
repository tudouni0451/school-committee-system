package com.example.controller;

import com.example.common.Result;
import com.example.entity.OrderDetail;
import com.example.entity.Submit;
import com.example.entity.TaskAssign;
import com.example.mapper.OrderDetailMapper;
import com.example.mapper.TaskAssignMapper;
import com.example.service.SubmitService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//收藏操作接口

@RestController
@RequestMapping("/submit")
public class SubmitController {

    @Resource
    private SubmitService submitService;
    @Resource
    private OrderDetailMapper orderDetailMapper;
    @Resource
    private TaskAssignMapper taskAssignMapper;


    //新增
    @PostMapping("/add")
    public Result add(@RequestBody Submit submit) {
        // 自动补充 task_assign_id
        if (submit.getTaskAssignId() == null && submit.getOrderId() != null && submit.getTaskId() != null) {
            // 通过 order_detail 获取 task_list_id，再通过 task_assign 获取分配ID
            OrderDetail detail = orderDetailMapper.selectByOrderIdAndTaskId(submit.getOrderId(), submit.getTaskId());
            if (detail != null && detail.getTaskListId() != null) {
                TaskAssign assign = taskAssignMapper.selectByTaskListIdAndParentId(detail.getTaskListId(), submit.getParentId());
                if (assign != null) {
                    submit.setTaskAssignId(assign.getId());
                }
            }
        }
        submitService.add(submit);
        return Result.success();
    }

    //删除
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        submitService.deleteById(id);
        return Result.success();
    }

    //修改
    @PutMapping("/update")
    public Result updateById(@RequestBody Submit submit) {
        submitService.updateById(submit);
        return Result.success();
    }

    //根据ID查询
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Submit submit = submitService.selectById(id);
        return Result.success(submit);
    }

    //查询所有
    @GetMapping("/selectAll")
    public Result selectAll(Submit submit) {
        List<Submit> list = submitService.selectAll(submit);
        return Result.success(list);
    }

    //分页查询
    @GetMapping("/selectPage")
    public Result selectPage(Submit submit,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Submit> page = submitService.selectPage(submit, pageNum, pageSize);
        return Result.success(page);
    }

}