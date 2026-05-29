<template>
  <div class="front-container">
    <!-- 标题：展示收藏总数 -->
    <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px">我收藏的任务 {{ data.total }}</div>
    <!-- 栅格布局：卡片之间间距20px -->
    <el-row :gutter="20">
      <!-- 循环渲染：遍历收藏数据，每6格一个卡片 -->
      <el-col :span="6" v-for="item in data.tableData" :key="item.id">
        <!-- 点击卡片：跳转到任务详情页 -->
        <div @click="router.push('/front/taskDetail?id=' + item.taskId)" class="card"
             style="width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
          <!-- 任务图片 -->
          <img :src="item.taskImg" alt="" style="width: 100%; height:260px; border-radius: 5px 5px">
          <div style="padding: 5px">
            <!-- 任务名称 -->
            <div class="line1" style="font-size: 18px; margin-bottom: 5px">{{ item.taskName }}</div>
            <div style="display: flex; align-items: center">
              <!-- 取消收藏按钮：@click.stop 阻止跳转详情页 -->
              <el-button type="danger" @click.stop="cancel(item.id)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 有数据才显示分页 -->
    <div v-if="data.total > 0">
      <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>
  </div>
</template>

<script setup>
import {reactive} from "vue";
import request from "@/utils/request";
import router from "@/router"; // 路由：页面跳转
import {ElMessage} from "element-plus";

// 响应式数据
const data = reactive({
  // 从本地存储拿当前登录的用户信息
  parent: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [], // 我的收藏列表
})

// 查询【自己的】收藏（核心：传当前用户id）
const load = () => {
  request.get('/collect/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      parentId: data.parent.id // 只查自己的收藏！
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
// 页面打开自动加载
load()

// 取消收藏 = 删除收藏记录
const cancel = (collectId) => {
  // 发DELETE请求：删除对应id的收藏
  request.delete('/collect/delete/' + collectId).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      load() // 刷新列表
    } else {
      ElMessage.error(res.msg)
    }
  })
}
</script>