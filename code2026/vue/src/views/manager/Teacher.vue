<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
<!--      双向绑定到 data.name，存储搜索关键词-->
      <el-input style="width: 300px" v-model="data.name" placeholder="请输入名称查询" :prefix-icon="Search" />
      <el-button @click="load" type="primary" style="margin-left: 10px">查询</el-button>
      <el-button @click="reset" type="info">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button @click="handleAdd" type="primary">新增</el-button>
      </div>

      <div>
        <el-table :data="data.tableData" stripe style="width: 100%">
          <el-table-column prop="username" label="账号" />
          <el-table-column prop="name" label="姓名" />

          <!-- 新增：负责班级列 -->
          <el-table-column prop="classroomNames" label="负责班级" min-width="200">
            <template #default="scope">
<!--              遍历当前教师的班级列表-->
              <el-tag
                  v-for="item in scope.row.classroomList"
                  :key="item.id"
                  size="large"
                  style="margin-right: 5px; margin-bottom: 3px"
                  type="info"
              >
                {{ item.grade }}（{{ item.room }}）
              </el-tag>
              <span v-if="!scope.row.classroomList || scope.row.classroomList.length === 0">-</span>
            </template>
          </el-table-column>

          <el-table-column prop="avatar" label="头像">
<!--            如果有头像 URL，显示-->
            <template #default="scope">
              <el-image v-if="scope.row.avatar" style="width: 50px; height: 50px; display: block; border-radius: 50%"
                        :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" preview-teleported>
              </el-image>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag
                  size="large"
                  style="font-size: 16px; padding: 8px 16px;"
                  :type="(scope.row.status || '启用') === '启用' ? 'success' : 'danger'">
                {{ scope.row.status || '启用' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="role" label="角色" />

          <el-table-column label="操作" width="250" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="default" @click="handleEdit(scope.row)">编辑</el-button>

              <!-- 启用/禁用按钮 -->
              <el-button
                  :type="(scope.row.status || '启用') === '启用' ? 'warning' : 'success'"
                  size="default"
                  @click="toggleStatus(scope.row)">
                {{ (scope.row.status || '启用') === '启用' ? '禁用' : '启用' }}
              </el-button>

              <el-button type="danger" size="default" @click="del(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

<!--    双向绑定当前页码 data.pageNum 和每页条数 data.pageSize-->
<!--    页码改变时重新请求数据-->
    <div class="card">
      <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          @current-change="load"
          background layout="total, prev, pager, next"
          :total="data.total" />
    </div>

    <el-dialog title="教师信息" v-model="data.formVisible" width="30%" destroy-on-close>
<!--      用于表单校验 绑定表单数据-->
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-left: 40px; padding-top: 10px">
        <el-form-item prop="username" label="账号" >
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" placeholder="请输入账号" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名" >
          <el-input v-model="data.form.name" placeholder="请输入姓名" autocomplete="off"></el-input>
        </el-form-item>

        <!-- 负责班级下拉框 只在编辑时显示 -->
        <el-form-item prop="classroomIds" label="负责班级" v-if="data.form.id">
          <el-select v-model="data.form.classroomIds" multiple placeholder="请选择负责班级" style="width: 100%">
            <el-option v-for="item in data.classList" :key="item.id" :value="item.id" :label="item.grade + '（' + item.room + '）'">
              <span>{{ item.grade }}（{{ item.room }}）</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item prop="avatar" label="头像" >
          <el-upload
              :action="baseUrl + '/files/upload'"
              list-type="picture"
              :on-success="handleFileUpload"
          >
            <el-button type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { Search } from "@element-plus/icons-vue";
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";

const baseUrl = import.meta.env.VITE_BASE_URL
const formRef = ref()
//响应式数据data
const data = reactive({
  name: null,
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 5,
  formVisible: false,
  form: {},
  classList: [],  // 新增：班级列表
  rules: {
    username: [
      { required: true, message:'请输入账号', trigger:'blur' },
    ]
  }
})

//切换教师启用/禁用状态
const toggleStatus = (row) => {
  const newStatus = row.status === '启用' ? '禁用' : '启用';
  ElMessageBox.confirm(`确认将教师账号"${row.name}"${newStatus}吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    // 只传id和status
    request.put('/teacher/update', {
      id: row.id,
      status: newStatus
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success(`${newStatus}成功`);
        load(); // 重新加载列表
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

//分页查询数据的函数
const load = () => {
  request.get('/teacher/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

//加载班级列表（用于下拉框）
const loadClassList = () => {
  request.get('/classroom/selectAll').then(res => {
    data.classList = res.data || []
  })
}

const reset = () => {
  data.name = null
  load()
}

const del = (id) => {
  ElMessageBox.confirm('您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/teacher/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

//新增
const handleAdd = () => {
  data.form = {
    classroomIds: []
  }
  //获取尚未被任何教师关联的班级
  request.get('/classroom/selectAvailableForTeacher').then(res => {
    data.classList = res.data || []
  })
  data.formVisible = true
}

//编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  if (!data.form.classroomIds) {
    data.form.classroomIds = []
  }
  //编辑时加载所有班级
  request.get('/classroom/selectAll').then(res => {
    if (res.data) {
      //使用Map进行去重（基于id）
      const uniqueMap = new Map()
      res.data.forEach(item => {
        uniqueMap.set(item.id, item)
      })
      data.classList = Array.from(uniqueMap.values())
    } else {
      data.classList = []
    }
  }).catch(error => {
    console.error('加载班级数据失败：', error)
    ElMessage.error('加载班级数据失败')
    data.classList = []
  })
  data.formVisible = true
}

//新增保存
const add = () => {
  request.post('/teacher/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//编辑保存
const update = () => {
  request.put('/teacher/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//只校验 username，通过后根据是否有id决定调用update或add
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {  // 表示表单校验通过
      data.form.id ? update() : add()
    }
  })
}

// 表单头像上传组件的回调函数  res.data 就是头像的url
const handleFileUpload = (res) => {
  data.form.avatar = res.data
}
</script>
