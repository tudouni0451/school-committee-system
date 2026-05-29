<template>
  <div>

    <!-- 查询区域卡片 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.name" style="width: 300px; margin-right: 10px" placeholder="请输入家委名称查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 表格：新增了联系人、电话 -->
    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增家委</el-button>
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="name" label="家委名称" width="150"></el-table-column>
        <el-table-column prop="contact" label="联系人" width="100"></el-table-column>
        <el-table-column prop="phone" label="联系方式" width="120"></el-table-column>
        <el-table-column prop="classroomName" label="所属班级" width="120"></el-table-column>
        <el-table-column prop="description" label="家委描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" align="center" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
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

    <!-- 弹窗：新增联系人、电话字段 -->
    <el-dialog :title="data.form.id ? '编辑家委' : '新增家委'" width="30%" v-model="data.formVisible"
               :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px"
               style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="家委名称" prop="name">
          <el-input v-model="data.form.name" placeholder="请输入家委名称"></el-input>
        </el-form-item>

        <!-- 新增联系人 -->
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="data.form.contact" placeholder="请输入联系人姓名"></el-input>
        </el-form-item>

        <!-- 新增联系方式 -->
        <el-form-item label="联系方式" prop="phone">
          <el-input v-model="data.form.phone" placeholder="请输入手机号码"></el-input>
        </el-form-item>

        <el-form-item label="所属班级" prop="classroomId">
          <el-select style="width: 100%" v-model="data.form.classroomId" placeholder="请选择班级">
            <el-option v-for="item in data.classList" :key="item.id"
                       :value="item.id"
                       :label="item.grade + '（' + item.room + '）'">
            </el-option>
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 5px;">
          </div>
        </el-form-item>
        <el-form-item label="家委描述" prop="description">
          <el-input type="textarea" v-model="data.form.description" rows="3"
                    placeholder="请输入家委描述"></el-input>
        </el-form-item>
      </el-form>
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
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: '',
  tableData: [],
  classList: [],
  formVisible: false,
  form: {},
  // 验证规则：新增联系人、电话必填
  rules: {
    name: [
      { required: true, message: '请输入家委名称', trigger: 'blur' }
    ],
    contact: [
      { required: true, message: '请输入联系人', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入联系方式', trigger: 'blur' },
    ],
    classroomId: [
      { required: true, message: '请选择班级', trigger: 'change' }
    ]
  }
})

// 加载家委列表：接口前缀 /teacher（权限接口）
const load = () => {
  request.get('/teacher/committee/selectPage', {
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

// 重置搜索
const reset = () => {
  data.name = ''
  load()
}

// 新增：清空表单，加载自己的班级
const handleAdd = () => {
  data.form = {
    name: '',
    contact: '',
    phone: '',
    classroomId: '',
    description: ''
  }
  // 新增时，不传currentCommitteeId
  loadClassList(null)
  data.formVisible = true
}

// 编辑：先查询详情，再加载班级（包含当前班级）
const handleEdit = (row) => {
  // 先查询详细信息
  request.get('/teacher/committee/selectById/' + row.id).then(res => {
    if (res.code === '200') {
      data.form = res.data
      // 编辑时，传入当前家委ID，这样它所在的班级也能显示在下拉框中
      loadClassList(row.id)
      data.formVisible = true
    } else {
      ElMessage.error('获取家委信息失败')
    }
  })
}

// 加载【教师自己的、可用班级】（权限核心）
const loadClassList = (currentCommitteeId) => {
  let url = '/teacher/committee/availableClassrooms'
  if (currentCommitteeId) {
    url += '?currentCommitteeId=' + currentCommitteeId
  }
  request.get(url).then(res => {
    data.classList = res.data || []
  })
}

// 新增保存：教师权限接口
const add = () => {
  request.post('/teacher/committee/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存：教师权限接口
const update = () => {
  request.put('/teacher/committee/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 保存验证
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}

// 删除：教师权限接口
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/teacher/committee/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 页面加载：只加载家委列表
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