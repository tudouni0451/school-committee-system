package com.example.controller;

import com.example.common.Result;
import com.example.entity.Admin;
import com.example.service.AdminService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//管理员模块接口控制层

//所有方法返回JSON是一种轻量级的数据交换格式。用于前后端之间的数据传输、存储和交换数据。
//控制器注解：声明这是一个REST风格的控制器，所有方法返回JSON而非页面
@RestController
//路径映射：所有接口的URL都以/admin开头
@RequestMapping("/admin")
public class AdminController {

    //依赖注入：把AdminService对象“自动放入”当前控制器，无需手动new
    @Resource
    private AdminService adminService;

    //新增
    @PostMapping("/add") //处理POST类型的/admin/add请求
    public Result add(@RequestBody Admin admin) { //把前端传的JSON转成Admin对象
        adminService.add(admin);
        return Result.success();
    }

    //删除
    @DeleteMapping("/delete/{id}") //处理Delete请求 路径变量{id}
    public Result deleteById(@PathVariable Integer id) { //从URL路径中取出id
        adminService.deleteById(id); //根据ID删除数据库中的管理员
        return Result.success();
    }

    //修改
    @PutMapping("/update") //处理PUT请求
    public Result updateById(@RequestBody Admin admin) { //接收修改后的管理员信息
        adminService.updateById(admin); //根据Admin对象中的ID更新其他信息
        return Result.success();
    }

    //根据ID查询
    @GetMapping("/selectById/{id}") //GET请求
    public Result selectById(@PathVariable Integer id) {
        Admin admin = adminService.selectById(id); //查数据库中ID
        return Result.success(admin); //把查到的管理员信息返回给前端
    }

    //查询所有
    @GetMapping("/selectAll") // GET请求 /admin/selectAll
    public Result selectAll(Admin admin) {
        List<Admin> list = adminService.selectAll(admin); //查所有符合条件的管理员
        return Result.success(list);
    }

    //分页查询
    @GetMapping("/selectPage")
    public Result selectPage(Admin admin, //查询条件
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Admin> page = adminService.selectPage(admin, pageNum, pageSize);
        return Result.success(page);
    }

}