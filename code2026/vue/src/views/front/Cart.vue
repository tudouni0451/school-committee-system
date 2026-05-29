<template>
  <div class="front-container">
    <div class="card" style="padding: 20px">
      <div>
        <el-table :data="data.tableData" stripe @selection-change="handleSelectionChange" style="width: 100%">
          <el-table-column type="selection" width="55" />
          <el-table-column label="任务图片" width="80">
            <template #default="scope">
              <img style="width: 50px; height: 50px; object-fit: cover; border-radius: 5px;" :src="scope.row.taskImg" alt="">
            </template>
          </el-table-column>
          <el-table-column label="任务名称" prop="taskName" min-width="120"></el-table-column>
          <el-table-column label="工作内容" prop="taskListContent" min-width="150">
            <template #default="scope">
              <span v-if="scope.row.taskListContent">{{ scope.row.taskListContent }}</span>
              <span v-else style="color: #999;">-</span>
            </template>
          </el-table-column>
          <el-table-column label="所需技能" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.skillName" type="success" size="small">{{ scope.row.skillName }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="工作量" width="100">
            <template #default="scope">
              <span v-if="scope.row.workloadHours">{{ scope.row.workloadHours }} 小时</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="100">
            <template #default="scope">
              <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div style="text-align: right; margin-top: 20px">
        <el-button @click="addOrder" type="danger" :disabled="data.selectedRows.length === 0">
          立即选择任务 ({{ data.selectedRows.length }})
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, onMounted } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const formRef = ref();
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  formVisible: false,
  form: {},
  tableData: [],
  selectedRows: [],
  rules: {
    name: [
      { required: true, message: '请输入名称', trigger: 'blur' },
    ]
  }
});

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  data.selectedRows = selection;
  console.log('当前选中的行:', selection);
};

// 提交订单
const addOrder = () => {
  if (!data.selectedRows || data.selectedRows.length === 0) {
    ElMessage.warning('请先选择要申请的任务');
    return;
  }

  // 转换数据格式
  const cartList = data.selectedRows.map(item => ({
    taskId: item.taskId,
    taskListId: item.taskListId,  // 关键：传递清单ID
    taskName: item.taskName,
    taskImg: item.taskImg
  }));

  console.log('选中的购物车项:', data.selectedRows);
  console.log('转换后的数据:', cartList);

  // 提交订单
  request.post('/orders/add', {
    parentId: data.user.id,
    cartList: cartList
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('任务申请成功');
      // 删除选中的购物车项
      const deletePromises = data.selectedRows.map(item =>
          request.delete('/cart/delete/' + item.id)
      );
      Promise.all(deletePromises).then(() => {
        load();
      }).catch(() => {
        load();
      });
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 加载购物车列表（需要修改查询，获取清单详细信息）
const load = () => {
  request.get('/cart/selectAll', {
    params: {
      parentId: data.user.id
    }
  }).then(res => {
    // 需要为每个购物车项补充清单信息
    const cartItems = res.data || [];
    // 如果有 taskListId，需要查询清单详情
    const promises = cartItems.map(async (item) => {
      if (item.taskListId) {
        const taskListRes = await request.get(`/taskList/selectById/${item.taskListId}`);
        if (taskListRes.code === '200' && taskListRes.data) {
          item.taskListContent = taskListRes.data.content;
          item.skillName = taskListRes.data.skillName;
          item.workloadHours = taskListRes.data.workloadHours;
        }
      }
      return item;
    });

    Promise.all(promises).then(() => {
      data.tableData = cartItems;
    });
  });
};

// 删除购物车项
const handleDelete = (id) => {
  ElMessageBox.confirm('您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/cart/delete/' + id).then(res => {
      if (res.code === '200') {
        load();
        ElMessage.success('操作成功');
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

// 初始化加载
onMounted(() => {
  load();
});
</script>

<style scoped>
.front-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>