<template>
  <div>

    <!-- 查询区域卡片 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.status" placeholder="申请状态" style="width: 150px; margin-right: 10px" clearable>
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
        <el-option label="已移出" value="已移出"></el-option>
      </el-select>
      <el-input v-model="data.parentName" style="width: 200px; margin-right: 10px" placeholder="家长姓名"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <!-- 表格卡片 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe border>
        <el-table-column prop="parentName" label="家长姓名" width="120"></el-table-column>
        <el-table-column prop="committeeName" label="申请家委" width="150"></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="160"></el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 把“审核时间”改成“处理时间” -->
        <el-table-column label="处理时间" width="160">
          <template #default="scope">
            <!-- 如果是移出操作，显示申请时间；否则显示审核时间 -->
            {{ scope.row.status === '已移出' ? scope.row.applyTime : (scope.row.replyTime || '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="replyReason" label="审核备注" min-width="150">
          <template #default="scope">
            {{ scope.row.replyReason || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button
                v-if="scope.row.status === '待审核'"
                type="success"
                size="small"
                @click="handleApprove(scope.row)"
            >通过</el-button>
            <el-button
                v-if="scope.row.status === '待审核'"
                type="danger"
                size="small"
                @click="handleReject(scope.row)"
            >拒绝</el-button>
            <el-button
                v-if="scope.row.status !== '待审核'"
                type="info"
                size="small"
                @click="viewDetail(scope.row)"
            >查看</el-button>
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
                     @current-change="load"
                     @size-change="load"/>
    </div>

    <!-- 审核弹窗 -->
    <el-dialog :title="data.dialogTitle" width="30%" v-model="data.dialogVisible" destroy-on-close>
      <el-form ref="formRef" :model="data.currentApply" label-width="100px">
        <el-form-item label="家长姓名">
          <el-input v-model="data.currentApply.parentName" disabled></el-input>
        </el-form-item>
        <el-form-item label="申请家委">
          <el-input v-model="data.currentApply.committeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="申请时间">
          <el-input v-model="data.currentApply.applyTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="审核备注" prop="replyReason">
          <el-input type="textarea" v-model="data.currentApply.replyReason" rows="3"
                    :placeholder="data.dialogType === 'approve' ? '选填' : '请填写拒绝原因'"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer" v-if="data.dialogType !== 'view'">
          <el-button @click="data.dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitReview" :loading="data.submitting">确 定</el-button>
        </span>
        <span v-else>
          <el-button @click="data.dialogVisible = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  status: '',
  parentName: '',
  tableData: [],
  dialogVisible: false,
  dialogTitle: '',
  dialogType: '', // approve 或 reject
  currentApply: {},
  submitting: false
})

// 获取状态标签类型
// 获取状态对应的标签类型
const getStatusType = (status) => {
  const map = {
    '待审核': 'info',
    '已通过': 'success',
    '已拒绝': 'danger',
    '已移出': 'warning'  // 新增
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    '待审核': '待审核',
    '已通过': '已通过',
    '已拒绝': '已拒绝',
    '已移出': '已移出'  // 新增
  }
  return map[status] || status
}
// 加载申请列表
const load = () => {
  // 获取当前登录教师
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')

  request.get('/task/committee/applyPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      teacherId: user.id,
      status: data.status,
      parentName: data.parentName
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

// 重置查询
const reset = () => {
  data.status = ''
  data.parentName = ''
  load()
}

// 处理通过
const handleApprove = (row) => {
  data.dialogType = 'approve'
  data.dialogTitle = '审核通过'
  data.currentApply = { ...row, replyReason: '' }
  data.dialogVisible = true
}

// 处理拒绝
const handleReject = (row) => {
  data.dialogType = 'reject'
  data.dialogTitle = '拒绝申请'
  data.currentApply = { ...row, replyReason: '' }
  data.dialogVisible = true
}

// 查看详情
const viewDetail = (row) => {
  data.dialogType = 'view'
  data.dialogTitle = '申请详情'
  data.currentApply = { ...row }
  data.dialogVisible = true
}

// 提交审核
const submitReview = () => {
  if (data.dialogType === 'reject' && !data.currentApply.replyReason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  data.submitting = true
  // ★★★ 修改这里：将 /teacher/committee/ 改为 /task/committee/ ★★★
  const url = data.dialogType === 'approve' ? '/task/committee/approve' : '/task/committee/reject'

  request.post(url, {
    applyId: data.currentApply.id,
    replyReason: data.currentApply.replyReason
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  }).finally(() => {
    data.submitting = false
  })
}

onMounted(() => {
  load()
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