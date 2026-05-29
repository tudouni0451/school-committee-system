<template>
  <div>
    <!-- 家委切换卡片 -->
    <div class="card" style="margin-bottom: 5px; display: flex; align-items: center;">
      <div style="margin-right: 15px; font-weight: bold;">选择家委：</div>
      <el-select v-model="data.currentCommitteeId" placeholder="请选择家委" style="width: 300px" @change="handleCommitteeChange">
        <el-option
            v-for="item in data.committeeList"
            :key="item.id"
            :label="item.name + ' (' + item.classroomName + ')'"
            :value="item.id">
        </el-option>
      </el-select>
    </div>

    <!-- 退出申请列表卡片 -->
    <div class="card" style="margin-bottom: 5px; background-color: #f0f9eb;" v-if="data.exitApplys.length > 0">
      <div style="font-size: 16px; font-weight: bold; margin-bottom: 10px">
        <el-icon><Warning /></el-icon>
        待审核的退出申请 ({{ data.exitApplys.length }})
      </div>
      <el-table :data="data.exitApplys" stripe border>
        <el-table-column prop="parentName" label="家长姓名" width="120"></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="160"></el-table-column>
        <el-table-column prop="reason" label="申请原因" min-width="200">
          <template #default="scope">
            {{ scope.row.reason || '无' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleApproveExit(scope.row)">同意</el-button>
            <el-button type="danger" size="small" @click="handleRejectExit(scope.row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 查询区域卡片 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.parentName" style="width: 200px; margin-right: 10px" placeholder="家长姓名"></el-input>
      <el-button type="primary" @click="loadMembers">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <!-- 成员列表卡片 -->
    <div class="card" style="margin-bottom: 5px">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px">
        <div style="font-size: 16px; font-weight: bold">
          {{ data.currentCommitteeName || '家委' }} - 成员列表
        </div>
      </div>
      <el-table :data="data.tableData" stripe border>
        <el-table-column prop="parentName" label="家长姓名" width="120">
          <template #default="scope">
            {{ scope.row.parentName }}
          </template>
        </el-table-column>
        <el-table-column prop="joinTime" label="加入时间" width="160">
          <template #default="scope">
            {{ scope.row.joinTime }}
          </template>
        </el-table-column>
        <el-table-column prop="skillNames" label="技能标签" min-width="200">
          <template #default="scope">
            <template v-if="scope.row.skillNames">
              <el-tag
                  v-for="skill in (typeof scope.row.skillNames === 'string' ? scope.row.skillNames.split(',') : [])"
                  :key="skill"
                  size="small"
                  style="margin-right: 5px; margin-bottom: 3px"
              >
                {{ skill }}
              </el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="120" fixed="right">
          <template #default="scope">
            <el-popconfirm
                title="确认将该家长移出家委吗？"
                @confirm="handleRemove(scope.row)"
            >
              <template #reference>
                <el-button type="danger" size="small">移出</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页卡片 -->
    <div class="card">
      <el-pagination background layout="total, prev, pager, next"
                     v-model:page-size="data.pageSize"
                     v-model:current-page="data.pageNum"
                     :total="data.total"
                     @current-change="loadMembers"
                     @size-change="loadMembers"/>
    </div>

    <!-- 审核退出申请弹窗 -->
    <el-dialog :title="data.exitDialogTitle" width="30%" v-model="data.exitDialogVisible">
      <el-form
          ref="exitFormRef"
          :model="data.currentExitApply"
          label-width="100px"
          :rules="exitFormRules"
      >
        <el-form-item label="家长姓名">
          <el-input v-model="data.currentExitApply.parentName" disabled></el-input>
        </el-form-item>
        <el-form-item label="申请时间">
          <el-input v-model="data.currentExitApply.applyTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="申请原因" v-if="data.currentExitApply.reason">
          <el-input type="textarea" v-model="data.currentExitApply.reason" disabled rows="3"></el-input>
        </el-form-item>
        <el-form-item label="审核备注" prop="replyReason" v-if="data.exitDialogType === 'reject' || data.exitDialogType === 'approve'">
          <el-input
              type="textarea"
              v-model="data.currentExitApply.replyReason"
              rows="3"
              :placeholder="data.exitDialogType === 'approve' ? '请填写审核通过理由' : '请填写拒绝原因'"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeExitDialog">取 消</el-button>
          <el-button
              v-if="data.exitDialogType !== 'view'"
              type="primary"
              @click="submitExitReview"
              :loading="data.submitting"
          >确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Warning } from '@element-plus/icons-vue'

// 表单ref定义（修复未定义问题）
const exitFormRef = ref(null)

// 响应式数据
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  committeeList: [],        // 教师负责的所有家委列表
  currentCommitteeId: null, // 当前选中的家委ID
  currentCommitteeName: '', // 当前选中的家委名称
  parentName: '',
  tableData: [],
  exitApplys: [],
  exitDialogVisible: false,
  exitDialogTitle: '',
  exitDialogType: '', // approve 或 reject
  currentExitApply: {},
  submitting: false
})

// 表单校验规则（替换原if判断）
const exitFormRules = reactive({
  replyReason: [
    { required: true, message: '请填写审核备注', trigger: 'blur' }
  ]
})

// 格式化成员数据（优化可读性）
const formatMemberItem = (item) => ({
  ...item,
  parentName: item.name || item.parentName || '未知',
  joinTime: item.applyTime || item.joinTime || '-'
})

// 获取当前教师负责的所有家委（增加容错和异常处理）
const loadCommitteeList = () => {
  // 修复localStorage解析容错问题
  const userStr = localStorage.getItem('system-user')
  const user = userStr ? JSON.parse(userStr) : {}

  request.get('/teacher/committee/list', {
    params: {
      teacherId: user.id
    }
  }).then(res => {
    data.committeeList = res.data || []
    // 如果有家委，默认选中第一个
    if (data.committeeList.length > 0) {
      data.currentCommitteeId = data.committeeList[0].id
      data.currentCommitteeName = data.committeeList[0].name
      loadMembers()
      loadExitApplys()
    }
  }).catch(err => {
    console.error('获取家委列表失败：', err)
    ElMessage.error('获取家委列表失败，请稍后重试')
  })
}

// 切换家委
const handleCommitteeChange = (committeeId) => {
  const selected = data.committeeList.find(c => c.id === committeeId)
  if (selected) {
    data.currentCommitteeName = selected.name
    data.pageNum = 1 // 重置到第一页
    loadMembers()
    loadExitApplys()
  }
}

// 加载成员列表（增加异常处理）
const loadMembers = () => {
  if (!data.currentCommitteeId) return

  request.get('/teacher/committee/members', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      committeeId: data.currentCommitteeId,
      parentName: data.parentName
    }
  }).then(res => {
    console.log('成员列表返回：', res.data?.list)
    // 使用格式化函数统一处理数据
    data.tableData = (res.data?.list || []).map(formatMemberItem)
    data.total = res.data?.total || 0
  }).catch(err => {
    console.error('获取成员列表失败：', err)
    ElMessage.error('获取成员列表失败，请稍后重试')
  })
}

// 加载退出申请（增加异常处理）
const loadExitApplys = () => {
  if (!data.currentCommitteeId) return

  request.get('/teacher/committee/exitApplys', {
    params: {
      committeeId: data.currentCommitteeId,
      status: '待审核'
    }
  }).then(res => {
    data.exitApplys = res.data || []
  }).catch(err => {
    console.error('获取退出申请失败：', err)
    ElMessage.error('获取退出申请失败，请稍后重试')
  })
}

// 重置查询
const reset = () => {
  data.parentName = ''
  loadMembers()
}

// 移出家委（移除双重确认，增加异常处理）
const handleRemove = (row) => {
  console.log('===== 移出操作 =====');
  console.log('完整的row对象：', JSON.stringify(row, null, 2));

  const params = {
    parentId: row.parentId || row.id || row.parent_id,
    committeeId: data.currentCommitteeId,
    reason: '教师移出'
  };
  console.log('发送参数：', params);

  request.post('/teacher/committee/removeMember', params).then(res => {
    console.log('移出响应：', res);
    if (res.code === '200') {
      ElMessage.success('移出成功')
      loadMembers()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(err => {
    console.error('移出请求失败：', err);
    ElMessage.error('移出失败，请稍后重试')
  })
}

// 同意退出申请
const handleApproveExit = (row) => {
  data.exitDialogType = 'approve'
  data.exitDialogTitle = '同意退出申请'
  data.currentExitApply = { ...row, replyReason: '' }
  data.exitDialogVisible = true
}

// 拒绝退出申请
const handleRejectExit = (row) => {
  data.exitDialogType = 'reject'
  data.exitDialogTitle = '拒绝退出申请'
  data.currentExitApply = { ...row, replyReason: '' }
  data.exitDialogVisible = true
}

// 关闭退出弹窗（重置数据，避免残留）
const closeExitDialog = () => {
  data.exitDialogVisible = false
  data.currentExitApply = {}
  data.exitDialogType = ''
  data.exitDialogTitle = ''
  data.submitting = false
  // 重置表单校验状态
  if (exitFormRef.value) {
    exitFormRef.value.resetFields()
  }
}

// 提交退出审核（使用表单校验）
const submitExitReview = () => {
  // 先校验表单
  exitFormRef.value.validate((valid) => {
    if (!valid) return

    data.submitting = true
    const url = data.exitDialogType === 'approve'
        ? '/teacher/committee/approveExit'
        : '/teacher/committee/rejectExit'

    request.post(url, {
      applyId: data.currentExitApply.id,
      replyReason: data.currentExitApply.replyReason
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        closeExitDialog() // 关闭并重置数据
        loadExitApplys()
        loadMembers()
      } else {
        ElMessage.error(res.msg)
      }
    }).catch(err => {
      console.error('审核退出申请失败：', err)
      ElMessage.error('操作失败，请稍后重试')
    }).finally(() => {
      data.submitting = false
    })
  })
}

// 页面挂载时加载数据
onMounted(() => {
  loadCommitteeList()
})
</script>

<style scoped>
.card {
  background-color: white;
  border-radius: 5px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 15px;
  width: 100%;
  box-sizing: border-box;
}
</style>