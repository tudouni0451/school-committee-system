<template>
  <div class="manager-statistics">
    <h2>管理员统计看板</h2>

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
          <span>家委活跃度统计（全校）</span>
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
import {ref, onMounted, watch} from 'vue'
import request from '@/utils/request'
import {ElMessage} from 'element-plus'

// 年份选项
const currentYear = new Date().getFullYear()
const years = ref(Array.from({length: 5}, (_, i) => currentYear - i))

const year = ref(currentYear)
const month = ref(null)

// 家委列表（所有家委）
const committeeList = ref([])
const selectedCommittee = ref('')

// 统计数据
const committeeActivity = ref([])
const contributions = ref([])

// 加载所有家委（供筛选）
const loadAllCommittees = () => {
  request.get('/committee/selectAll').then(res => {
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

// 加载家委活跃度统计（全校）
const loadCommitteeActivity = () => {
  request.get('/statistics/admin/committeeActivity', {
    params: {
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

// 加载成员贡献统计（按家委）
const loadContributions = () => {
  if (!selectedCommittee.value) return
  request.get('/statistics/admin/contributions', {
    params: {
      committeeId: selectedCommittee.value,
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

const loadAllStats = () => {
  loadCommitteeActivity()
  if (selectedCommittee.value) {
    loadContributions()
  }
}

watch([year, month], () => {
  loadAllStats()
})

onMounted(() => {
  loadAllCommittees()
  loadCommitteeActivity()
})
</script>

<style scoped>
.manager-statistics {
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