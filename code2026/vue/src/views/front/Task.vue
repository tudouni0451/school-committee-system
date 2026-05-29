<template>
  <div class="front-container">
    <!-- 搜索区域 -->
    <div style="display: flex; justify-content: flex-end; margin-bottom: 20px;">
      <div>
        <el-input
            clearable
            @clear="load"
            style="height: 40px; width: 300px"
            v-model="data.taskName"
            placeholder="请输入任务名称查询"
        ></el-input>
        <el-button @click="load" type="primary" style="height: 40px; margin-left: 10px">搜 索</el-button>
      </div>
    </div>

    <!-- 任务列表 -->
    <div v-if="data.tableData.length > 0">
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id" style="margin-bottom: 20px;">
          <div @click="router.push('/front/taskDetail?id=' + item.id)" class="card task-item">
            <!-- 图片区域 -->
            <div class="task-image">
              <img :src="item.img" :alt="item.name">
            </div>
            <!-- 文字区域 -->
            <div class="task-info">
              <div class="task-name">{{ item.name }}</div>
              <div class="task-meta">
                <span class="task-status">
                  <el-tag :type="getStatusType(item.status)" size="small">{{ item.status }}</el-tag>
                </span>
                <span class="task-views">浏览量: {{ item.views }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    <div v-else style="padding: 50px; text-align: center; color: #666666">暂无任务</div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  taskName: router.currentRoute.value.query.name || '',
  tableData: [],
  pageNum: 1,
  pageSize: 999,
  total: 0,
});

// 状态标签类型
const getStatusType = (status) => {
  switch (status) {
    case '未开始':
      return 'info';
    case '进行中':
      return 'warning';
    case '已结束':
      return 'danger';
    case '已完成':
      return 'success';
    default:
      return 'info';
  }
};

// 加载任务列表（只显示进行中的任务）
const load = () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  const committeeId = user.committeeId;

  request.get('/task/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.taskName || undefined,
      status: '进行中',
      committeeId: committeeId
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || [];
      data.total = res.data?.total || 0;
    } else {
      ElMessage.error('加载失败：' + res.msg);
    }
  }).catch(err => {
    console.error('加载失败:', err);
    ElMessage.error('加载失败');
  });
};

// 清除URL参数
const clearPathParam = () => {
  let url = location.href;
  url = url.replace(/(\?|#)[^'"]*/, '');
  window.history.pushState({}, 0, url);
};

// 初始加载
onMounted(() => {
  load();
  clearPathParam();
});
</script>

<style scoped>
.front-container {
  padding: 20px;
}

/* 卡片样式 */
.task-item {
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.task-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px 0 rgba(0, 0, 0, 0.15);
}

/* 图片区域 */
.task-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: #f5f5f5;
}

.task-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.task-item:hover .task-image img {
  transform: scale(1.05);
}

/* 文字区域 */
.task-info {
  padding: 12px;
  background-color: #fff;
}

.task-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #666;
  font-size: 13px;
}

.task-status {
  display: inline-flex;
}

.task-views {
  color: #999;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .task-image {
    height: 180px;
  }
}

@media (max-width: 768px) {
  .task-image {
    height: 160px;
  }
}
</style>