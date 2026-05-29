<template>
  <!-- 最外层盒子：包裹整个页面的容器 -->
  <div>
    <!-- 搜索栏区域：卡片样式，底部留5px间距 -->
    <div class="card" style="margin-bottom: 5px;">
      <!-- 输入框：
           v-model="data.taskName" → 双向绑定（输入的文字自动存到data里）
           placeholder：提示文字
      -->
      <el-input v-model="data.taskName" style="width: 300px; margin-right: 10px" placeholder="请输入任务名称查询"></el-input>
      <!-- 查询按钮：点击执行 load() 方法（查数据） -->
      <el-button type="primary" @click="load">查询</el-button>
      <!-- 重置按钮：点击执行 reset() 方法（清空搜索框） -->
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 表格区域：展示收藏列表 -->
    <div class="card" style="margin-bottom: 5px">
      <!-- 表格组件：
           :data="data.tableData" → 表格数据来源
           stripe → 斑马纹样式
      -->
      <el-table :data="data.tableData" stripe>
        <!-- 表格列：prop=后端返回的字段名，label=列标题 -->
        <el-table-column prop="taskName" label="任务名称"></el-table-column>
        <el-table-column prop="parentName" label="用户名称"></el-table-column>
        <el-table-column prop="time" label="收藏时间"></el-table-column>

        <!-- 操作列：居中，宽度160px -->
        <el-table-column label="操作" align="center" width="160">
          <!-- 插槽：scope = 当前行的所有数据（比如id、任务名） -->
          <template #default="scope">
            <!-- 删除按钮：点击执行 handleDelete()，传当前行的id -->
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <!-- 分页：
           @current-change="load" → 切换页码就重新查数据
           v-model:page-size：每页10条
           v-model:current-page：当前页码
           :total：总条数
      -->
      <el-pagination
          @current-change="load"
          background
          layout="total, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"/>
    </div>

  </div>
</template>

<script setup>
// 1. 导入工具：封装好的请求工具（给后端发消息）
import request from "@/utils/request";
// 2. 导入Vue核心：reactive（响应式对象）、ref（普通变量）
import {reactive, ref} from "vue";
// 3. 导入Element弹窗、消息提示
import {ElMessageBox, ElMessage} from "element-plus";

// 表单验证引用（这个页面没用到弹窗）
const formRef = ref()
// 响应式数据：所有数据存在这里，改了数据页面自动刷新
const data = reactive({
  pageNum: 1, // 默认第1页
  pageSize: 10, // 默认每页10条
  total: 0, // 总收藏数量（后端返回）
  formVisible: false, // 新增/编辑弹窗（隐藏）
  form: {}, // 弹窗表单数据
  tableData: [], // 表格收藏数据
  taskName: null, // 搜索关键词
  rules: { // 表单验证规则（任务ID必填）
    taskId: [
      { required: true, message: '请选择任务', trigger: 'change' },
    ],
  }
})

// 核心方法：加载/查询收藏数据（分页 + 搜索）
const load = () => {
  request.get('/collect/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      taskName: data.taskName
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/collect/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/collect/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      // data.form有id就是更新，没有就是新增
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/carousel/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.taskName = null
  load()
}
</script>