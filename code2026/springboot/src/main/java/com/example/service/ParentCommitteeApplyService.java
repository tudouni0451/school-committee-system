package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Committee;
import com.example.entity.Parent;
import com.example.entity.ParentCommitteeApply;
import com.example.exception.CustomException;
import com.example.mapper.CommitteeMapper;
import com.example.mapper.ParentCommitteeApplyMapper;
import com.example.mapper.ParentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class ParentCommitteeApplyService {

    @Resource
    private ParentCommitteeApplyMapper applyMapper;

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private CommitteeMapper committeeMapper;  // 添加这行

    /**
     * 获取教师负责的所有家委列表
     */
    public List<Committee> getCommitteeListByTeacherId(Integer teacherId) {
        return applyMapper.selectCommitteeListByTeacherId(teacherId);
    }

    /**
     * 获取待审核的退出申请
     */
    public List<ParentCommitteeApply> selectExitApplys(Integer committeeId, String status) {
        return applyMapper.selectExitApplys(committeeId, status);
    }

    /**
     * 获取家委名称
     */
    private String getCommitteeName(Integer committeeId) {
        Committee committee = committeeMapper.selectById(committeeId);
        return committee != null ? committee.getName() : "";
    }

    /**
     * 移出成员
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void removeMember(Integer parentId, Integer committeeId, String reason) {
        // 1. 参数校验（原有逻辑保留）
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }
        if (committeeId == null || committeeId <= 0) {
            throw new CustomException("家委ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(reason)) {
            throw new CustomException("移出理由不能为空");
        }

        // 2. 查询家长（原有逻辑保留）
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            throw new CustomException("家长不存在");
        }

        // 3. 查询家委（原有逻辑保留）
        Committee committee = committeeMapper.selectById(committeeId);
        if (committee == null) {
            throw new CustomException("家委不存在");
        }

        // 4. 获取当前时间+创建退出申请记录（原有逻辑保留）
        String now = DateUtil.now();
        ParentCommitteeApply apply = new ParentCommitteeApply();
        apply.setType("退出");
        apply.setParentId(parentId);
        apply.setParentName(parent.getName());
        apply.setCommitteeId(committeeId);
        apply.setCommitteeName(committee.getName());
        apply.setReason(reason);
        apply.setStatus("已移出");
        apply.setApplyTime(now);
        apply.setReplyTime(now);
        apply.setReplyReason("教师手动移出");
        applyMapper.insert(apply);

        // ======================== 核心修改部分 ========================
        // 5. 清空家长的家委信息（替换为 clearCommitteeInfo 方法）
        // 移除原有：parent.setXXX() + updateSelective 的逻辑
        int parentUpdateCount = parentMapper.clearCommitteeInfo(parentId);
        if (parentUpdateCount <= 0) {
            throw new CustomException("家长家委信息更新失败");
        }
        // =============================================================
    }

    /**
     * 教师同意家长退出家委（重点优化方法）
     */
    @Transactional(rollbackFor = Exception.class)
    public void approveExit(Integer applyId, String replyReason) {
        // 1. 参数校验（原有逻辑保留）
        if (applyId == null || applyId <= 0) {
            throw new CustomException("申请ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(replyReason)) {
            throw new CustomException("审核理由不能为空");
        }

        // 2. 查询退出申请（原有逻辑保留）
        ParentCommitteeApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new CustomException("退出申请不存在");
        }
        if (!"退出".equals(apply.getType())) {
            throw new CustomException("当前申请非退出申请，无法同意退出");
        }
        if (!"待审核".equals(apply.getStatus())) {
            throw new CustomException("该申请已处理（当前状态：" + apply.getStatus() + "），请勿重复操作");
        }

        // 3. 更新申请状态（原有逻辑保留）
        apply.setStatus("已通过");
        apply.setReplyTime(DateUtil.now());
        apply.setReplyReason(replyReason);
        int applyUpdateCount = applyMapper.updateById(apply);
        if (applyUpdateCount <= 0) {
            throw new CustomException("退出申请状态更新失败");
        }

        // 4. 获取家长ID（原有逻辑保留）
        Integer parentId = apply.getParentId();
        if (parentId == null || parentId <= 0) {
            throw new CustomException("申请关联的家长ID无效");
        }

        // ======================== 核心修改部分 ========================
        // 5. 清空家长的家委信息（替换为 clearCommitteeInfo 方法）
        // 移除原有：查询parent + parent.setXXX() + updateSelective 的逻辑
        int parentUpdateCount = parentMapper.clearCommitteeInfo(parentId);
        if (parentUpdateCount <= 0) {
            throw new CustomException("家长家委信息更新失败");
        }
    }

    /**
     * 拒绝退出申请
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void rejectExit(Integer applyId, String replyReason) {
        // 新增：参数校验
        if (applyId == null || applyId <= 0) {
            throw new CustomException("申请ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(replyReason)) {
            throw new CustomException("拒绝理由不能为空");
        }

        ParentCommitteeApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new CustomException("申请不存在");
        }

        // 新增：校验申请状态，避免重复处理
        if (!"待审核".equals(apply.getStatus())) {
            throw new CustomException("该申请已处理（当前状态：" + apply.getStatus() + "），请勿重复操作");
        }

        apply.setStatus("已拒绝");
        apply.setReplyTime(DateUtil.now());
        apply.setReplyReason(replyReason);
        // 新增：校验更新结果
        int applyUpdateCount = applyMapper.updateById(apply);
        if (applyUpdateCount <= 0) {
            throw new CustomException("退出申请状态更新失败");
        }

        // 拒绝退出，家长的家委信息保持不变
    }

    /**
     * 家长申请加入家委
     */
    @Transactional(rollbackFor = Exception.class)
    public void apply(Integer parentId, Integer committeeId, String committeeName) {
        // 原有参数校验保留
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }
        if (committeeId == null || committeeId <= 0) {
            throw new CustomException("家委ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(committeeName)) {
            throw new CustomException("家委名称不能为空");
        }

        // 原有查询家长保留
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            throw new CustomException("家长不存在");
        }

        // ======== 核心校验（无任何QueryWrapper，极简） ========
        // 1. 判断是否已是家委成员
        if (parent.getCommitteeId() != null && "已通过".equals(parent.getCommitteeStatus())) {
            throw new CustomException("你已经加入了家委 不能重复申请");
        }

        // 2. 判断是否有正在审核的加入申请（调用新增的Mapper方法）
        long applyingCount = applyMapper.countJoiningApplying(parentId);
        if (applyingCount > 0) {
            throw new CustomException("你已有正在审核的加入申请，请勿重复提交");
        }
        // =====================================================

        // 原有创建申请、插入逻辑保留
        ParentCommitteeApply apply = new ParentCommitteeApply();
        apply.setType("加入");
        apply.setParentId(parentId);
        apply.setParentName(parent.getName());
        apply.setCommitteeId(committeeId);
        apply.setCommitteeName(committeeName);
        apply.setStatus("待审核");
        apply.setApplyTime(DateUtil.now());

        int insertCount = applyMapper.insert(apply);
        if (insertCount <= 0) {
            throw new CustomException("申请提交失败，请重试");
        }
    }

    /**
     * 教师审核申请
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void review(Integer applyId, String status, String reason) {
        // 新增：参数校验
        if (applyId == null || applyId <= 0) {
            throw new CustomException("申请ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(status)) {
            throw new CustomException("审核状态不能为空");
        }
        if (!"已通过".equals(status) && !"已拒绝".equals(status)) {
            throw new CustomException("审核状态只能是“已通过”或“已拒绝”");
        }
        if (!StringUtils.hasText(reason)) {
            throw new CustomException("审核理由不能为空");
        }

        ParentCommitteeApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new CustomException("申请记录不存在");
        }

        if (!"待审核".equals(apply.getStatus())) {
            throw new CustomException("该申请已审核过了（当前状态：" + apply.getStatus() + "）");
        }

        apply.setStatus(status);
        apply.setReplyTime(DateUtil.now());
        apply.setReplyReason(reason);
        // 新增：校验更新结果
        int applyUpdateCount = applyMapper.updateById(apply);
        if (applyUpdateCount <= 0) {
            throw new CustomException("申请审核状态更新失败");
        }

        // 如果审核通过，更新家长表的家委信息
        // 以review方法为例，完整正确的审核通过逻辑：
        if ("已通过".equals(status)) {
            Parent parent = new Parent();
            parent.setId(apply.getParentId());          // 只设置要更新的字段
            parent.setCommitteeId(apply.getCommitteeId());
            parent.setCommitteeStatus("已通过");
            parent.setApplyTime(apply.getApplyTime());

            // 核心修复：使用正确的更新方法
            int parentUpdateCount = parentMapper.updateSelective(parent);
            if (parentUpdateCount <= 0) {
                throw new CustomException("家长家委信息更新失败");
            }
        }
    }

    /**
     * 获取家长的申请记录
     */
    public List<ParentCommitteeApply> getRecords(Integer parentId) {
        // 新增：参数校验
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }

        ParentCommitteeApply condition = new ParentCommitteeApply();
        condition.setParentId(parentId);
        return applyMapper.selectAll(condition);
    }

    /**
     * 查询家长的当前申请状态
     */
    public ParentCommitteeApply getCurrentApply(Integer parentId) {
        // 新增：参数校验
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }

        return applyMapper.selectLatestByParentId(parentId);
    }

    /**
     * 分页查询家长的申请记录
     */
    public PageInfo<ParentCommitteeApply> selectPage(Integer parentId, Integer pageNum, Integer pageSize) {
        // 新增：参数校验
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1; // 默认第一页
        }
        if (pageSize == null || pageSize <= 0 || pageSize > 100) {
            pageSize = 10; // 默认10条，最大100条
        }

        PageHelper.startPage(pageNum, pageSize);
        ParentCommitteeApply condition = new ParentCommitteeApply();
        condition.setParentId(parentId);
        List<ParentCommitteeApply> list = applyMapper.selectAll(condition);
        return PageInfo.of(list);
    }

    /**
     * 教师端查询家委的申请列表
     */
    public PageInfo<ParentCommitteeApply> selectByCommitteeId(Integer committeeId, String status,
                                                              Integer pageNum, Integer pageSize) {
        // 新增：参数校验
        if (committeeId == null || committeeId <= 0) {
            throw new CustomException("家委ID不能为空且必须为正整数");
        }
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0 || pageSize > 100) {
            pageSize = 10;
        }

        PageHelper.startPage(pageNum, pageSize);
        List<ParentCommitteeApply> list = applyMapper.selectByCommitteeId(committeeId, status);
        return PageInfo.of(list);
    }

    /**
     * 教师端分页查询
     */
    public PageInfo<ParentCommitteeApply> selectByTeacherId(Integer teacherId, String status,
                                                            String parentName,
                                                            Integer pageNum, Integer pageSize) {
        // 新增：参数校验
        if (teacherId == null || teacherId <= 0) {
            throw new CustomException("教师ID不能为空且必须为正整数");
        }
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0 || pageSize > 100) {
            pageSize = 10;
        }

        PageHelper.startPage(pageNum, pageSize);
        List<ParentCommitteeApply> list = applyMapper.selectByTeacherId(teacherId, status, parentName);
        return PageInfo.of(list);
    }

    /**
     * 通过申请
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void approve(Integer applyId, String replyReason) {
        // 新增：参数校验
        if (applyId == null || applyId <= 0) {
            throw new CustomException("申请ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(replyReason)) {
            throw new CustomException("通过理由不能为空");
        }

        ParentCommitteeApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new CustomException("申请不存在");
        }

        // 新增：校验申请状态
        if (!"待审核".equals(apply.getStatus())) {
            throw new CustomException("该申请已处理（当前状态：" + apply.getStatus() + "），请勿重复操作");
        }

        apply.setStatus("已通过");
        apply.setReplyTime(DateUtil.now());
        apply.setReplyReason(replyReason);
        // 新增：校验更新结果
        int applyUpdateCount = applyMapper.updateById(apply);
        if (applyUpdateCount <= 0) {
            throw new CustomException("申请状态更新失败");
        }

        // 只更新家长表的家委相关字段，不要全量更新
        Parent parent = parentMapper.selectById(apply.getParentId());
        if (parent == null) {
            throw new CustomException("家长不存在");
        }

        // 新增：清空原有家委信息（防呆，避免一个家长加入多个家委）
        parent.setCommitteeId(null);
        parent.setCommitteeStatus(null);
        parent.setApplyTime(null);

        // 再设置新的家委信息
        parent.setCommitteeId(apply.getCommitteeId());
        parent.setCommitteeStatus("已通过");
        parent.setApplyTime(apply.getApplyTime());

        // 新增：校验更新结果
        int parentUpdateCount = parentMapper.updateSelective(parent);
        if (parentUpdateCount <= 0) {
            throw new CustomException("家长家委信息更新失败");
        }
    }

    /**
     * 拒绝申请
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void reject(Integer applyId, String replyReason) {
        // 新增：参数校验
        if (applyId == null || applyId <= 0) {
            throw new CustomException("申请ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(replyReason)) {
            throw new CustomException("拒绝理由不能为空");
        }

        ParentCommitteeApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new CustomException("申请不存在");
        }

        // 新增：校验申请状态
        if (!"待审核".equals(apply.getStatus())) {
            throw new CustomException("该申请已处理（当前状态：" + apply.getStatus() + "），请勿重复操作");
        }

        apply.setStatus("已拒绝");
        apply.setReplyTime(DateUtil.now());
        apply.setReplyReason(replyReason);
        // 新增：校验更新结果
        int applyUpdateCount = applyMapper.updateById(apply);
        if (applyUpdateCount <= 0) {
            throw new CustomException("申请状态更新失败");
        }
    }

    /**
     * 家长申请退出家委
     */
    @Transactional(rollbackFor = Exception.class) // 优化：指定所有异常回滚
    public void applyExit(Integer parentId, Integer committeeId, String committeeName, String reason) {
        // 新增：参数校验
        if (parentId == null || parentId <= 0) {
            throw new CustomException("家长ID不能为空且必须为正整数");
        }
        if (committeeId == null || committeeId <= 0) {
            throw new CustomException("家委ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(committeeName)) {
            throw new CustomException("家委名称不能为空");
        }
        if (!StringUtils.hasText(reason)) {
            throw new CustomException("退出理由不能为空");
        }

        // 1. 查询家长信息
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            throw new CustomException("家长不存在");
        }

        // 2. 检查家长是否在家委中
        if (parent.getCommitteeId() == null || !parent.getCommitteeId().equals(committeeId)) {
            throw new CustomException("您当前不在该家委中，无法申请退出");
        }

        // 3. 检查是否已有待审核的退出申请
        ParentCommitteeApply latest = applyMapper.selectLatestByParentId(parentId);
        if (latest != null && "待审核".equals(latest.getStatus()) && "退出".equals(latest.getType())) {
            throw new CustomException("您已有待审核的退出申请，请等待审核");
        }

        // 4. 创建退出申请
        ParentCommitteeApply apply = new ParentCommitteeApply();
        apply.setType("退出");
        apply.setParentId(parentId);
        apply.setParentName(parent.getName());
        apply.setCommitteeId(committeeId);
        apply.setCommitteeName(committeeName);
        apply.setReason(reason);
        apply.setStatus("待审核");
        apply.setApplyTime(DateUtil.now());

        // 新增：校验插入结果
        int insertCount = applyMapper.insert(apply);
        if (insertCount <= 0) {
            throw new CustomException("退出申请提交失败，请重试");
        }
    }
}