package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Cart;
import com.example.mapper.CartMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

// 购物车/任务单业务处理
@Service
public class CartService {

    @Resource
    private CartMapper cartMapper;

    // 新增
    public void add(Cart cart) {
        cartMapper.insert(cart);
    }

    // 删除
    public void deleteById(Integer id) {
        cartMapper.deleteById(id);
    }

    // 修改
    public void updateById(Cart cart) {
        cartMapper.updateById(cart);
    }

    // 根据ID查询
    public Cart selectById(Integer id) {
        return cartMapper.selectById(id);
    }

    // 查询所有
    public List<Cart> selectAll(Cart cart) {
        return cartMapper.selectAll(cart);
    }

    // 分页查询
    public PageInfo<Cart> selectPage(Cart cart, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Cart> list = cartMapper.selectAll(cart);
        return PageInfo.of(list);
    }
}