<template>
  <div class="front-container">
    <!-- 顶部：标题 + 统计数量 + 查看申请记录按钮 -->
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
      <div style="font-size: 20px; font-weight: bold">可申请的家委 {{ data.total }}</div>

      <div style="display: flex; align-items: center;">
        <!-- 当前申请状态提示 -->
        <div v-if="data.myApplication" style="margin-right: 10px;">
          <el-tag :type="getStatusType(data.myApplication.status)" size="large">
            当前申请：{{ data.myApplication.committeeName || '未知家委' }} - {{ getStatusText(data.myApplication.status) }}
            <span v-if="['已拒绝', '已移出'].includes(data.myApplication.status)" style="color: #fff; margin-left: 8px; font-size: 12px;">（可重新申请）</span>
          </el-tag>
        </div>

        <!-- 查看申请记录按钮（修复图标使用方式） -->
        <el-button type="text" @click="viewRecords" :loading="data.recordLoading">
          <el-icon><Tickets /></el-icon> 查看申请记录
        </el-button>
      </div>
    </div>

    <!-- 已加入家委卡片：绿色背景，显示家委信息 + 退出按钮 -->
    <div class="card" style="margin-bottom: 20px; background-color: #f0f9eb;" v-if="data.myCommittee && data.myCommittee.id">
      <div style="display: flex; justify-content: space-between; align-items: center; padding: 15px;">
        <div>
          <div style="font-size: 18px; font-weight: bold; margin-bottom: 10px">
            <el-icon><User /></el-icon> 您已加入的家委
          </div>
          <div style="color: #666; margin-bottom: 5px;">家委名称：{{ data.myCommittee.name || '-' }}</div>
          <div style="color: #666; margin-bottom: 5px;">联系人：{{ data.myCommittee.contact || '-' }}</div>
          <div style="color: #666; margin-bottom: 5px;">联系方式：{{ data.myCommittee.phone || '-' }}</div>
          <div style="color: #666;">所属班级：{{ data.myCommittee.classroomName || '-' }}</div>
        </div>
        <div>
          <!-- 核心修复：动态显示退出按钮状态 -->
          <el-button
              type="danger"
              @click="handleApplyExit"
              :loading="data.applying"
              :disabled="hasExitApplying"
          >
            {{ hasExitApplying ? '待审核（退出申请）' : '申请退出家委' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 加载中状态（替换el-spinner为el-loading动画，兼容所有版本） -->
    <div v-if="data.loading" style="text-align: center; padding: 50px 0;">
      <el-icon size="40" color="#409eff"><Loading /></el-icon>
      <div style="margin-top: 10px; color: #666;">加载中，请稍候...</div>
    </div>

    <!-- 家委列表：循环展示所有可申请的家委 -->
    <div v-else style="display: flex; justify-content: center; flex-wrap: wrap;">
      <div
          v-for="item in data.tableData"
          :key="item.id"
          style="width: 280px; margin: 0 15px 20px 15px;"
      >
        <div class="committee-card card" style="width: 100%; padding: 0; border-radius: 5px;">
          <!-- 家委头像/图标 -->
          <div style="height: 120px; background: linear-gradient(135deg, #2e3143, #4a4f6b); border-radius: 5px 5px 0 0; display: flex; align-items: center; justify-content: center">
            <el-avatar :size="80" :src="item.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          </div>

          <!-- 家委信息 -->
          <div style="padding: 15px">
            <div style="font-size: 18px; font-weight: bold; margin-bottom: 8px; text-align: center">{{ item.name || '未知家委' }}</div>
            <div style="color: #666; font-size: 14px; margin-bottom: 5px">
              <el-icon><User /></el-icon> 联系人：{{ item.contact || '-' }}
            </div>
            <div style="color: #666; font-size: 14px; margin-bottom: 5px">
              <el-icon><Phone /></el-icon> 联系方式：{{ item.phone || '-' }}
            </div>
            <div style="color: #666; font-size: 14px; margin-bottom: 8px">
              <el-icon><School /></el-icon> 所属班级：{{ item.classroomName || '-' }}
            </div>
            <div style="color: #999; font-size: 13px; margin-bottom: 15px; min-height: 40px; text-align: center">
              {{ item.description || '暂无描述' }}
            </div>

            <!-- 操作按钮 -->
            <div style="display: flex; justify-content: center">
              <!-- 已加入的家委（优先判断） -->
              <template v-if="data.myCommittee && data.myCommittee.id === item.id">
                <el-button type="success" disabled style="width: 100%">已加入</el-button>
              </template>
              <!-- 修复：区分加入/退出申请的已通过状态 -->
              <template v-else-if="data.myApplication && data.myApplication.committeeId === item.id && data.myApplication.status === '已通过'">
                <!-- 加入申请已通过 -->
                <template v-if="data.myApplication.type === '加入'">
                  <el-button type="success" disabled style="width: 100%">已加入</el-button>
                </template>
                <!-- 退出申请已通过：允许重新申请加入 -->
                <template v-else-if="data.myApplication && data.myApplication.type === '退出' && data.myApplication.status === '已通过'">
                  <el-button
                      type="primary"
                      @click="handleApply(item)"
                      :loading="data.applyingId === item.id"
                      style="width: 100%"
                  >
                    申请加入
                  </el-button>
                </template>
              </template>
              <!-- 其他申请状态 -->
              <template v-else-if="data.myApplication && data.myApplication.committeeId === item.id">
                <el-button v-if="data.myApplication.status === '待审核'" type="info" disabled style="width: 100%">
                  {{ data.myApplication.type === '加入' ? '已申请加入，待审核' : '已申请退出，待审核' }}
                </el-button>
                <el-button
                    v-else-if="['已拒绝', '已移出'].includes(data.myApplication.status)"
                    type="primary"
                    @click="handleApply(item, true)"
                    :loading="data.applyingId === item.id"
                    style="width: 100%"
                >重新申请</el-button>
                <el-button v-else type="info" disabled style="width: 100%">{{ getStatusText(data.myApplication.status) }}</el-button>
              </template>
              <!-- 未申请 -->
              <el-button v-else type="primary" :loading="data.applyingId === item.id" @click="handleApply(item)" style="width: 100%">申请加入</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!data.loading && data.total === 0" description="暂无家委信息" style="padding: 50px 0;" />

    <!-- 分页（修复v-model语法，兼容所有Element Plus版本） -->
    <div v-if="!data.loading && data.total > 0" style="margin-top: 20px; text-align: center;">
      <el-pagination
          style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px; display: inline-block;"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          background
          layout="total, prev, pager, next"
          :page-size="data.pageSize"
          :current-page="data.pageNum"
          :total="data.total"
      />
    </div>

    <!-- 申请记录弹窗 -->
    <el-dialog v-model="data.recordDialogVisible" title="我的申请记录" width="70%">
      <!-- 弹窗加载状态（替换el-spinner） -->
      <div v-if="data.recordLoading" style="text-align: center; padding: 30px 0;">
        <el-icon size="30" color="#409eff"><Loading /></el-icon>
      </div>
      <!-- 核心修复：直接使用返回的数组，不再依赖list嵌套 -->
      <el-table v-else :data="data.applyRecords" stripe border :empty-text="data.applyRecords.length === 0 ? '暂无申请记录' : ''">
        <el-table-column prop="committeeName" label="家委名称" min-width="150">
          <template #default="scope">
            {{ scope.row.committeeName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="申请类型" width="100">
          <template #default="scope">
            <el-tag type="primary">{{ scope.row.type === '加入' ? '加入' : '退出' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180">
          <template #default="scope">
            {{ scope.row.applyTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="replyTime" label="审核时间" width="180">
          <template #default="scope">
            {{ scope.row.replyTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="replyReason" label="审核备注" min-width="200">
          <template #default="scope">
            {{ scope.row.replyReason || '-' }}
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="data.recordDialogVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted, computed } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { User, Phone, School, Tickets, Loading } from '@element-plus/icons-vue'

const data = reactive({
  parent: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 8,
  total: 0,
  tableData: [],
  myApplication: null,
  applyingId: null,
  applyRecords: [],
  recordDialogVisible: false,
  myCommittee: null,
  applying: false,
  loading: false,
  recordLoading: false
})

const load = async () => {
  if (!checkLogin()) return;
  data.loading = true;
  try {
    // 1. 获取家长信息
    const parentRes = await request.get(`/parent/selectById/${data.parent.id}`);
    const parentInfo = parentRes.data || {};
    console.log('家长信息：', parentInfo);

    // 2. 获取申请状态（调用正确的myApplication接口）
    const appRes = await request.get('/parent/committee/myApplication'); // 移除params，后端从Session取parentId
    data.myApplication = appRes.data || null;
    console.log('当前申请状态：', data.myApplication);

    // 3. 处理已加入家委逻辑（原有逻辑不变）
    data.myCommittee = null;
    if (parentInfo.committeeId) {
      if (parentInfo.committeeStatus === "已移出" ||
          (data.myApplication && data.myApplication.type === '退出' && data.myApplication.status === '已通过')) {
        data.myCommittee = null;
      } else {
        const comRes = await request.get('/parent/committee/myCommittee', {
          params: { committeeId: parentInfo.committeeId }
        });
        data.myCommittee = comRes.data || null;
        console.log('家委详细信息：', data.myCommittee);

        if (!data.myApplication && parentInfo.committeeStatus === "已通过") {
          data.myApplication = {
            type: '加入',
            status: '已通过',
            committeeId: parentInfo.committeeId,
            committeeName: data.myCommittee?.name || '家委'
          }
        }
      }
    }

    // 4. 加载可申请的家委列表（调用正确的selectPage接口）
    const listRes = await request.get('/parent/committee/selectPage', {
      params: {
        pageNum: 1,
        pageSize: 999
      }
    });

    data.tableData = listRes.data?.list || [];
    data.total = listRes.data?.total || 0;
    console.log('家委列表：', data.tableData);
  } catch (error) {
    console.error('加载失败：', error);
    ElMessage.error('数据加载失败，请刷新页面重试');
    data.myApplication = null;
    data.myCommittee = null;
    data.tableData = [];
    data.total = 0;
  } finally {
    data.loading = false;
  }
}

// 修复：查看申请记录（调用正确的myRecords接口）
const viewRecords = () => {
  if (!checkLogin()) return;

  data.recordLoading = true;
  // 直接调用家长端专用的myRecords接口（后端已过滤parentId）
  request.get('/parent/committee/myRecords') // 移除params，后端从Session取parentId
      .then(res => {
        data.applyRecords = res.data || [];
        data.recordDialogVisible = true;
        console.log('我的申请记录：', data.applyRecords); // 新家长这里会是空数组
      }).catch(err => {
    console.error('获取申请记录失败：', err);
    ElMessage.error('获取申请记录失败，请重试');
  }).finally(() => {
    data.recordLoading = false;
  });
}

// 核心修复：计算属性 - 判断是否有退出待审核申请
const hasExitApplying = computed(() => {
  return data.myApplication &&
      data.myApplication.type === '退出' &&
      data.myApplication.status === '待审核';
})

// 校验登录状态
const checkLogin = () => {
  if (!data.parent || !data.parent.id) {
    ElMessage.error('请先登录后再操作！');
    return false;
  }
  return true;
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    '待审核': '待审核',
    '已通过': '已通过',
    '已拒绝': '已拒绝',
    '已移出': '已移出'
  }
  return map[status] || '未知状态'
}

// 获取状态对应的标签类型
const getStatusType = (status) => {
  const map = {
    '待审核': 'info',
    '已通过': 'success',
    '已拒绝': 'danger',
    '已移出': 'warning'
  }
  return map[status] || 'info'
}

// 分页切换
const handlePageChange = (pageNum) => {
  data.pageNum = pageNum;
  load();
}

// 处理每页条数变化
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize;
  load();
}

// 申请退出家委（核心修复：提交后重新加载数据，而非手动修改状态）
const handleApplyExit = () => {
  if (!data.myCommittee || !data.myCommittee.id) {
    ElMessage.error('未找到您加入的家委信息');
    return;
  }

  // 如果已有待审核的退出申请，直接提示
  if (hasExitApplying.value) {
    ElMessage.warning('您已有待审核的退出申请，请勿重复提交');
    return;
  }

  ElMessageBox.prompt('请输入退出原因', '申请退出家委', {
    confirmButtonText: '提交申请',
    cancelButtonText: '取消',
    inputPattern: /.*/,
    inputErrorMessage: '原因可选'
  }).then(({ value }) => {
    data.applying = true;
    request.post('/parent/committee/applyExit', {
      parentId: data.parent.id,
      committeeId: data.myCommittee.id,
      committeeName: data.myCommittee.name,
      reason: value || ''
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('退出申请已提交，请等待教师审核');
        // 修复：重新加载数据，确保状态同步
        load();
      } else {
        ElMessage.error(res.msg || '提交失败，请重试');
      }
    }).catch(error => {
      console.error('提交退出申请失败：', error);
      ElMessage.error('提交失败，请稍后重试');
    }).finally(() => {
      data.applying = false;
    });
  }).catch(() => {});
}

// 申请加入家委
const handleApply = (item, isReapply = false) => {
  
  if (!item || !item.id) {
    ElMessage.error('家委信息异常，无法申请');
    return;
  }

  const title = isReapply ? `确认重新申请加入"${item.name || '未知家委'}"家委吗？` : `确认申请加入"${item.name || '未知家委'}"家委吗？`;
  ElMessageBox.confirm(title, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    data.applyingId = item.id;
    request.post('/parent/committee/apply', {
      parentId: data.parent.id,
      committeeId: item.id,
      committeeName: item.name || ''
    }).then(res => {
      if (res.code === '200') {
        const successMsg = isReapply ? '重新申请已提交，请等待教师审核' : '申请已提交，请等待教师审核';
        ElMessage.success(successMsg);
        // 重新加载数据
        load();
      } else {
        ElMessage.error(res.msg || '申请提交失败，请重试');
      }
    }).catch(error => {
      console.error('提交申请失败：', error);
      ElMessage.error('申请提交失败，请稍后重试');
    }).finally(() => {
      data.applyingId = null;
    });
  }).catch(() => {});
}


onMounted(() => {
  load();
})
</script>

<style scoped>
.front-container {
  background-color: #f8f8ff;
  min-height: 100vh;
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.committee-card {
  transition: all 0.3s;
  border: 1px solid #ebeef5;
  overflow: hidden;
  background: #fff;
}

.committee-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.2);
  border-color: #2e3143;
}

.el-tag {
  font-size: 14px;
  padding: 8px 15px;
}

.el-icon {
  margin-right: 5px;
  vertical-align: middle;
}

.card {
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  background: #fff;
}
</style>