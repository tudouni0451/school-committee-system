<template>
  <div class="teacher-home">
    <h2>统计看板</h2>

    <!-- 时间筛选公共区域 -->
    <div style="margin-bottom: 20px; display: flex; gap: 10px; align-items: center;">
      <el-select v-model="year" placeholder="选择年份" style="width: 120px">
        <el-option v-for="y in years" :key="y" :label="y" :value="y"></el-option>
      </el-select>
      <el-select v-model="month" placeholder="选择月份" clearable style="width: 120px">
        <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m"></el-option>
      </el-select>
      <el-button type="primary" @click="loadAllStats">查询</el-button>
    </div>

    <!-- 家委活跃度统计卡片 -->
    <el-card class="stat-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>家委活跃度统计</span>
        </div>
      </template>
      <el-table :data="committeeActivity" stripe border style="width: 100%">
        <el-table-column prop="committeeName" label="家委名称" min-width="150"></el-table-column>
        <el-table-column prop="taskCount" label="任务发布数" width="120"></el-table-column>
        <el-table-column prop="parentCount" label="参与家长人数" width="120"></el-table-column>
        <el-table-column prop="completedListCount" label="完成清单数" width="120"></el-table-column>
        <el-table-column prop="totalWorkload" label="总工作量（小时）" width="140">
          <template #default="scope">
            {{ scope.row.totalWorkload.toFixed(1) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 家委成员贡献统计卡片（需先选择家委） -->
    <el-card class="stat-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header" style="display: flex; justify-content: space-between; align-items: center;">
          <span>家委成员贡献统计</span>
          <el-select v-model="selectedCommittee" placeholder="请选择家委" style="width: 200px" @change="loadContributions">
            <el-option
                v-for="item in committeeList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            ></el-option>
          </el-select>
        </div>
      </template>
      <el-table :data="contributions" stripe border style="width: 100%">
        <el-table-column prop="parentName" label="家长姓名" min-width="120"></el-table-column>
        <el-table-column prop="taskCount" label="参与任务数" width="120"></el-table-column>
        <el-table-column prop="completedListCount" label="完成清单数" width="120"></el-table-column>
        <el-table-column prop="totalWorkload" label="总工作量（小时）" width="140">
          <template #default="scope">
            {{ scope.row.totalWorkload.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均评分" width="120">
          <template #default="scope">
            {{ scope.row.avgScore !== null && scope.row.avgScore !== undefined ? scope.row.avgScore.toFixed(1) : '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

// 当前登录教师信息
const teacherId = ref(null)

// 年份选项（从当前年份向前推5年）
const currentYear = new Date().getFullYear()
const years = ref(Array.from({ length: 5 }, (_, i) => currentYear - i))

const year = ref(currentYear)
const month = ref(null) // null 表示全年

// 家委列表（用于成员贡献统计的下拉）
const committeeList = ref([])
const selectedCommittee = ref('')

// 统计数据
const committeeActivity = ref([])
const contributions = ref([])

// 获取教师ID（从 localStorage）
const getTeacherId = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  teacherId.value = user.id
}

// 加载教师管理的家委列表
const loadCommittees = () => {
  if (!teacherId.value) return
  request.get(`/committee/selectByTeacherId/${teacherId.value}`).then(res => {
    if (res.code === '200') {
      committeeList.value = res.data || []
      if (committeeList.value.length > 0) {
        selectedCommittee.value = committeeList.value[0].id
        loadContributions()
      }
    } else {
      ElMessage.error('加载家委列表失败：' + res.msg)
    }
  })
}

// 加载家委活跃度统计
const loadCommitteeActivity = () => {
  if (!teacherId.value) return
  request.get('/statistics/committeeActivity', {
    params: {
      teacherId: teacherId.value,
      year: year.value,
      month: month.value || undefined
    }
  }).then(res => {
    if (res.code === '200') {
      committeeActivity.value = res.data || []
    } else {
      ElMessage.error('加载活跃度统计失败：' + res.msg)
    }
  })
}

// 加载成员贡献统计（需要选择家委）
const loadContributions = () => {
  if (!teacherId.value || !selectedCommittee.value) return
  request.get('/statistics/contributions', {
    params: {
      committeeId: selectedCommittee.value,
      teacherId: teacherId.value,
      year: year.value,
      month: month.value || undefined
    }
  }).then(res => {
    if (res.code === '200') {
      contributions.value = res.data || []
    } else {
      ElMessage.error('加载贡献统计失败：' + res.msg)
    }
  })
}

// 同时加载所有统计
const loadAllStats = () => {
  loadCommitteeActivity()
  if (selectedCommittee.value) {
    loadContributions()
  }
}

// 监听年月变化自动刷新
watch([year, month], () => {
  loadAllStats()
})

onMounted(() => {
  getTeacherId()
  loadCommittees()
  loadCommitteeActivity()
})
</script>

<style scoped>
.teacher-home {
  padding: 20px;
}
.stat-card {
  margin-top: 20px;
}
.card-header {
  font-weight: bold;
  font-size: 16px;
}
</style>