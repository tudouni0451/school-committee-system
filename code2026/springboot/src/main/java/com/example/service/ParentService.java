package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Classroom;
import com.example.entity.Parent;
import com.example.entity.Teacher;
import com.example.exception.CustomException;
import com.example.mapper.ClassroomMapper;
import com.example.mapper.ParentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// 家长业务处理
@Service
public class ParentService {

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    @Resource
    private ClassroomMapper classroomMapper;

    /**
     * 根据家委ID分页查询家长成员
     */
    public PageInfo<Parent> selectByCommitteeId(Integer committeeId, String parentName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Parent> list = parentMapper.selectByCommitteeId(committeeId, parentName);
        return PageInfo.of(list);
    }

    /**
     * 分页查询
     * @param parent
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageInfo<Parent> selectPage(Parent parent, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Parent> list;
        //如果传了班级ID列表，按多个班级查询
        if (parent != null && parent.getClassroomIds() != null && !parent.getClassroomIds().isEmpty()) {
            list = parentMapper.selectByClassroomIds(parent.getClassroomIds(), parent.getName());
        }
        //如果传了单个班级ID，按单个班级查询
        else if (parent != null && parent.getClassroomId() != null) {
            list = parentMapper.selectAll(parent.getName(), parent.getClassroomId());
        }
        //否则查所有（管理员查看全部）
        else {
            list = parentMapper.selectAll(parent.getName(), null);
        }

        return PageInfo.of(list);
    }

    /**
     * 更新状态
     * @param id
     * @param status
     */
    public void updateStatus(Integer id, String status) {
        Parent parent = new Parent();
        parent.setId(id);
        parent.setStatus(status);
        parentMapper.updateStatus(parent);
    }

    /**
     * 根据ID删除家长
     * @param id
     */
    public void deleteById(Integer id) {
        parentMapper.deleteById(id);
    }

    /**
     * 新增家长
     * @param parent
     */
    public void add(Parent parent) {
        String username = parent.getUsername();
        Parent dbParent = parentMapper.selectByUsername(username);
        if (dbParent != null) {
            throw new CustomException("新增失败 账号重复！");
        }
        // 邀请码逻辑：通过邀请码自动关联班级
        if (StrUtil.isNotBlank(parent.getInviteCode())) {
            Classroom classroom = classroomMapper.selectByInviteCode(parent.getInviteCode());
            if (classroom == null) {
                throw new CustomException("邀请码无效");
            }
            parent.setClassroomId(classroom.getId());
        }

        if (StrUtil.isBlank(parent.getPassword())) {
            parent.setPassword("123456");
        }
        if (StrUtil.isBlank(parent.getName())) {
            parent.setName((parent.getUsername()));
        }
        parent.setRole("家长");
        parent.setPassword(passwordEncoder.encode(parent.getPassword()));
        if (StrUtil.isBlank(parent.getStatus())) {
            parent.setStatus("启用");
        }
        parentMapper.insert(parent);
    }

    /**
     * 更新
     * @param parent
     */
    public void update(Parent parent) {
        //判断parent对象中的avatar是否为null或空字符串
        if (parent.getAvatar() == null || parent.getAvatar().trim().isEmpty()) {
            Parent old = parentMapper.selectById(parent.getId());
            //如果旧数据存在且旧头像不为空，就把旧头像的值重新设置到parent对象中。
            if (old != null && old.getAvatar() != null) {
                parent.setAvatar(old.getAvatar());
            }
        }
        parentMapper.updateSelective(parent);
    }

    /**
     * 登录
     * @param account
     * @return
     */
    public Account login(Account account) {
        // 根据用户名查询家长
        Parent dbParent = parentMapper.selectByUsername(account.getUsername());
        // 检查用户是否存在
        if (ObjectUtil.isNull(dbParent)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbParent.getPassword())) {
            throw new CustomException("账号或密码错误");
        }
        // 登陆成功 返回用户信息
        return dbParent;
    }

    //从数据库查询到这个用户
    public Parent selectById(Integer id) {
        return  parentMapper.selectById(id);
    }

    //修改密码
    public void updatePassword(Account account) {
        //根据用户名查询家长
        Parent dbParent = parentMapper.selectByUsername(account.getUsername());
        //检查用户是否存在
        if (ObjectUtil.isNull(dbParent)) {
            //抛出用户不存在的异常
            throw new CustomException("用户不存在");
        }
        //验证原密码是否正确
        if (!passwordEncoder.matches(account.getPassword(), dbParent.getPassword())) {
            throw new CustomException("原密码错误");
        }
        //设置新密码
        dbParent.setPassword(passwordEncoder.encode(account.getNewPassword()));
        //更新到数据库
        parentMapper.updateById(dbParent);
    }
}
