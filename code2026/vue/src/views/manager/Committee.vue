<template>
  <div>

    <!-- 搜索栏卡片：底部间距5px -->
    <div class="card" style="margin-bottom: 5px;">
      <!-- 搜索输入框：绑定家委名称，输入文字自动存到data.name -->
      <el-input v-model="data.name" style="width: 300px; margin-right: 10px" placeholder="请输入家委名称查询"></el-input>
      <!-- 查询按钮：点击加载数据 -->
      <el-button type="primary" @click="load">查询</el-button>
      <!-- 重置按钮：清空搜索框重新查询 -->
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 表格卡片：展示家委列表 -->
    <div class="card" style="margin-bottom: 5px">
      <!-- 表格：数据来源tableData，背景色淡蓝色 -->
      <el-table :data="data.tableData" stripe :cell-style="{'backgroundColor': '#e8efff'}">
        <el-table-column prop="name" label="家委名称" width="200"></el-table-column>
        <el-table-column prop="classroomName" label="所属班级" width="200"></el-table-column>
        <el-table-column prop="description" label="家委描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" align="center" width="200">
          <!-- 操作列：编辑+删除 -->
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页卡片 -->
    <div class="card">
      <el-pagination background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <!-- 新增/编辑弹窗：有id=编辑，无id=新增 -->
    <el-dialog :title="data.form.id ? '编辑家委' : '新增家委'" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px; padding-top: 20px">
        <!-- 表单：绑定数据+验证规则 -->
        <el-form-item label="家委名称" prop="name">
          <el-input v-model="data.form.name" placeholder="请输入家委名称"></el-input>
        </el-form-item>
        <!-- 班级选择下拉框：遍历班级列表 -->
        <el-form-item label="所属班级" prop="classroomId">
          <el-select style="width: 100%" v-model="data.form.classroomId" placeholder="请选择班级">
            <el-option v-for="item in data.classList" :key="item.id" :value="item.id" :label="item.grade + '（' + item.room + '）'"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="家委描述" prop="description">
          <el-input type="textarea" v-model="data.form.description" rows="3" placeholder="请输入家委描述"></el-input>
        </el-form-item>
      </el-form>
      <!-- 弹窗底部按钮：取消+保存 -->
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
//导入请求工具：和后端通信
import request from "@/utils/request";
//导入Vue核心：响应式数据、页面加载完成钩子
import {reactive, ref, onMounted} from "vue";
//导入弹窗、消息提示
import {ElMessageBox, ElMessage} from "element-plus";

//表单验证引用
const formRef = ref()
//响应式数据：修改数据页面自动刷新
const data = reactive({
  pageNum: 1, //默认第1页
  pageSize: 10, //每页10条
  total: 0, //总条数
  name: '', //搜索关键词
  tableData: [], //家委列表
  classList: [], //班级下拉框数据
  formVisible: false, //弹窗默认隐藏
  form: {}, //表单数据
  rules: { //表单验证规则
    name: [
      { required: true, message: '请输入家委名称', trigger: 'blur' }
    ],
    classroomId: [
      { required: true, message: '请选择班级', trigger: 'change' }
    ]
  }
})

//加载【没有家委的班级】（一个班级只能一个家委）
const loadClassList = () => {
  request.get('/classroom/selectWithoutCommittee').then(res => {
    data.classList = res.data || []
  })
}

//加载家委列表（分页+搜索）
const load = () => {
  request.get('/committee/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

//重置搜索：清空关键词重新加载
const reset = () => {
  data.name = ''
  load()
}

//新增：清空表单，打开弹窗
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

//编辑：复制当前行数据到表单，打开弹窗
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

//新增保存：发POST请求给后端
const add = () => {
  request.post('/committee/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load() //刷新列表
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//编辑保存：发PUT请求给后端
const update = () => {
  request.put('/committee/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//弹窗保存：先验证表单，有id=编辑，无id=新增
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}

//删除：弹出确认框，发DELETE请求
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/committee/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {}) // 点取消不操作
}

// 页面加载完成：自动加载家委列表+班级列表
onMounted(() => {
  load()
  loadClassList()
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