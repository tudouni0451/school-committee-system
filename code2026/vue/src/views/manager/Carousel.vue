<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <!-- 双向绑定到响应式对象data中的taskName属性 -->
      <el-input v-model="data.taskName" style="width: 300px; margin-right: 10px" placeholder="请输入任务名称查询"></el-input>
      <!-- 传递data.taskName作为搜索条件 -->
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <!-- 表格数据源绑定到data.tableData -->
      <el-table :data="data.tableData" stripe border style="width: 100%">
        <el-table-column label="任务" min-width="200">
          <template #default="scope">
            {{ scope.row.taskName || '未知任务' }}
          </template>
        </el-table-column>
        <el-table-column prop="img" label="轮播图片" min-width="150">
          <template #default="scope">
            <!-- 如果当前行有图片URL，则显示<el-image>组件 -->
            <!-- 点击图片时弹出的预览列表中只包含这张图片 -->
            <el-image
                v-if="scope.row.img"
                :src="scope.row.img"
                :preview-src-list="[scope.row.img]"
                preview-teleported
                style="width: 100px; height: 70px; object-fit: cover;">
            </el-image>
            <span v-else>暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <!-- 当前页码改变时，直接调用load函数重新加载数据 -->
      <el-pagination
          @current-change="load"
          background
          layout="total, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"/>
    </div>

    <!-- 动态标题，如果data.form.id存在则为“编辑轮播图”，否则“新增轮播图” -->
    <el-dialog
        :title="data.form.id ? '编辑轮播图' : '新增轮播图'"
        width="30%"
        v-model="data.formVisible"
        :close-on-click-modal="false"
        destroy-on-close>
      <el-form
          ref="formRef"
          :model="data.form"
          :rules="data.rules"
          label-width="80px"
          style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="关联任务" prop="taskId">
          <el-select style="width: 100%" v-model="data.form.taskId" placeholder="请选择任务">
            <!-- 绑定data.form.taskId -->
            <el-option
                v-for="item in data.taskList"
                :key="item.id"
                :value="item.id"
                :label="item.name">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="轮播图片" prop="img">
          <!-- 图片上传接口 上传成功回调 -->
          <!-- 上传接口地址 -->
          <el-upload
              :action="baseUrl + '/files/upload'"
              :on-success="handleFileUpload"
              list-type="picture"
              :show-file-list="false"
          >
            <img
                v-if="data.form.img"
                style="width: 200px; height: 100px; border-radius: 5px; object-fit: cover;"
                :src="data.form.img"
                alt="">
            <div
                v-else
                style="width: 200px; height: 100px; border-radius: 5px; border: 1px dashed #ccc; display: flex; align-items: center; justify-content: center; cursor: pointer;">
              点击上传图片
            </div>
          </el-upload>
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
import { reactive, ref, onMounted } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const formRef = ref();
const baseUrl = import.meta.env.VITE_BASE_URL;


//rules：表单校验，确保 “必须选任务、必须传图片”，避免空数据提交
const data = reactive({
  pageNum: 1, //当前页
  pageSize: 10, //每页条数
  total: 0, //总条数
  formVisible: false, //新增/编辑弹窗
  form: { //轮播图表单（绑定任务ID、图片路径）
    taskId: null,
    img: ''
  },
  tableData: [], //轮播图列表
  taskList: [], //taskList：存储所有任务数据，用于新增/编辑时的下拉选择
  taskName: null, //任务名称搜索条件
  rules: { //表单校验规则 必填
    taskId: [
        { required: true, message: '请选择任务', trigger: 'change' },
    ],
    img: [
      { required: true, message: '请上传图片', trigger: 'blur' },
    ]
  }
});

// 上传成功回调
const handleFileUpload = (res) => {
  if (res.code === '200') {
    data.form.img = res.data; // 把图片路径赋值给表单
    ElMessage.success('上传成功');
  } else {
    ElMessage.error('上传失败：' + res.msg);
  }
};

// 加载任务列表（用于下拉框）
const loadTaskList = () => {
  request.get('/task/selectAll').then(res => {
    if (res.code === '200') {
      //成功后将数据赋值给data.taskList
      data.taskList = res.data || []; // 任务列表赋值给下拉框
    } else {
      ElMessage.error('加载任务列表失败');
    }
  }).catch(err => {
    ElMessage.error('加载任务列表失败：' + err.message);
  });
};


const load = () => {
  request.get('/carousel/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      taskName: data.taskName || undefined // 任务名称搜索条件
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []; // 轮播图列表（含taskName）
      data.total = res.data?.total || 0;
    } else {
      ElMessage.error('加载失败：' + res.msg);
    }
  }).catch(err => {
    ElMessage.error('加载失败：' + err.message);
  });
};

//新增
const handleAdd = () => {
  data.form = {
    taskId: null,
    img: ''
  };
  data.formVisible = true;
};

//编辑
//将选中行的数据（id,taskId,img）复制到data.form，打开弹窗
const handleEdit = (row) => {
  data.form = {
    id: row.id,
    taskId: row.taskId,
    img: row.img
  };
  data.formVisible = true;
};

//新增保存
const add = () => {
  request.post('/carousel/add', data.form).then(res => {
    if (res.code === '200') {
      load();
      ElMessage.success('新增成功');
      data.formVisible = false;
    } else {
      ElMessage.error('新增失败：' + res.msg);
    }
  }).catch(err => {
    ElMessage.error('新增失败：' + err.message);
  });
};

//编辑保存
const update = () => {
  request.put('/carousel/update', data.form).then(res => {
    if (res.code === '200') {
      load();
      ElMessage.success('修改成功');
      data.formVisible = false;
    } else {
      ElMessage.error('修改失败：' + res.msg);
    }
  }).catch(err => {
    ElMessage.error('修改失败：' + err.message);
  });
};

//弹窗保存 确保必填项（任务、图片）都填了才调用后端接口，减少后端无效请求
const save = () => {
  formRef.value.validate(valid => { // 先校验表单
    if (valid) { // 校验通过才提交
      data.form.id ? update() : add();
    }
  });
};

//删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' })
      .then(() => {
        request.delete('/carousel/delete/' + id).then(res => {
          if (res.code === '200') {
            load();
            ElMessage.success('删除成功');
          } else {
            ElMessage.error('删除失败：' + res.msg);
          }
        }).catch(err => {
          ElMessage.error('删除失败：' + err.message);
        });
      })
      .catch(() => {});
};

//重置搜索
const reset = () => {
  data.taskName = null;
  data.pageNum = 1;
  load();
};

//生命周期
onMounted(() => {
  loadTaskList(); //加载任务下拉框数据
  load(); //加载轮播图分页数据
});
</script>

<style scoped>
.el-tag {
  font-weight: bold;
}
</style>