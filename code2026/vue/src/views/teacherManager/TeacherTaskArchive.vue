<template>
  <div class="archive-container">
    <!-- 搜索区域 -->
    <div style="margin-bottom: 20px; display: flex; gap: 10px; flex-wrap: wrap;">
      <el-input v-model="data.name" clearable style="width: 200px" placeholder="任务名称"></el-input>
      <el-select v-model="data.status" clearable placeholder="任务状态" style="width: 150px">
        <el-option label="未开始" value="未开始"></el-option>
        <el-option label="进行中" value="进行中"></el-option>
        <el-option label="已结束" value="已结束"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
      </el-select>
      <el-select v-model="data.committeeId" clearable placeholder="选择家委" style="width: 180px">
        <el-option
            v-for="item in data.committeeList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        ></el-option>
      </el-select>
      <!-- 新增日期范围选择器 -->
      <el-date-picker
          v-model="data.startTimeRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 260px;"
          clearable
      />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>


    <!-- 列表 -->
    <div class="card">
      <el-table :data="data.tableData" stripe border default-expand-all>
        <!-- 展开行：显示任务清单详情 -->
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 15px; background-color: #f9f9f9;">
              <el-table :data="props.row.taskList" border stripe>
                <el-table-column label="清单内容" prop="content" min-width="150"></el-table-column>
                <el-table-column label="技能" prop="skillName" width="120"></el-table-column>
                <el-table-column label="工作量" width="100">
                  <template #default="scope">
                    {{ scope.row.workloadHours }} 小时
                  </template>
                </el-table-column>
                <el-table-column label="分配的家长" width="150">
                  <template #default="scope">
                    <div v-if="scope.row.assigns && scope.row.assigns.length > 0">
                      <div v-for="assign in scope.row.assigns" :key="assign.id">
                        {{ assign.parentName }} ({{ assign.assignedWorkload }} 小时)
                      </div>
                    </div>
                    <span v-else style="color: #999;">未分配</span>
                  </template>
                </el-table-column>
                <el-table-column label="家长提交" width="200">
                  <template #default="scope">
                    <div v-if="scope.row.submit">
                      <div>内容：{{ scope.row.submit.content }}</div>
                      <div v-if="scope.row.submit.images">
                        图片：
                        <el-image
                            v-for="(img, idx) in scope.row.submit.images.split(',')"
                            :key="idx"
                            :src="img"
                            style="width: 40px; height: 40px; margin-right: 5px; cursor: pointer;"
                            :preview-src-list="scope.row.submit.images.split(',')"
                            preview-teleported
                        />
                      </div>
                    </div>
                    <span v-else>未提交</span>
                  </template>
                </el-table-column>
                <el-table-column label="教师评价" width="200">
                  <template #default="scope">
                    <div v-if="scope.row.submit && scope.row.submit.status === '已通过'">
                      <div>评分：{{ scope.row.submit.score }} 星</div>
                      <div>评语：{{ scope.row.submit.teacherComment || '无' }}</div>
                    </div>
                    <span v-else-if="scope.row.submit && scope.row.submit.status === '已驳回'">
                      已驳回：{{ scope.row.submit.teacherComment }}
                    </span>
                    <span v-else>无</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <!-- 主表列 -->
        <el-table-column prop="name" label="任务名称" min-width="150"></el-table-column>
        <el-table-column prop="committeeName" label="关联家委" width="150"></el-table-column>
        <el-table-column prop="teacherName" label="发布教师" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="start" label="开始时间" width="150"></el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="150"></el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div style="margin-top: 20px; text-align: right;">
        <el-pagination
            @current-change="load"
            background
            layout="total, prev, pager, next"
            v-model:page-size="data.pageSize"
            v-model:current-page="data.pageNum"
            :total="data.total"
        />
      </div>
    </div>

    <!-- 任务详情弹窗 -->
    <el-dialog title="任务详情" v-model="data.detailVisible" width="50%">
      <div v-html="data.detailDescription" class="editor-content-view"></div>
      <template #footer>
        <el-button @click="data.detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  name: '',
  status: '',
  committeeId: '',
  committeeList: [],
  detailVisible: false,
  detailDescription: '',
  // 存储每个任务的所有分配记录和提交记录，便于展开行查询
  allAssigns: {},
  allSubmits: {},
  startTimeRange: null,  // 新增：存储选中的日期范围 [startDate, endDate]
})

const getTeacherId = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.id
}

// 获取教师管理的家委列表（用于筛选）
const loadCommittees = () => {
  const teacherId = getTeacherId()
  if (!teacherId) return
  request.get(`/committee/selectByTeacherId/${teacherId}`).then(res => {
    if (res.code === '200') {
      data.committeeList = res.data || []
    } else {
      ElMessage.error('加载家委列表失败：' + res.msg)
    }
  }).catch(err => {
    ElMessage.error('加载家委列表失败：' + err.message)
  })
}

// 加载任务列表
const load = () => {
  const teacherId = getTeacherId()
  if (!teacherId) {
    ElMessage.error('未获取到教师信息')
    return
  }
  const params = {
    teacherId,
    name: data.name || undefined,
    status: data.status || undefined,
    committeeId: data.committeeId || undefined,
    pageNum: data.pageNum,
    pageSize: data.pageSize
  }
  // 处理日期范围
  if (data.startTimeRange && data.startTimeRange.length === 2) {
    params.startTimeBegin = data.startTimeRange[0]
    params.startTimeEnd = data.startTimeRange[1]
  }
  // 使用统一的 params 对象
  request.get('/task/archive/teacher/list', { params }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total || 0
      // 为每个任务加载其清单、分配和提交详情
      loadTaskDetails()
    } else {
      ElMessage.error('加载失败：' + res.msg)
    }
  })
}

// 为每个任务加载清单、分配和提交详情
const loadTaskDetails = async () => {
  for (let task of data.tableData) {
    // 加载任务清单
    const taskListRes = await request.get(`/taskList/selectByTaskId/${task.id}`)
    if (taskListRes.code === '200') {
      task.taskList = taskListRes.data || []
      // 为每个清单加载分配记录
      for (let list of task.taskList) {
        const assignRes = await request.get(`/taskList/assign/${list.id}`)
        if (assignRes.code === '200') {
          list.assigns = assignRes.data || []
          // 为每个分配记录加载提交记录（取最新一条）
          if (list.assigns.length > 0) {
            const assignId = list.assigns[0].id
            const submitRes = await request.get(`/taskSubmit/list`, { params: { taskAssignId: assignId } })
            if (submitRes.code === '200' && submitRes.data.length > 0) {
              list.submit = submitRes.data[0] // 取最新提交
            }
          }
        }
      }
    }
  }
  // 触发视图更新
  data.tableData = [...data.tableData]
}

// 辅助函数：根据清单ID获取分配列表（用于展开行模板）
const getAssignsByListId = (listId) => {
  for (let task of data.tableData) {
    if (task.taskList) {
      const found = task.taskList.find(l => l.id === listId)
      if (found) return found.assigns || []
    }
  }
  return []
}

const reset = () => {
  data.name = ''
  data.status = ''
  data.committeeId = ''
  data.startTimeRange = null   // 重置日期范围
  data.pageNum = 1
  load()
}

const getStatusType = (status) => {
  switch (status) {
    case '未开始': return 'info'
    case '进行中': return 'warning'
    case '已结束': return 'danger'
    case '已完成': return 'success'
    default: return 'info'
  }
}

const viewDetail = (row) => {
  data.detailDescription = row.description
  data.detailVisible = true
}

onMounted(() => {
  loadCommittees()
  load()
})
</script>

<style scoped>
.archive-container {
  padding: 20px;
}
.card {
  background-color: #fff;
  border-radius: 5px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
</style>