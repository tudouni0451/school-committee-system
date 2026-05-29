package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Classroom;
import com.example.entity.Teacher;
import com.example.exception.CustomException;
import com.example.mapper.ClassroomMapper;
import com.example.mapper.TeacherMapper;
import com.example.mapper.TeacherClassroomMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeacherService {
    @Resource
    private TeacherMapper teacherMapper;

    @Resource
    private TeacherClassroomMapper teacherClassroomMapper;

    @Resource
    private ClassroomMapper classroomMapper;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    //分页查询
    public PageInfo<Teacher> selectPage(Integer pageNum, Integer pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Teacher> list = teacherMapper.selectAll(name);
        //为每个教师查询负责的班级ID列表
        for (Teacher teacher : list) {
            List<Integer> classroomIds = teacherClassroomMapper.selectClassroomIdsByTeacherId(teacher.getId());
            //查询该教师负责的班级ID列表，存入teacher.classroomIds
            teacher.setClassroomIds(classroomIds);
            List<Classroom> classroomList = teacherClassroomMapper.selectClassroomsByTeacherId(teacher.getId());
            //查询班级详情对象列表，存入teacher.classroomList
            teacher.setClassroomList(classroomList);
        }
        return PageInfo.of(list);
    }

    //合并后的add方法
    @Transactional
    public void add(Teacher teacher) {
        //1.检查用户名是否重复
        String username = teacher.getUsername();
        Teacher dbTeacher = teacherMapper.selectByUsername(username);
        if (dbTeacher != null) {
            throw new CustomException("新增失败 账号重复！");
        }
        //2.设置默认值
        if (StrUtil.isBlank(teacher.getPassword())) {
            teacher.setPassword("123456");
        }
        if (StrUtil.isBlank(teacher.getName())) {
            teacher.setName(teacher.getUsername());
        }
        teacher.setRole("教师");
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        if (StrUtil.isBlank(teacher.getStatus())) {
            teacher.setStatus("启用");
        }
        teacherMapper.insert(teacher);
        //如果有班级ID，插入关联
        if (teacher.getClassroomIds() != null && !teacher.getClassroomIds().isEmpty()) {
            teacherClassroomMapper.batchInsert(teacher.getId(), teacher.getClassroomIds());
        }
    }

    /**
     * 删除教师记录，同时删除该教师在teacher_classroom表中的所有关联记录。
     * @param id
     */
    public void deleteById(Integer id) {
        //先删除教师和班级的关联
        teacherClassroomMapper.deleteByTeacherId(id);
        //再删除教师本身
        teacherMapper.deleteById(id);
    }

    /**
     * 更新 先清空再插入新的班级关联
     * @param teacher
     */
    @Transactional
    public void update(Teacher teacher) {
        //1.如果只传了部分字段，需要先查出原有数据
        Teacher existingTeacher = teacherMapper.selectById(teacher.getId());
        //2.合并数据：只把有值的字段更新，没有的保留原值
        if (teacher.getUsername() != null) {
            existingTeacher.setUsername(teacher.getUsername());
        }
        if (teacher.getPassword() != null) {
            existingTeacher.setPassword(teacher.getPassword());
        }
        if (teacher.getName() != null) {
            existingTeacher.setName(teacher.getName());
        }
        if (teacher.getAvatar() != null) {
            existingTeacher.setAvatar(teacher.getAvatar());
        }
        if (teacher.getRole() != null) {
            existingTeacher.setRole(teacher.getRole());
        }
        if (teacher.getPhone() != null) {
            existingTeacher.setPhone(teacher.getPhone());
        }
        //status 单独处理，允许更新为null吗？一般不会
        if (teacher.getStatus() != null) {
            existingTeacher.setStatus(teacher.getStatus());
        }
        if (teacher.getClassroomIds() != null) {
            existingTeacher.setClassroomIds(teacher.getClassroomIds());
        }
        //3.更新教师信息
        teacherMapper.updateById(existingTeacher);
        //4.处理班级关联
        teacherClassroomMapper.deleteByTeacherId(teacher.getId());
        if (teacher.getClassroomIds() != null && !teacher.getClassroomIds().isEmpty()) {
            teacherClassroomMapper.batchInsert(teacher.getId(), teacher.getClassroomIds());
        }
    }

    /**
     * 教师登录验证
     * @param account
     * @return
     */
    public Account login(Account account) {
        //调用TeacherMapper.selectByUsername，执行SQL
        Teacher dbTeacher = teacherMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbTeacher)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbTeacher.getPassword())) {
            throw new CustomException("账号或密码错误");
        }
        //登录成功后，额外查出该教师负责的班级ID列表
        List<Integer> classroomIds = teacherClassroomMapper.selectClassroomIdsByTeacherId(dbTeacher.getId());
        dbTeacher.setClassroomIds(classroomIds);

        return dbTeacher;
    }

    /**
     * selectById（带班级ID）
     * @param id
     * @return
     */
    public Teacher selectById(Integer id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher != null) {
            List<Integer> classroomIds = teacherClassroomMapper.selectClassroomIdsByTeacherId(id);
            teacher.setClassroomIds(classroomIds);

            List<Classroom> classroomList = teacherClassroomMapper.selectClassroomsByTeacherId(id);
            teacher.setClassroomList(classroomList);
        }
        return teacher;
    }

    /**
     * 修改密码
     * @param account
     */
    public void updatePassword(Account account) {
        Teacher dbTeacher = teacherMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbTeacher)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbTeacher.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbTeacher.setPassword(passwordEncoder.encode(account.getNewPassword()));
        teacherMapper.updateById(dbTeacher);
    }

    public List<Teacher> selectAll(Teacher teacher) {
        return teacherMapper.selectAll(teacher);
    }

    /**
     * 检查班级是否属于教师
     * 教师只能操作自己班级的数据
     * @param teacherId
     * @param classroomId
     * @return
     */
    public boolean checkClassroomBelongToTeacher(Integer teacherId, Integer classroomId) {
        // 查询教师负责的班级ID列表
        List<Integer> classroomIds = teacherClassroomMapper.selectClassroomIdsByTeacherId(teacherId);
        return classroomIds != null && classroomIds.contains(classroomId);
    }

    /**
     * 查询教师负责的、且没有家委的班级
     * @param teacherId 教师ID
     * @param currentCommitteeId 当前编辑的家委ID（为null时表示新增）
     */
    public List<Classroom> selectAvailableClassrooms(Integer teacherId, Integer currentCommitteeId) {
        //1.查询教师负责的所有班级ID
        List<Integer> classroomIds = teacherClassroomMapper.selectClassroomIdsByTeacherId(teacherId);
        if (classroomIds == null || classroomIds.isEmpty()) {
            return new ArrayList<>();
        }
        //2.查询这些班级中哪些还没有家委
        return classroomMapper.selectAvailableByClassroomIds(classroomIds, currentCommitteeId);
    }
}