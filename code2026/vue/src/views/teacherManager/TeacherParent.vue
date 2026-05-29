<template>
  <div>
    <div class="card" style="margin-bottom: 5px; display: flex; gap: 10px;">
      <el-input style="width: 300px" v-model="data.name" placeholder="请输入姓名查询" :prefix-icon="Search" />
      <el-button @click="load" type="primary">查询</el-button>
      <el-button @click="reset" type="info">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">


      <el-table :data="data.tableData" stripe border style="width: 100%" fit>

        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column label="技能" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.skillNames">
              <el-tag
                  v-for="(skill, index) in scope.row.skillNames.split(',')"
                  :key="index"
                  type="success"
                  size="small"
                  style="margin-right: 5px; margin-bottom: 3px;">
                {{ skill }}
              </el-tag>
            </div>
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column prop="committeeName" label="所属家委" min-width="150">
          <template #default="scope">
            <span>{{ scope.row.committeeName || '未加入' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="头像" width="80">
          <template #default="scope">
            <el-image
                v-if="scope.row.avatar"
                style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;"
                :src="scope.row.avatar"
                :preview-src-list="[scope.row.avatar]"
                preview-teleported>
            </el-image>
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; text-align: right;">
        <el-pagination
            v-model:current-page="data.pageNum"
            v-model:page-size="data.pageSize"
            @current-change="load"
            background
            layout="total, prev, pager, next"
            :total="data.total" />
      </div>
    </div>

    <el-dialog :title="data.form.id ? '编辑家长' : '新增家长'" v-model="data.formVisible" width="30%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px;">
        <el-form-item prop="username" label="账号">
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item prop="classroomId" label="班级">
          <el-select v-model="data.form.classroomId" placeholder="请选择班级" style="width: 100%">
            <el-option
                v-for="item in data.classList"
                :key="item.id"
                :label="item.grade + '（' + item.room + '）'"
                :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="技能" prop="skillIds">
          <el-select
              v-model="data.form.skillIds"
              multiple
              placeholder="请选择技能"
              style="width: 100%">
            <el-option
                v-for="item in data.skillList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="status" label="状态">
          <el-radio-group v-model="data.form.status">
            <el-radio label="启用">启用</el-radio>
            <el-radio label="禁用">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="avatar" label="头像">
          <el-upload
              :action="baseUrl + '/files/upload'"
              list-type="picture"
              :on-success="handleFileUpload"
              :show-file-list="false"
          >
            <img
                v-if="data.form.avatar"
                :src="data.form.avatar"
                style="width: 80px; height: 80px; border-radius: 5px; object-fit: cover; cursor: pointer;">
            <el-button v-else type="primary">点击上传</el-button>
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
import { reactive, ref, onMounted } from "vue";
import { Search } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const baseUrl = import.meta.env.VITE_BASE_URL;
const formRef = ref();

const data = reactive({
  name: null,
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  formVisible: false,
  form: {
    status: '启用',
    skillIds: []
  },
  classList: [],
  skillList: [],
  rules: {
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
    ],
    name: [
      { required: true, message: '请输入姓名', trigger: 'blur' },
    ],
    classroomId: [
      { required: true, message: '请选择班级', trigger: 'change' },
    ]
  }
});

// 加载班级列表
const loadClassList = () => {
  request.get('/classroom/selectAll').then(res => {
    if (res.code === '200') {
      data.classList = res.data || [];
    }
  });
};

// 加载技能列表
const loadSkillList = () => {
  request.get('/skill/selectAll', { params: { status: '启用' } }).then(res => {
    if (res.code === '200') {
      data.skillList = res.data || [];
    }
  });
};

// 加载家长列表
const load = () => {
  const teacher = JSON.parse(localStorage.getItem('system-user') || '{}');
  if (!teacher.classroomIds) {
    teacher.classroomIds = [];
  }

  request.get('/parent/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      classroomIds: teacher.classroomIds
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || [];
      data.total = res.data?.total || 0;
    } else {
      ElMessage.error('加载失败：' + res.msg);
    }
  });
};

const reset = () => {
  data.name = null;
  data.pageNum = 1;
  load();
};

const del = (id) => {
  ElMessageBox.confirm('您确定删除吗？', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/parent/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

const handleAdd = () => {
  data.form = {
    status: '启用',
    skillIds: []
  };
  data.formVisible = true;
};

const handleEdit = (row) => {
  // 先查询完整的家长信息（包含技能ID列表）
  request.get('/parent/selectById/' + row.id).then(res => {
    if (res.code === '200') {
      data.form = res.data;
      data.formVisible = true;
    } else {
      ElMessage.error('加载失败：' + res.msg);
    }
  });
};

const add = () => {
  request.post('/parent/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      data.formVisible = false;
      load();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const update = () => {
  request.put('/parent/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      data.formVisible = false;
      load();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      data.form.id ? update() : add();
    }
  });
};

// 头像上传回调
const handleFileUpload = (res) => {
  if (res.code === '200') {
    data.form.avatar = res.data;
    ElMessage.success('上传成功');
  } else {
    ElMessage.error('上传失败：' + res.msg);
  }
};

onMounted(() => {
  loadClassList();
  loadSkillList();
  load();
});
</script>