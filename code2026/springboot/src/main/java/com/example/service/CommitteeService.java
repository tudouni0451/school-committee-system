package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Committee;
import com.example.exception.CustomException;
import com.example.mapper.CommitteeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service // 业务层注解
public class CommitteeService {

    @Resource
    private CommitteeMapper committeeMapper;

    // 根据教师ID查询家委（权限）
    public PageInfo<Committee> selectPageByTeacherId(Integer teacherId, String name, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Committee> list = committeeMapper.selectByTeacherId(teacherId, name);
        return PageInfo.of(list);
    }

    /**
     * 新增家委 一个班级只能有一个家委
     * @param committee
     */
    @Transactional
    public void add(Committee committee) {
        //1.先根据 classroomId 查询是否已有家委，有则抛出异常
        Committee exist = committeeMapper.selectSingleByClassroomId(committee.getClassroomId());
        if (exist != null) {
            throw new CustomException("该班级已存在家委，不能重复创建");
        }
        //2.自动设置当前时间作为createTime
        committee.setCreateTime(DateUtil.now());
        //3.插入
        committeeMapper.insert(committee);
    }

    /**
     * 删除家委
     * @param id
     */
    @Transactional
    public void deleteById(Integer id) {
        committeeMapper.deleteById(id);
    }

    /**
     * 更新家委
     * @param committee
     */
    @Transactional
    public void updateById(Committee committee) {
        committeeMapper.updateById(committee);
    }

    public Committee selectById(Integer id) {
        return committeeMapper.selectById(id);
    }

    public List<Committee> selectAll(Committee committee) {
        return committeeMapper.selectAll(committee);
    }

    /**
     * 分页查询
     * selectAll 支持按 name（家委名称）和 classroomId
     * @param committee
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageInfo<Committee> selectPage(Committee committee, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Committee> list = committeeMapper.selectAll(committee);
        return PageInfo.of(list);
    }

    /**
     * 单个查询
     * 用于校验是否已存在家委
     * @param classroomId
     * @return
     */
    public Committee selectSingleByClassroomId(Integer classroomId) {
        return committeeMapper.selectSingleByClassroomId(classroomId);
    }

    /**
     * 列表查询
     * 返回某个班级的所有家委
     * @param classroomId
     * @return
     */
    public List<Committee> selectListByClassroomId(Integer classroomId) {
        return committeeMapper.selectListByClassroomId(classroomId);
    }

    /**
     * 根据教师 ID 查询
     * 用于教师端展示其负责班级的家委列表
     * @param teacherId
     * @return
     */
    public List<Committee> selectByTeacherId(Integer teacherId) {
        return committeeMapper.selectListByTeacherId(teacherId);
    }
}