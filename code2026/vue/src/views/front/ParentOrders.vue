<template>
  <div class="front-container">
    <!-- 搜索区域（仅订单选项卡显示） -->
    <div style="margin-bottom: 10px;" v-if="data.activeTab === 'orders'">
      <el-input v-model="data.taskName" style="width: 300px; margin-right: 10px" placeholder="请输入任务名称查询"></el-input>
      <el-button type="primary" size="small" @click="loadOrders">查询</el-button>
    </div>
    <!-- 选项卡 -->
    <el-tabs v-model="data.activeTab" @tab-click="handleTabClick">
      <!-- 我的任务单选项卡 -->
      <el-tab-pane label="我的任务单" name="orders">
        <div class="card">
          <el-table
              :data="data.ordersTable"
              stripe
              :cell-style="{'backgroundColor': '#e8efff'}"
              default-expand-all
              style="width: 100%"
              border
          >
            <el-table-column type="expand" width="30">
              <template #default="props">
                <div style="padding: 10px; background-color: #f9f9f9;">
                  <el-table :data="props.row.orderDetailList" border style="width: 100%">
                    <el-table-column label="任务图片" width="100">
                      <template #default="scope">
                        <img :src="scope.row.taskImg" alt="" style="width: 50px; height: 50px; object-fit: cover; border-radius: 5px;">
                      </template>
                    </el-table-column>
                    <el-table-column label="任务名称" prop="taskName" show-overflow-tooltip min-width="120"></el-table-column>
                    <!-- 清单内容 -->
                    <el-table-column label="工作内容" min-width="150">
                      <template #default="scope">
                        <span v-if="scope.row.taskListContent">{{ scope.row.taskListContent }}</span>
                        <span v-else style="color: #999;">-</span>
                      </template>
                    </el-table-column>
                    <!-- 所需技能 -->
                    <el-table-column label="所需技能" width="120">
                      <template #default="scope">
                        <el-tag v-if="scope.row.skillName" type="success" size="small">{{ scope.row.skillName }}</el-tag>
                        <span v-else style="color: #999;">-</span>
                      </template>
                    </el-table-column>
                    <!-- 工作量 -->
                    <el-table-column label="工作量" width="100">
                      <template #default="scope">
                        <span v-if="scope.row.workloadHours">{{ scope.row.workloadHours }} 小时</span>
                        <span v-else style="color: #999;">-</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="提交状态" width="100">
                      <template #default="scope">
                        <el-tag type="warning" v-if="scope.row.submitStatus === '待审批'">待审批</el-tag>
                        <el-tag type="success" v-else-if="scope.row.submitStatus === '已通过'">已通过</el-tag>
                        <el-tag type="danger" v-else-if="scope.row.submitStatus === '已驳回'">已驳回</el-tag>
                        <span v-else>未提交</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="140">
                      <template #default="scope">
                        <!-- 如果已通过，不再显示任务提交按钮，改为提示 -->
                        <span v-if="props.row.status === '已通过' && !scope.row.submitStatus" style="color: #909399;">请在“任务提交”中提交</span>
                        <el-button v-else-if="props.row.status === '已通过' && (scope.row.submitStatus === '待审批' || scope.row.submitStatus === '已驳回')" type="warning" size="small" @click="handleUpdateTask(scope.row)">修改提交</el-button>
                        <span v-else-if="props.row.status === '已通过' && scope.row.submitStatus === '已通过'"><el-tag type="success" size="small">已通过</el-tag></span>
                        <el-button v-else-if="props.row.status === '已完成'" type="success" size="small" @click="handleAddComment(scope.row)">评价</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="任务状态" min-width="100">
              <template #default="scope">
                <el-tag type="danger" class="status-tag" v-if="scope.row.status === '已取消'">已取消</el-tag>
                <el-tag type="warning" class="status-tag" v-if="scope.row.status === '待审核'">待审核</el-tag>
                <el-tag type="success" class="status-tag" v-if="scope.row.status === '已通过'">已通过</el-tag>
                <el-tag type="success" class="status-tag" v-if="scope.row.status === '已完成'">已完成</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="选择时间" min-width="160"></el-table-column>
            <el-table-column label="操作" align="center" width="100">
              <template #default="scope">
                <el-button @click="cancel(scope.row)" type="danger" size="small" v-if="scope.row.status === '待审核'">取消</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div style="margin-top: 20px; text-align: right;">
            <el-pagination @current-change="loadOrders" background layout="total, prev, pager, next" v-model:page-size="data.ordersPageSize" v-model:current-page="data.ordersPageNum" :total="data.ordersTotal"/>
          </div>
        </div>
      </el-tab-pane>

      <!-- 我的分配选项卡 -->
      <el-tab-pane label="任务提交" name="assign">
        <div class="card">
          <el-table
              :key="data.tableKey"
              :data="data.assignList"
              stripe
              border
              style="width: 100%"
          >
            <el-table-column prop="taskName" label="任务名称" min-width="80" show-overflow-tooltip></el-table-column>
            <el-table-column prop="taskListContent" label="工作内容" min-width="160" show-overflow-tooltip></el-table-column>
            <el-table-column prop="skillName" label="所需技能" width="120">
              <template #default="scope">
                <el-tag type="success" size="small">{{ scope.row.skillName || '未指定' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="assignedWorkload" label="工作量（小时）" width="180">
              <template #default="scope">
                <span style="font-size: 14px;">{{ scope.row.assignedWorkload }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag
                    :type="scope.row.submitStatus === '已通过' ? 'success' : 'warning'"
                    size="small"
                >
                  {{ scope.row.submitStatus === '已通过' ? '已完成' : '进行中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="300" align="center">
              <template #default="scope">
                <div style="display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; align-items: center;">

                  <!-- 如果已有取消申请且为待审核，只显示“申请中”标签 -->
                  <template v-if="scope.row.cancelApplyStatus === '待审核'">
                    <el-tag type="warning" size="small" class="action-item">申请中</el-tag>
                  </template>

                  <!-- 没有取消申请时，根据递交状态显示不同按钮 -->
                  <template v-else>
                    <!-- 已完成的任务不再显示任何操作 -->
                    <template v-if="scope.row.status === '已完成'">
                      <el-tag type="success" size="small" class="action-item">已完成</el-tag>
                    </template>

                    <!-- 未完成且没有取消申请时 -->
                    <template v-else>
                      <!-- 未提交 / 已驳回：显示提交任务按钮（以及取消申请按钮） -->
                      <template v-if="!scope.row.submitStatus || scope.row.submitStatus === '已驳回'">
                        <el-button type="success" size="small" class="action-item" @click="handleAssignSubmit(scope.row)">提交任务</el-button>
                        <!-- 取消申请按钮（仅当没有提交记录或提交状态为已驳回且没有等待中的取消申请时） -->
                        <el-button
                            type="danger"
                            size="small"
                            class="action-item"
                            @click="showCancelApplyDialog(scope.row)"
                        >取消申请</el-button>
                      </template>

                      <!-- 待审批状态：显示等待标签 -->
                      <template v-else-if="scope.row.submitStatus === '待审批'">
                        <el-tag type="warning" size="small" class="action-item">待审核</el-tag>
                      </template>

                      <!-- 已通过状态：显示已通过标签 -->
                      <template v-else-if="scope.row.submitStatus === '已通过'">
                        <el-tag type="success" size="small" class="action-item">已通过</el-tag>
                      </template>
                    </template>
                  </template>

                </div>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; text-align: right;" v-if="data.assignTotal > data.assignPageSize">
            <el-pagination @current-change="loadAssignList" background layout="total, prev, pager, next" v-model:page-size="data.assignPageSize" v-model:current-page="data.assignPageNum" :total="data.assignTotal"/>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 评价弹窗 -->
    <el-dialog title="评价信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="评分" prop="score">
          <el-rate show-score allow-half v-model="data.form.score"></el-rate>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="3" v-model="data.form.content" autocomplete="off" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button size="small" @click="data.formVisible = false">取 消</el-button>
          <el-button size="small" type="primary" @click="save">保 存</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog :title="data.isUpdate ? '修改提交' : '任务提交'" width="500px" v-model="data.taskSubmitVisible" :close-on-click-modal="false">
      <el-form :model="data.taskForm" label-width="80px">
        <el-form-item label="完成内容">
          <el-input type="textarea" :rows="5" v-model="data.taskForm.content" placeholder="请描述任务完成情况"></el-input>
        </el-form-item>
        <el-form-item label="图片证明">
          <el-upload
              action="http://localhost:9090/files/upload"
              :on-success="handleUploadSuccess"
              multiple
              list-type="picture"
          >
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
          <div v-if="data.taskForm.images" class="upload-tip">
            已上传图片
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button size="small" @click="data.taskSubmitVisible = false">取 消</el-button>
          <el-button size="small" type="primary" @click="submitTask">提 交</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配任务提交弹窗 -->
    <el-dialog title="提交任务反馈" width="500px" v-model="data.assignSubmitVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.assignSubmitForm" label-width="80px">
        <el-form-item label="完成内容">
          <el-input type="textarea" :rows="5" v-model="data.assignSubmitForm.content" placeholder="请描述任务完成情况"></el-input>
        </el-form-item>
        <el-form-item label="图片证明">
          <el-upload
              action="http://localhost:9090/files/upload"
              :on-success="handleAssignUploadSuccess"
              multiple
              list-type="picture"
          >
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
          <div v-if="data.assignSubmitForm.images" class="upload-tip">
            已上传图片
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button size="small" @click="data.assignSubmitVisible = false">取 消</el-button>
          <el-button size="small" type="primary" @click="submitAssignTask">提 交</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 取消申请弹窗 -->
    <el-dialog title="取消申请" v-model="data.cancelDialogVisible" width="400px">
      <el-form>
        <el-form-item label="取消原因">
          <el-input type="textarea" v-model="data.cancelReason" rows="3" placeholder="请说明取消原因"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="data.cancelDialogVisible = false">取 消</el-button>
        <el-button size="small" type="primary" @click="submitCancelApply">提 交</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, watch } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const formRef = ref();
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  // 订单相关
  ordersPageNum: 1,
  ordersPageSize: 5,
  ordersTotal: 0,
  ordersTable: [],
  taskName: null,
  // 分配任务相关
  activeTab: 'orders',
  assignList: [],
  assignPageNum: 1,
  assignPageSize: 10,
  assignTotal: 0,
  // 强制刷新表格的 key
  tableKey: 0,
  // 取消申请相关
  cancelDialogVisible: false,
  currentCancelRow: null,
  cancelReason: '',
  // 分配任务提交相关
  assignSubmitVisible: false,
  currentAssignRow: null,
  assignSubmitForm: {
    content: '',
    images: ''
  },
  // 其他
  formVisible: false,
  form: {},
  currentSubmitId: null,
  isUpdate: false,
  taskSubmitVisible: false,
  taskForm: {
    content: '',
    images: ''
  },
  rules: {
    score: [
      {required: true, message: '请输入评分', trigger: 'change'},
    ],
    content: [
      {required: true, message: '请输入内容', trigger: 'blur'},
    ],
  }
});

// ========== 订单相关方法 ==========
const handleUpdateTask = (row) => {
  request.get('/submit/selectAll', {
    params: {
      orderId: row.orderId,
      taskId: row.taskId
    }
  }).then(res => {
    if (res.data && res.data.length > 0) {
      const submit = res.data[0];
      data.currentSubmitId = submit.id;
      data.taskForm = {
        content: submit.content,
        images: submit.img || ''
      };
      data.currentTask = row;
      data.isUpdate = true;
      data.taskSubmitVisible = true;
    }
  });
};

const handleAddTask = (row) => {
  data.currentTask = row;
  data.taskForm = {content: '', images: ''};
  data.taskSubmitVisible = true;
};

const handleUploadSuccess = (res) => {
  if (res.code === '200') {
    if (data.taskForm.images) {
      data.taskForm.images += ',' + res.data;
    } else {
      data.taskForm.images = res.data;
    }
    ElMessage.success('上传成功');
  }
};

const submitTask = () => {
  if (!data.taskForm.content) {
    ElMessage.warning('请填写完成内容');
    return;
  }
  if (data.isUpdate) {
    request.put('/submit/update', {
      id: data.currentSubmitId,
      content: data.taskForm.content,
      img: data.taskForm.images,
      status: '待审批'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('修改成功，等待教师审批');
        data.taskSubmitVisible = false;
        data.isUpdate = false;
        loadOrders();
      } else {
        ElMessage.error(res.msg);
      }
    });
  } else {
    request.post('/submit/add', {
      taskId: data.currentTask.taskId,
      parentId: data.user.id,
      orderId: data.currentTask.orderId,
      content: data.taskForm.content,
      img: data.taskForm.images,
      status: '待审批'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('提交成功，等待教师审核');
        data.taskSubmitVisible = false;
        loadOrders();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }
};

// 加载订单列表
const loadOrders = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.ordersPageNum,
      pageSize: data.ordersPageSize,
      parentId: data.user.id,
      taskName: data.taskName
    }
  }).then(res => {
    data.ordersTable = res.data?.list;
    data.ordersTotal = res.data?.total;
  });
};

// ========== 分配任务相关 ==========
// 加载分配任务列表
const loadAssignList = () => {
  console.log('loadAssignList called');
  request.get('/parent/task/assignList', {
    params: {
      parentId: data.user.id,
      pageNum: data.assignPageNum,
      pageSize: data.assignPageSize
    }
  }).then(res => {
    console.log('assign list response:', res);
    if (res.code === '200') {
      data.assignList = res.data || [];
      data.tableKey += 1;
      console.log('assignList after assignment:', data.assignList);
    } else {
      ElMessage.error('加载分配任务失败：' + res.msg);
    }
  });
};

// 分配任务提交
const handleAssignSubmit = (row) => {
  console.log('点击提交任务，分配记录ID:', row.id);
  data.currentAssignRow = row;
  data.assignSubmitForm = {content: '', images: ''};
  data.assignSubmitVisible = true;
};

const handleAssignUploadSuccess = (res) => {
  if (res.code === '200') {
    if (data.assignSubmitForm.images) {
      data.assignSubmitForm.images += ',' + res.data;
    } else {
      data.assignSubmitForm.images = res.data;
    }
    ElMessage.success('上传成功');
  }
};

const submitAssignTask = () => {
  if (!data.assignSubmitForm.content) {
    ElMessage.warning('请填写完成内容');
    return;
  }
  console.log('提交任务参数:', {
    taskAssignId: data.currentAssignRow.id,
    parentId: data.user.id,
    content: data.assignSubmitForm.content,
    images: data.assignSubmitForm.images
  });
  request.post('/taskSubmit/add', {
    taskAssignId: data.currentAssignRow.id,
    parentId: data.user.id,
    content: data.assignSubmitForm.content,
    images: data.assignSubmitForm.images
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('提交成功，等待教师审核');
      data.assignSubmitVisible = false;
      loadAssignList(); // 刷新列表
    } else {
      ElMessage.error('提交失败：' + res.msg);
    }
  });
};

// ========== 取消申请相关 ==========
const showCancelApplyDialog = (row) => {
  data.currentCancelRow = row;
  data.cancelReason = '';
  data.cancelDialogVisible = true;
};

const submitCancelApply = () => {
  if (!data.cancelReason) {
    ElMessage.warning('请输入取消原因');
    return;
  }
  request.post('/cancelApply/add', {
    taskAssignId: data.currentCancelRow.id,
    parentId: data.user.id,
    reason: data.cancelReason
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('申请已提交，等待教师审核');
      data.cancelDialogVisible = false;
      loadAssignList();
    } else {
      ElMessage.error('提交失败：' + res.msg);
    }
  });
};

// ========== 其他通用方法 ==========
const cancel = (row) => {
  ElMessageBox.confirm('您确认取消任务申请吗?', '二次确认', {type: 'warning'}).then(() => {
    data.form = row;
    data.form.status = '已取消';
    update();
  }).catch(() => {
  });
};

const update = () => {
  request.put('/orders/update', data.form).then(res => {
    if (res.code === '200') {
      loadOrders();
      ElMessage.success('操作成功');
      data.formVisible = false;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const handleAddComment = (row) => {
  request.get('/comment/selectAll', {
    params: {
      orderId: row.orderId,
      taskId: row.taskId
    }
  }).then(res => {
    data.form = res.data?.length > 0 ? res.data[0] : {orderId: row.orderId, taskId: row.taskId, parentId: data.user.id};
    data.formVisible = true;
  });
};

const addComment = () => {
  request.post('/comment/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      data.formVisible = false;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const updateComment = () => {
  request.put('/comment/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      data.formVisible = false;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? updateComment() : addComment();
    }
  });
};

const handleTabClick = () => {
  console.log('tab clicked');
};

watch(() => data.activeTab, (newVal) => {
  console.log('activeTab changed to:', newVal);
  if (newVal === 'assign' && data.assignList.length === 0) {
    loadAssignList();
  }
});

const getAssignStatusType = (row) => {
  return 'warning';
};
const getAssignStatusText = (row) => {
  return '进行中';
};

// 初始化加载订单
loadOrders();
</script>

<style scoped>
.front-container {
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}

:deep(.el-table) {
  font-size: 14px;
  width: 100%;
}

:deep(.el-table th) {
  font-size: 15px;
  font-weight: bold;
  background-color: #f5f7fa;
}

:deep(.el-table td) {
  font-size: 14px;
  padding: 8px 0;
}

/* 统一表格内操作按钮的宽度和样式 */
:deep(.el-table .el-button--small) {
  width: 80px;
  padding: 6px 0;
  text-align: center;
  white-space: nowrap;
  box-sizing: border-box;
}

/* 确保操作列按钮容器垂直居中 */
:deep(.el-table .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

/* 我的分配操作列统一元素样式：固定宽高、居中 */
.action-item {
  width: 80px;
  height: 32px;
  line-height: 32px;
  text-align: center;
  box-sizing: border-box;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  margin: 0;
  padding: 0;
}

/* 覆盖按钮默认内边距，确保高度一致 */
:deep(.el-button.action-item) {
  padding: 0;
}

/* 覆盖标签默认内边距和行高 */
:deep(.action-item.el-tag) {
  padding: 0;
  line-height: 32px;
}

/* 标签样式微调 */
.el-tag {
  font-weight: bold;
  font-size: 13px;
  padding: 4px 10px;
  line-height: 1.4;
}

.el-tag--warning {
  color: orange;
  background-color: #fff2de;
}

.status-tag {
  font-size: 14px;
  padding: 6px 14px;
}

.card {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 15px;
  width: 100%;
  box-sizing: border-box;
}

.upload-tip {
  font-size: 13px;
  color: #67c23a;
  margin-top: 5px;
}

.el-pagination {
  justify-content: flex-end;
}
</style>