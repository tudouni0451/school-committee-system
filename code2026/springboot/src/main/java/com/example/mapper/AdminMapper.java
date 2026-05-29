package com.example.mapper;

import com.example.entity.Admin;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// admin相关数据接口
// 注解方式 直接用@Select注解写SQL 不需要XML
// 定义操作数据库的方法（如insert/deleteById）
// XML文件里写具体的SQL语句，和接口方法一一对应
//Mapper是接口，本身不写SQL，SQL都在XML映射文件里——MyBatis 会把接口方法和XML里的SQL绑定，调用接口方法就等于执行对应的SQL。
public interface AdminMapper {

    // 新增
    int insert(Admin admin);

    // 删除
    int deleteById(Integer id);

    // 修改
    int updateById(Admin admin);

    // 根据ID查询
    Admin selectById(Integer id);

    // 查询所有
    List<Admin> selectAll(Admin admin);

    // 注解方式写SQL：根据用户名查询（不用XML）
    @Select("select * from `admin` where username = #{username}") // 反引号避免冲突
    Admin selectByUsername(String username);

}