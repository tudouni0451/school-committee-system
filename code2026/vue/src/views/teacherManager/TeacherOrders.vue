<template>
  <div class="front-container">
    <el-tabs v-model="data.activeTab" @tab-click="handleTabClick">
      <!-- 自选任务申请选项卡 -->
      <el-tab-pane label="自选任务申请" name="order">
        <!-- 搜索区域 -->
        <div style="margin-bottom: 20px;">
          <el-input clearable @clear="loadOrderList" v-model="data.orderParentName" style="width: 300px; height: 40px; margin-right: 10px" placeholder="请输入家长名称查询"></el-input>
          <el-button style="height: 40px" type="primary" @click="loadOrderList">查 询</el-button>
          <el-button type="info" style=" height: 40px; margin: 0 10px" @click="resetOrder">重 置</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px">
          <el-table :data="data.orderTableData" stripe :cell-style="{'backgroundColor': '#e8efff'}" default-expand-all>
            <el-table-column type="expand">
              <template #default="props">
                <div style="padding: 10px; background-color: #f9f9f9;">
                  <el-table :data="props.row.orderDetailList" border style="width: 100%">
                    <el-table-column label="任务图片" width="100">
                      <template #default="scope">
                        <img :src="scope.row.taskImg" alt="" style="width: 50px; height: 50px; object-fit: cover; border-radius: 5px;">
                      </template>
                    </el-table-column>
                    <el-table-column label="任务名称" prop="taskName" min-width="120" show-overflow-tooltip></el-table-column>
                    <el-table-column label="工作内容" prop="taskListContent" min-width="150" show-overflow-tooltip>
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
                    <el-table-column label="提交状态" width="100">
                      <template #default="scope">
                        <el-tag type="warning" v-if="scope.row.submitStatus === '待审批'">待审批</el-tag>
                        <el-tag type="success" v-else-if="scope.row.submitStatus === '已通过'">已通过</el-tag>
                        <el-tag type="danger" v-else-if="scope.row.submitStatus === '已驳回'">已驳回</el-tag>
                        <span v-else>未提交</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="120">
                      <template #default="scope">
                        <el-button
                            v-if="props.row.status === '已通过' && scope.row.submitStatus"
                            type="primary"
                            size="small"
                            @click="viewSubmitByDetail(scope.row, props.row.id)"
                        >查看提交</el-button>
                        <span v-else-if="props.row.status === '已通过' && !scope.row.submitStatus">未提交</span>
                        <span v-else>-</span>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="parentName" label="家长" min-width="100"></el-table-column>
            <el-table-column prop="status" label="任务状态" width="100">
              <template #default="scope">
                <el-tag type="danger" class="status-tag" v-if="scope.row.status === '已取消'">已取消</el-tag>
                <el-tag type="warning" class="status-tag" v-if="scope.row.status === '待审核'">待审核</el-tag>
                <el-tag type="success" class="status-tag" v-if="scope.row.status === '已通过'">已通过</el-tag>
                <el-tag type="success" class="status-tag" v-if="scope.row.status === '已完成'">已完成</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="申请时间" min-width="160"></el-table-column>
            <el-table-column label="任务操作" align="center" width="120">
              <template #default="scope">
                <div style="display: flex; justify-content: center; gap: 8px;">
                  <el-button
                      v-if="scope.row.status === '待审核'"
                      type="success"
                      size="small"
                      @click="passed(scope.row)"
                  >同意</el-button>
                  <el-button
                      v-if="scope.row.status === '待审核'"
                      type="danger"
                      size="small"
                      @click="reject(scope.row)"
                  >驳回</el-button>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="删除" align="center" width="80">
              <template #default="scope">
                <el-button type="danger" size="small" @click="handleDeleteOrder(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="card">
          <el-pagination @current-change="loadOrderList" background layout="total, prev, pager, next" v-model:page-size="data.orderPageSize" v-model:current-page="data.orderPageNum" :total="data.orderTotal"/>
        </div>
      </el-tab-pane>

      <!-- 取消申请选项卡 -->
      <el-tab-pane label="分配任务申请" name="cancel">
        <!-- 搜索区域 -->
        <div style="margin-bottom: 20px;">
          <el-input clearable @clear="loadCancelList" v-model="data.cancelParentName" style="width: 300px; height: 40px; margin-right: 10px" placeholder="请输入家长名称查询"></el-input>
          <el-button style="height: 40px" type="primary" @click="loadCancelList">查 询</el-button>
          <el-button type="info" style=" height: 40px; margin: 0 10px" @click="resetCancel">重 置</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px">
          <el-table :key="data.cancelTableKey" :data="data.cancelTableData" stripe :cell-style="{'backgroundColor': '#e8efff'}" default-expand-all style="width: 100%">
            <el-table-column type="expand">
              <template #default="props">
                <div style="padding: 10px">
                  <el-table :data="[props.row]" border>
                    <el-table-column label="任务图片" width="150">
                      <template #default="scope">
                        <img :src="scope.row.taskImg" style="width:50px; height:50px; object-fit: cover;" v-if="scope.row.taskImg">
                        <span v-else>家长已取消</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="任务名称" min-width="150">
                      <template #default="scope">
                        {{ scope.row.taskName || '家长已取消' }}
                      </template>
                    </el-table-column>
                    <el-table-column label="任务清单" min-width="150">
                      <template #default="scope">
                        {{ scope.row.taskListContent || '家长已取消' }}
                      </template>
                    </el-table-column>
                    <el-table-column label="所需技能" width="120">
                      <template #default="scope">
                        {{ scope.row.skillName || '家长已取消' }}
                      </template>
                    </el-table-column>
                    <el-table-column label="工作量" width="100">
                      <template #default="scope">
                        {{ scope.row.workloadHours ? scope.row.workloadHours + ' 小时' : '家长已取消' }}
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="parentName" label="家长" width="80"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getCancelStatusType(scope.row.status)" class="status-tag">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="applyTime" label="申请时间" width="160">
              <template #default="scope">
                {{ formatDateTime(scope.row.applyTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="180">
              <template #default="scope">
                <el-button
                    v-if="scope.row.status === '待审核'"
                    type="success"
                    size="small"
                    @click="handleApprove(scope.row)"
                >通过</el-button>
                <el-button
                    v-if="scope.row.status === '待审核'"
                    type="danger"
                    size="small"
                    @click="handleReject(scope.row)"
                >驳回</el-button>
                <el-button
                    v-if="scope.row.status === '已通过'"
                    type="primary"
                    size="small"
                    @click="redirectToTask(scope.row)"
                >重新分配</el-button>
                <span v-else-if="scope.row.status === '已驳回'">已驳回</span>
              </template>
            </el-table-column>
            <el-table-column label="取消原因" align="center" width="120">
              <template #default="scope">
                <el-button type="info" size="small" @click="viewReason(scope.row)">查看原因</el-button>
              </template>
            </el-table-column>
            <el-table-column label="删除" align="center" width="100">
              <template #default="scope">
                <el-button type="danger" size="small" @click="handleDeleteCancel(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div style="margin-top: 20px; text-align: right;">
            <el-pagination
                @current-change="loadCancelList"
                background
                layout="total, prev, pager, next"
                v-model:page-size="data.cancelPageSize"
                v-model:current-page="data.cancelPageNum"
                :total="data.cancelTotal"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 查看取消原因弹窗 -->
    <el-dialog title="取消原因" width="500px" v-model="data.reasonVisible" :close-on-click-modal="false" destroy-on-close>
      <div v-if="data.currentReason">
        <div style="margin-bottom: 15px">
          <span style="font-weight: bold">取消原因：</span>
          <div style="background-color: #f5f5f5; padding: 10px; border-radius: 5px; margin-top: 5px">
            {{ data.currentReason }}
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.reasonVisible = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 审核取消申请弹窗 -->
    <el-dialog title="审核取消申请" width="500px" v-model="data.reviewVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form>
        <el-form-item label="审核回复">
          <el-input type="textarea" v-model="data.replyReason" rows="3" placeholder="请输入审核意见"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.reviewVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitReview">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 提交内容查看弹窗（自选任务申请） -->
    <el-dialog title="任务提交详情" width="600px" v-model="data.submitVisible">
      <div v-if="data.currentSubmit">
        <div style="margin-bottom: 15px">
          <span style="font-weight: bold">任务名称：</span>{{ data.currentSubmit.taskName }}
        </div>
        <div v-if="data.currentSubmit.taskListContent" style="margin-bottom: 15px">
          <span style="font-weight: bold">工作内容：</span>{{ data.currentSubmit.taskListContent }}
        </div>
        <div style="margin-bottom: 15px">
          <span style="font-weight: bold">完成内容：</span>
          <div style="background-color: #f5f5f5; padding: 10px; border-radius: 5px; margin-top: 5px">
            {{ data.currentSubmit.content }}
          </div>
        </div>
        <div v-if="data.currentSubmit.img">
          <span style="font-weight: bold">图片证明：</span>
          <div style="margin-top: 10px">
            <img v-for="img in data.currentSubmit.img.split(',')"
                 :src="img" style="width: 100px; height: 100px; margin-right: 10px; border-radius: 5px">
          </div>
        </div>

        <!-- 审核区域 -->
        <div v-if="data.currentSubmit.status === '待审批'" style="margin-top: 20px; border-top: 1px solid #ddd; padding-top: 20px">
          <el-form :model="data.reviewForm" label-width="80px">
            <el-form-item label="评分">
              <el-rate show-score allow-half v-model="data.reviewForm.score"></el-rate>
            </el-form-item>
            <el-form-item label="教师评语">
              <el-input type="textarea" :rows="3" v-model="data.reviewForm.teacherComment" placeholder="请输入评语"></el-input>
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.submitVisible = false">关 闭</el-button>
          <el-button v-if="data.currentSubmit?.status === '待审批'" type="success" @click="reviewSubmit('通过')">通过</el-button>
          <el-button v-if="data.currentSubmit?.status === '待审批'" type="danger" @click="reviewSubmit('驳回')">驳回</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter } from "vue-router";

const router = useRouter();

const data = reactive({
  // 选项卡
  activeTab: 'order', // 默认显示自选任务申请

  // 自选任务申请相关
  orderPageNum: 1,
  orderPageSize: 5,
  orderTotal: 0,
  orderTableData: [],
  orderParentName: null,
  // 取消申请相关
  cancelPageNum: 1,
  cancelPageSize: 10,
  cancelTotal: 0,
  cancelTableData: [],
  cancelTableKey: 0,
  cancelParentName: "",
  reasonVisible: false,
  currentReason: "",
  reviewVisible: false,
  currentRow: null,
  replyReason: "",
  actionType: "", // 'approve' 或 'reject'
  // 提交内容查看
  submitVisible: false,
  currentSubmit: null,
  reviewForm: {
    score: 5,
    teacherComment: ''
  },
});

// ========== 自选任务申请相关方法 ==========
const loadOrderList = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.orderPageNum,
      pageSize: data.orderPageSize,
      parentName: data.orderParentName
    }
  }).then(res => {
    data.orderTableData = res.data?.list || [];
    data.orderTotal = res.data?.total || 0;
  });
};

// 格式化日期时间：将 "2026-05-03T14:16:20" 转换为 "2026-05-03 14:16:20"
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '';
  // 去掉 T 并截取毫秒部分（如果存在）
  return dateTimeStr.replace('T', ' ').split('.')[0];
};

const resetOrder = () => {
  data.orderParentName = null;
  data.orderPageNum = 1;
  loadOrderList();
};

const passed = (row) => {
  ElMessageBox.confirm('确认通过该家长的任务申请吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.put('/orders/review', {
      id: row.id,
      status: '已通过'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        loadOrderList();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

const reject = (row) => {
  ElMessageBox.prompt('请输入驳回原因', '驳回申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '请填写驳回原因（可选）'
  }).then(({ value }) => {
    request.put('/orders/review', {
      id: row.id,
      status: '已驳回',
      rejectReason: value || ''
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('已驳回申请');
        loadOrderList();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {
    ElMessage.info('已取消操作');
  });
};

const handleDeleteOrder = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        loadOrderList();
        ElMessage.success('操作成功');
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

const viewSubmitByDetail = (detail, orderId) => {
  // 检查是否有 task_assign_id
  if (!detail.task_assign_id) {
    ElMessage.warning('未找到关联的分配记录');
    return;
  }
  // 调用新接口，根据 task_assign_id 查询提交记录
  request.get('/taskSubmit/selectByTaskAssignId', {
    params: { taskAssignId: detail.task_assign_id }
  }).then(res => {
    if (res.code === '200' && res.data && res.data.length > 0) {
      // 取第一条提交记录（通常一个任务清单只有一个有效提交）
      const submit = res.data[0];
      data.currentSubmit = {
        id: submit.id,
        content: submit.content,
        img: submit.images,
        status: submit.status,
        score: submit.score,
        teacherComment: submit.teacherComment,
        taskName: detail.taskName,           // 从 detail 中取
        taskListContent: detail.taskListContent,
        skillName: detail.skillName,
        workloadHours: detail.workloadHours
      };
      data.submitVisible = true;
    } else {
      ElMessage.warning('暂无提交内容');
    }
  }).catch(() => {
    ElMessage.error('查询提交记录失败');
  });
};

const reviewSubmit = (action) => {
  if (!data.reviewForm.teacherComment) {
    ElMessage.warning('请输入教师评语');
    return;
  }
  ElMessageBox.confirm(`确认${action}该任务吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    request.put('/submit/update', {
      id: data.currentSubmit.id,
      status: action === '通过' ? '已通过' : '已驳回',
      teacherComment: data.reviewForm.teacherComment,
      score: data.reviewForm.score
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        data.submitVisible = false;
        loadOrderList(); // 刷新自选任务列表
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

// ========== 取消申请相关方法 ==========
const loadCancelList = () => {
  request.get("/cancelApply/teacher/list", {
    params: {
      parentName: data.cancelParentName || undefined,
      pageNum: data.cancelPageNum,
      pageSize: data.cancelPageSize,
    },
  }).then((res) => {
    if (res.code === "200") {
      data.cancelTableData = res.data?.list || [];
      data.cancelTotal = res.data?.total || 0;
      data.cancelTableKey += 1;
    } else {
      ElMessage.error("加载失败：" + res.msg);
    }
  });
};

const resetCancel = () => {
  data.cancelParentName = "";
  data.cancelPageNum = 1;
  loadCancelList();
};

const getCancelStatusType = (status) => {
  switch (status) {
    case "待审核": return "warning";
    case "已通过": return "success";
    case "已驳回": return "danger";
    default: return "info";
  }
};

const viewReason = (row) => {
  data.currentReason = row.reason;
  data.reasonVisible = true;
};

const handleApprove = (row) => {
  data.currentRow = row;
  data.replyReason = "";
  data.actionType = "approve";
  data.reviewVisible = true;
};

const handleReject = (row) => {
  data.currentRow = row;
  data.replyReason = "";
  data.actionType = "reject";
  data.reviewVisible = true;
};

const submitReview = () => {
  if (!data.replyReason) {
    ElMessage.warning("请输入审核回复");
    return;
  }
  const approve = data.actionType === "approve";
  request.post("/cancelApply/review", null, {
    params: {
      id: data.currentRow.id,
      approve: approve,
      replyReason: data.replyReason,
    },
  }).then((res) => {
    if (res.code === "200") {
      ElMessage.success("审核完成");
      data.reviewVisible = false;
      loadCancelList();
    } else {
      ElMessage.error("操作失败：" + res.msg);
    }
  });
};

const redirectToTask = (row) => {
  router.push({
    path: "/teacherManager/teacherTask",
    query: {
      taskId: row.taskId,
      taskListId: row.taskListId,
      openAssign: "true",
    },
  });
};

const handleDeleteCancel = (id) => {
  ElMessageBox.confirm("删除后数据无法恢复，您确定删除吗?", "删除确认", {type: "warning"}).then(() => {
    request.delete("/cancelApply/delete/" + id).then((res) => {
      if (res.code === "200") {
        ElMessage.success("操作成功");
        loadCancelList();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

// 选项卡切换处理
const handleTabClick = (tab) => {
  if (tab.paneName === 'order' && data.orderTableData.length === 0) {
    loadOrderList();
  }
  if (tab.paneName === 'cancel' && data.cancelTableData.length === 0) {
    loadCancelList();
  }
};

// 初始化加载
loadOrderList();
</script>

<style scoped>
.el-tag {
  font-weight: bold;
}
.el-tag--warning {
  color: orange;
  background-color: #fff2de;
}
.status-tag {
  font-size: 14px;
  padding: 6px 12px;
}
.card {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
.front-container {
  padding: 20px;
}
</style>