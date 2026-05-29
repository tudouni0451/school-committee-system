<template>
  <div class="front-container">

    <!-- 查询区域卡片 -->
    <div class="card" style="margin-bottom: 5px;">
      <!-- v-model绑定到 data.name，用于存储搜索关键词 -->
      <el-input v-model="data.name" style="width: 300px; margin-right: 8px" placeholder="请输入技能名称查询" size="default"></el-input>
      <!-- 下拉选择框，绑定data.status，clearable可清空 -->
      <el-select v-model="data.status" style="width: 120px; margin-right: 8px" placeholder="状态" clearable size="default">
        <el-option label="启用" value="启用"></el-option>
        <el-option label="禁用" value="禁用"></el-option>
      </el-select>
      <el-button type="primary" @click="load" size="default">查询</el-button>
      <el-button type="info" style="margin: 0 8px" @click="reset" size="default">重置</el-button>
    </div>

    <!-- 表格卡片 -->
    <div class="card" style="margin-bottom: 5px;">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd" size="default">新增</el-button>
      </div>
      <!-- 数据源data.tableData，stripe斑马纹 -->
      <el-table :data="data.tableData" stripe style="width: 100%">
        <el-table-column prop="name" label="技能名称" width="200"></el-table-column>
        <!-- 内容过长时鼠标悬浮显示完整文本 -->
        <el-table-column prop="description" label="技能描述" min-width="400" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <!-- scope.row.status获取当前行的status值 -->
            <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'" class="status-tag" size="large">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="240">
          <template #default="scope">
            <!-- 点击传整行数据给handleEdit -->
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
                :type="scope.row.status === '启用' ? 'warning' : 'success'"
                @click="toggleStatus(scope.row)">
              {{ scope.row.status === '启用' ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger"  @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页卡片 -->
    <!-- v-model:page-size双向绑定data.pageSize，v-model:current-page绑定data.pageNum -->
    <div class="card">
      <el-pagination background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" small/>
    </div>

    <!-- 新增/编辑弹窗 -->
    <!-- 标题动态：有id则"编辑标签"，否则"新增标签" -->
    <el-dialog :title="data.form.id ? '编辑标签' : '新增标签'" width="450px" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 20px; padding-top: 10px" size="default">
        <el-form-item label="技能名称" prop="name">
          <el-input v-model="data.form.name" placeholder="例如：摄影、化妆、编舞等" size="default"></el-input>
        </el-form-item>
        <el-form-item label="技能描述" prop="description">
          <el-input type="textarea" v-model="data.form.description" rows="2" placeholder="请描述该技能的具体内容"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="data.form.status">
            <el-radio value="启用">启用</el-radio>
            <el-radio value="禁用">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false" size="default">取 消</el-button>
          <el-button type="primary" @click="save" size="default">保 存</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const formRef = ref();
const data = reactive({
  //分页相关
  pageNum: 1,
  pageSize: 10,
  total: 0,
  //搜索条件
  name: '',
  status: '',
  //技能列表数据
  tableData: [],
  //弹窗显示状态
  formVisible: false,
  form: {},
  rules: {
    name: [
      { required: true, message: '请输入技能名称', trigger: 'blur' }
    ],
    status: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ]
  }
});

const load = () => {
  let params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    name: data.name
  };
  if (data.status) {
    //如果data.status有值，则添加到参数中
    params.status = data.status;
  }
  request.get('/skill/selectPage', { params }).then(res => {
    //成功后提取list和total，赋给tableData和total
    data.tableData = res.data?.list || [];
    data.total = res.data?.total || 0;
  });
};
load();

//清空名称和状态筛选，重新加载数据
const reset = () => {
  data.name = '';
  data.status = '';
  load();
};

//重置表单对象为初始值 打开弹窗
const handleAdd = () => {
  data.form = {
    name: '',
    description: '',
    status: '启用'
  };
  data.formVisible = true;
};

//深拷贝当前行数据到data.form 打开弹窗
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

const toggleStatus = (row) => {
  const newStatus = row.status === '启用' ? '禁用' : '启用';
  ElMessageBox.confirm(`确认将技能"${row.name}"${newStatus}吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    request.put('/skill/update', {
      //请求体中只传id和status
      id: row.id,
      status: newStatus
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success(`${newStatus}成功`);
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      //如果data.form.id存在，发送PUT/skill/update（完整表单数据）
      if (data.form.id) {
        request.put('/skill/update', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('更新成功');
            data.formVisible = false;
            load();
          } else {
            ElMessage.error(res.msg);
          }
        });
      } else {
        //否则
        request.post('/skill/add', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('新增成功');
            data.formVisible = false;
            load();
          } else {
            ElMessage.error(res.msg);
          }
        });
      }
    }
  });
};

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后无法恢复，确定删除吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete('/skill/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功');
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};
</script>

<style scoped>
.front-container {
  background-color: #f8f8ff;
  min-height: 100%;
  width: 100%;
  padding: 10px;
  box-sizing: border-box;
}

.status-tag {
  font-size: 14px; /* 根据实际表格字体调整，常用 14px */
  line-height: 1.5;
}

.card {
  background-color: white;
  border-radius: 5px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 15px;
  width: 100%;
  box-sizing: border-box;
}

.el-tag--warning {
  color: orange;
  background-color: #fff2de;
}

</style>