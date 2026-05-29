<template>
  <div class="front-container">
    <!-- 任务提交区域（取消选项卡，直接展示内容） -->
    <div style="margin-bottom: 20px;">
      <el-select v-model="data.submitStatusFilter" placeholder="请选择状态" clearable style="width: 200px; margin-right: 10px;" @change="loadSubmitList">
        <el-option label="待审批" value="待审批"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已驳回" value="已驳回"></el-option>
      </el-select>
      <el-button type="primary" @click="loadSubmitList">查 询</el-button>
    </div>

    <div class="card" style="padding: 10px;">
      <el-table :key="data.submitTableKey" :data="data.submitTableData" stripe border style="width: 100%">
        <!-- 展开行：显示任务详情 -->
        <el-table-column type="expand" width="30">
          <template #default="props">
            <div style="padding: 10px">
              <el-table :data="[props.row]" border>
                <el-table-column label="任务图片" width="150">
                  <template #default="scope">
                    <img :src="scope.row.taskImg" style="width:50px; height:50px; object-fit: cover;" v-if="scope.row.taskImg">
                    <span v-else>暂无图片</span>
                  </template>
                </el-table-column>
                <el-table-column label="任务名称" prop="taskName" show-overflow-tooltip></el-table-column>
                <el-table-column label="工作内容" prop="taskListContent" show-overflow-tooltip></el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <!-- 主表列 -->
        <el-table-column prop="parentName" label="家长姓名" min-width="100"></el-table-column>
        <el-table-column prop="content" label="提交内容" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="images" label="提交图片" width="100" align="center">
          <template #default="scope">
            <div v-if="scope.row.images">
              <el-image
                  v-for="(img, index) in scope.row.images.split(',')"
                  :key="index"
                  :src="img"
                  style="width: 40px; height: 40px; margin-right: 5px; object-fit: cover; cursor: pointer;"
                  :preview-src-list="scope.row.images.split(',')"
                  preview-teleported
              />
            </div>
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="getSubmitTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180">
          <template #default="scope">
            {{ scope.row.submitTime ? scope.row.submitTime.replace('T', ' ') : '' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="scope">
            <el-button
                v-if="scope.row.status === '待审批'"
                type="primary"
                size="small"
                @click="handleReviewSubmit(scope.row)"
            >审核</el-button>
            <el-button
                v-else
                type="info"
                size="small"
                @click="handleViewDetail(scope.row)"
            >查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 20px; text-align: right;">
        <el-pagination
            @current-change="loadSubmitList"
            background
            layout="total, prev, pager, next"
            v-model:page-size="data.submitPageSize"
            v-model:current-page="data.submitPageNum"
            :total="data.submitTotal"
            v-if="data.submitTotal > data.submitPageSize"
        />
      </div>
    </div>

    <!-- 审核任务提交弹窗（带评分和评语） -->
    <el-dialog title="审核任务提交" width="600px" v-model="data.submitReviewVisible" :close-on-click-modal="false" destroy-on-close>
      <div v-if="data.currentSubmit">
        <!-- 提交内容 -->
        <div style="margin-bottom: 15px">
          <span style="font-weight: bold">提交内容：</span>
          <div style="background-color: #f5f5f5; padding: 10px; border-radius: 5px; margin-top: 5px">
            {{ data.currentSubmit.submitContent }}
          </div>
        </div>

        <!-- 图片证明 -->
        <div v-if="data.currentSubmit.submitImages">
          <span style="font-weight: bold">图片证明：</span>
          <div style="margin-top: 10px">
            <img v-for="img in data.currentSubmit.submitImages.split(',')"
                 :src="img" style="width: 100px; height: 100px; margin-right: 10px; border-radius: 5px">
          </div>
        </div>

        <!-- 已审核时显示已有的评分和评语 -->
        <div v-if="data.currentSubmit.status !== '待审批'" style="margin-top: 20px; border-top: 1px solid #ddd; padding-top: 20px">
          <div style="margin-bottom: 10px">
            <span style="font-weight: bold">教师评分：</span>
            <el-rate v-model="data.currentSubmit.score" disabled show-score allow-half></el-rate>
          </div>
          <div>
            <span style="font-weight: bold">教师评语：</span>
            <div style="background-color: #f5f5f5; padding: 10px; border-radius: 5px; margin-top: 5px">
              {{ data.currentSubmit.teacherComment || '无' }}
            </div>
          </div>
        </div>

        <!-- 待审批时显示审核区域 -->
        <div v-if="data.currentSubmit.status === '待审批'" style="margin-top: 20px; border-top: 1px solid #ddd; padding-top: 20px">
          <el-form :model="data.submitReviewForm" label-width="80px">
            <el-form-item label="评分">
              <el-rate show-score v-model="data.submitReviewForm.score"></el-rate>
            </el-form-item>
            <el-form-item label="教师评语">
              <el-input type="textarea" :rows="3" v-model="data.submitReviewForm.teacherComment" placeholder="请输入评语"></el-input>
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.submitReviewVisible = false">关 闭</el-button>
          <el-button v-if="data.currentSubmit?.status === '待审批'" type="success" @click="handleSubmitReview('通过')">通过</el-button>
          <el-button v-if="data.currentSubmit?.status === '待审批'" type="danger" @click="handleSubmitReview('驳回')">驳回</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

const data = reactive({
  // 任务提交相关
  submitPageNum: 1,
  submitPageSize: 10,
  submitTotal: 0,
  submitTableData: [],
  submitTableKey: 0,
  submitStatusFilter: '', // 状态筛选
  submitReviewVisible: false,
  currentSubmit: null,
  submitReviewForm: {
    score: 5,
    teacherComment: ''
  },
});

// ========== 任务提交相关方法 ==========
const loadSubmitList = () => {
  console.log('loadSubmitList called');
  request.get("/taskSubmit/list", {
    params: {
      status: data.submitStatusFilter || undefined,
      pageNum: data.submitPageNum,
      pageSize: data.submitPageSize,
    },
  }).then((res) => {
    console.log('submit list response:', res);
    if (res.code === "200") {
      data.submitTableData = res.data || [];
      data.submitTotal = data.submitTableData.length; // 如果后端有分页可改用 total
      data.submitTableKey += 1;
    } else {
      ElMessage.error("加载失败：" + res.msg);
    }
  });
};

// 打开审核弹窗（待审批）
const handleReviewSubmit = (row) => {
  data.currentSubmit = {
    id: row.id,
    submitContent: row.content,
    submitImages: row.images,
    status: row.status,
    score: row.score,
    teacherComment: row.teacherComment
  };
  data.submitReviewForm = {
    score: 5,
    teacherComment: ''
  };
  data.submitReviewVisible = true;
};

// 查看详情（已审批）
const handleViewDetail = (row) => {
  data.currentSubmit = {
    id: row.id,
    submitContent: row.content,
    submitImages: row.images,
    status: row.status,
    score: row.score,
    teacherComment: row.teacherComment
  };
  data.submitReviewVisible = true;
};

// 审核提交（通过/驳回）
const handleSubmitReview = (action) => {
  if (!data.submitReviewForm.teacherComment) {
    ElMessage.warning('请输入教师评语');
    return;
  }
  const status = action === '通过' ? '已通过' : '已驳回';
  ElMessageBox.confirm(`确认${action}该任务提交吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    request.post('/taskSubmit/review', null, {
      params: {
        id: data.currentSubmit.id,
        status: status,
        score: data.submitReviewForm.score,
        teacherComment: data.submitReviewForm.teacherComment
      }
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功');
        data.submitReviewVisible = false;
        loadSubmitList(); // 刷新任务提交列表
      } else {
        ElMessage.error('操作失败：' + res.msg);
      }
    });
  }).catch(() => {});
};

// 获取提交状态标签类型
const getSubmitTagType = (status) => {
  switch (status) {
    case '待审批': return 'warning';
    case '已通过': return 'success';
    case '已驳回': return 'danger';
    default: return 'info';
  }
};

// 初始化加载
loadSubmitList();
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
  font-size: 15px;
  padding: 6px 14px;
}
.card {
  background-color: #fff;
  border-radius: 5px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
  width: 100%;
  box-sizing: border-box;
}
.front-container {
  padding: 0 10px;   /* 减少左右内边距，让内容区域更宽 */
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}
/* 可选：让表格容器自动撑开 */
.el-table {
  width: 100%;
  min-width: 800px;  /* 保证表格不会过度挤压，可根据实际情况调整 */
}
</style>