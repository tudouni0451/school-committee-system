package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.entity.Account;
import com.example.entity.Classroom;
import com.example.exception.CustomException;
import com.example.mapper.ClassroomMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassroomService {

    @Resource
    private ClassroomMapper classroomMapper;

    public void add(Classroom classroom) {
        Classroom existing = classroomMapper.selectByGradeAndRoom(classroom.getGrade(), classroom.getRoom());
        if (existing != null) {
            throw new CustomException("该班级已存在，不能重复添加");
        }
        classroom.setInviteCode(generateInviteCode());
        classroomMapper.insert(classroom);
    }

    // 删除班级方法
    public void deleteById(Integer id) {
        // 调用Mapper的deleteById方法，删除指定id的班级
        classroomMapper.deleteById(id);
    }

    // 修改班级方法：移除了重复检查（适配升级场景）
    public void updateById(Classroom classroom) {
        // 直接更新，不检查重复（因为升级时需要覆盖现有班级）
        classroomMapper.updateById(classroom);
    }

    // 根据ID查询班级方法
    public Classroom selectById(Integer id) {
        return classroomMapper.selectById(id);
    }

    // 查询所有班级方法（带条件）
    public List<Classroom> selectAll(Classroom classroom) {
        return classroomMapper.selectAll(classroom);
    }

    // 分页查询班级方法
    public PageInfo<Classroom> selectPage(Classroom classroom, Integer pageNum, Integer pageSize) {
        // 开启分页：PageHelper是MyBatis的分页插件，这行代码会让下一次查询自动分页
        PageHelper.startPage(pageNum, pageSize);
        // 调用Mapper的selectAll方法（此时会自动分页）
        List<Classroom> list = classroomMapper.selectAll(classroom);
        // 把查询结果包装成PageInfo（包含总条数、页码、每页条数等）
        return PageInfo.of(list);
    }

    /**
     * 查询没有家委的班级
     */
    public List<Classroom> selectWithoutCommittee() {
        return classroomMapper.selectWithoutCommittee();
    }

    /**
     * 查询可用于教师下拉框的班级（未被关联的，暂时没用到）
     */
    public List<Classroom> selectAvailableForTeacher() {
        return classroomMapper.selectAvailableForTeacher();
    }

    public Classroom selectByInviteCode(String inviteCode) {
        return classroomMapper.selectByInviteCode(inviteCode);
    }

    private String generateInviteCode() {
        String code;
        do {
            code = RandomUtil.randomString("ABCDEFGHJKLMNPQRSTUVWXYZ23456789", 6);
        } while (classroomMapper.selectByInviteCode(code) != null);
        return code;
    }
}