<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
<!--      输入框绑定 data.name-->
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
          <el-table-column prop="className" label="班级" />
          <el-table-column prop="skillNames" label="技能" />
          <el-table-column prop="avatar" label="头像">
            <template #default="scope">
              <el-image v-if="scope.row.avatar" style="width: 50px; height: 50px; display: block; border-radius: 50%"
                        :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" preview-teleported>
              </el-image>
            </template>
          </el-table-column>

          <!-- 状态列 -->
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
                  :type="scope.row.status === '启用' ? 'warning' : 'success'"
                  size="default"
                  @click="toggleStatus(scope.row)">
                {{ scope.row.status === '启用' ? '禁用' : '启用' }}
              </el-button>

              <el-button type="danger" size="default" @click="del(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>

        </el-table>
      </div>
    </div>

<!--    双向绑定页码和每页条数-->
    <div class="card">
      <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          @current-change="load"
          background
          layout="total, prev, pager, next"
          :total="data.total" />
    </div>

    <el-dialog title="家长信息" v-model="data.formVisible" width="30%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-left: 40px; padding-top: 10px">
        <el-form-item prop="username" label="账号" >
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" placeholder="请输入账号" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名" >
          <el-input v-model="data.form.name" placeholder="请输入姓名" autocomplete="off"></el-input>
        </el-form-item>

        <!-- 班级下拉框 -->
        <el-form-item prop="classroomId" label="班级">
          <el-select style="width: 100%" v-model="data.form.classroomId" placeholder="请选择班级" clearable>
            <el-option v-for="item in data.classList" :key="item.id" :value="item.id" :label="item.grade + '（' + item.room + '）'">
              <span>{{ item.grade }}（{{ item.room }}）</span>
              <span style="float: right; color: #999;">班主任：{{ item.teacherName }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <!-- 技能标签多选下拉框 - 只在编辑时显示 -->
        <el-form-item prop="skillIds" label="技能标签" v-if="data.form.id">
          <el-select
              v-model="data.form.skillIds"
              multiple
              placeholder="请选择技能标签"
              style="width: 100%"
              clearable
          >
            <el-option
                v-for="item in data.skillList"
                :key="item.id"
                :value="item.id"
                :label="item.name + (item.description ? ' - ' + item.description : '')"
            >
              <span>{{ item.name }}</span>
              <span style="float: right; color: #999; font-size: 12px;">{{ item.description }}</span>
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
import {reactive, ref, onMounted} from "vue";
import {Search} from "@element-plus/icons-vue";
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
  pageSize: 10,
  formVisible: false,
  form: {},
  classList: [],  //班级列表
  skillList: [],  //技能标签列表
  rules: {
    username: [
      { required: true, message:'请输入账号', trigger:'blur' },
    ],
    classroomId: [
      { required: true, message:'请选择班级', trigger:'change' },
    ]
  }
})

//加载技能标签列表
const loadSkillList = () => {
  request.get('/parent/selectAllSkills').then(res => {
    data.skillList = res.data || [];
  });
};

//切换状态
const toggleStatus = (row) => {
  const newStatus = row.status === '启用' ? '禁用' : '启用';
  ElMessageBox.confirm(`确认将家长账号"${row.name}"${newStatus}吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    // 调用专门的更新状态接口
    request.put('/parent/updateStatus', {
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

//加载班级列表
const loadClassList = () => {
  request.get('/classroom/selectAll').then(res => {
    data.classList = res.data || [];
  });
};

//分页查询家长列表
const load = () => {
  request.get('/parent/selectPage', {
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

const reset = () => {
  data.name = null
  load()
}

//删除家长
const del = (id) => {
  ElMessageBox.confirm('您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/parent/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

//新增弹窗
const handleAdd = () => {
  data.form = {
    skillIds: []  // 初始化为空数组
  }
  data.formVisible = true
}

//编辑弹窗
const handleEdit = (row) => {
  // 先获取完整的家长信息（包含技能ID列表）
  request.get('/parent/selectById/' + row.id).then(res => {
    if (res.code === '200') {
      data.form = res.data
      if (!data.form.skillIds) {
        data.form.skillIds = []
      }
      data.formVisible = true
    } else {
      ElMessage.error('获取家长信息失败')
    }
  })
}

//新增
const add = () => {
  request.post('/parent/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//更新
const update = () => {
  request.put('/parent/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

//保存 更新or新增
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

// 页面加载时调用
onMounted(() => {
  loadClassList();
  loadSkillList();  // 加载技能标签列表
});
</script>