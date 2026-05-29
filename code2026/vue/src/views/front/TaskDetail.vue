<template>
  <div class="front-container">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px">
      <img :src="data.task.img" alt="" style="width: 300px; height: 300px; object-fit: cover;">

      <div style="flex: 1">
        <div style="display: flex; align-items: flex-start; grid-gap: 20px; margin-bottom: 10px">
          <div style="font-size: 23px; font-weight: bold; line-height: 25px; flex: 1">
            <el-tag style="margin-right: 5px; float: left; background-color: red; color: white" type="danger" v-if="data.task.recommend === '是'">推荐</el-tag>
            {{ data.task.name }}
          </div>
          <div style="display: flex; align-items: center; gap: 4px; cursor: pointer; color: #666" @click="addCollect" v-if="!data.parentCollect?.id">
            <el-icon size="18"><Star /></el-icon>
            <span>收藏</span>
          </div>
          <div style="display: flex; align-items: center; gap: 4px; cursor: pointer; color: orange" @click="removeCollect" v-if="data.parentCollect?.id">
            <el-icon size="18"><StarFilled /></el-icon>
            <span>取消收藏</span>
          </div>
        </div>

        <!-- 技能标签显示 -->
        <div style="margin: 10px 0 15px 0" v-if="data.task.skillList && data.task.skillList.length > 0">
          <span style="font-weight: bold; margin-right: 10px">所需技能：</span>
          <el-tag
              v-for="skill in data.task.skillList"
              :key="skill.id"
              size="default"
              style="font-size: 14px; padding: 6px 12px; margin-right: 8px; margin-bottom: 5px;"
              type="success"
              effect="light"
          >
            {{ skill.name }}
          </el-tag>
        </div>

        <div style="margin-bottom: 10px; padding: 10px; border-radius: 5px; background-color: #e8e4e4; line-height: 25px; text-align: justify">{{ data.task.description }}</div>

        <div>本任务由中小学家委管理系统提供</div>
      </div>
    </div>

    <!-- 任务清单区域 - 新增 -->
    <div class="card" style="padding: 20px; margin-bottom: 10px">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 15px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px">
        任务清单
      </div>

      <!-- 加载中状态 -->
      <el-skeleton :rows="3" animated v-if="data.loadingTaskList" />

      <!-- 清单列表 -->
      <div v-else-if="data.taskList && data.taskList.length > 0" style="display: flex; flex-direction: column; gap: 15px;">
        <el-card
            v-for="item in data.taskList"
            :key="item.id"
            shadow="hover"
            style="width: 100%; border-left: 4px solid #409EFF;"
        >
          <div style="display: flex; justify-content: space-between; align-items: center;">
            <div style="flex: 1">
              <div style="font-size: 16px; font-weight: bold; margin-bottom: 8px;">
                {{ item.content }}
              </div>
              <div style="display: flex; gap: 20px; color: #666; font-size: 14px;">
                <div>
                  <span style="font-weight: bold;">所需技能：</span>
                  <el-tag size="small" type="success">{{ item.skillName || '未指定' }}</el-tag>
                </div>
                <div>
                  <span style="font-weight: bold;">工作量：</span>
                  <span>{{ item.workloadHours }} 小时</span>
                </div>
                <div>
                  <span style="font-weight: bold;">状态：</span>
                  <el-tag size="small" :type="item.status === '完成' ? 'success' : 'info'">
                    {{ item.status || '待完成' }}
                  </el-tag>
                </div>
              </div>
            </div>
            <div>
              <el-button
                  type="danger"
                  size="small"
                  @click="addCart(item)"
                  :disabled="item.status === '完成' || item.isAssigned"
              >
                {{ item.isAssigned ? '已分配' : '加入任务单' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 无清单提示 -->
      <div v-else style="padding: 40px; text-align: center; color: #999; background: #f9f9f9; border-radius: 8px;">
        该任务暂无任务清单
      </div>
    </div>

<!--    <div class="card" style="padding: 20px; margin-bottom: 50px">-->
<!--&lt;!&ndash;      <div style="font-size: 20px; padding-bottom: 10px; border-bottom: 1px solid #ddd">&ndash;&gt;-->
<!--&lt;!&ndash;        <span @click="changeTab('任务评价')" :class="{'current-active': data.current === '任务评价' }" style="cursor: pointer; margin-left: 20px">任务评价</span>&ndash;&gt;-->
<!--&lt;!&ndash;      </div>&ndash;&gt;-->
<!--      <div v-if="data.current === '任务详情'" style="padding: 10px">{{ data.task.content }}</div>-->
<!--      <div v-if="data.current === '任务评价'" style="min-height: 700px">-->
<!--        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评价...</div>-->
<!--        <div v-if="data.commentList.length > 0" style="padding: 20px;">-->
<!--          &lt;!&ndash; 显示评论列表 &ndash;&gt;-->
<!--          <div v-for="(item, index) in data.commentList" :key="item.id" style="display: flex; grid-gap: 10px; padding: 10px 0;-->
<!--            border-bottom: 1px solid #ddd" :style="{ 'borderWidth': index === data.commentList.length - 1 ? 0 : '1px' }">-->
<!--            <img :src="item.parentAvatar" alt="" style="width: 50px; height: 50px; border-radius: 50%">-->
<!--            <div style="flex: 1">-->
<!--              <div><span>{{ item.parentName }}</span>-->
<!--                <span style="color: #666; font-size: 13px; margin-left: 10px">{{ item.time }}</span>-->
<!--              </div>-->
<!--              <div style="margin-bottom: 5px"> <el-rate v-model="item.score" show-score allow-half disabled></el-rate></div>-->
<!--              <div>{{ item.content }}</div>-->
<!--            </div>-->
<!--          </div>-->
<!--          <div style="margin-top: 20px">-->
<!--            <el-pagination @current-change="loadComment" layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>-->
<!--          </div>-->
<!--        </div>-->
<!--      </div>-->
<!--    </div>-->
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Star, StarFilled } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const formRef = ref();

const data = reactive({
  parent: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: route.query.id,
  task: {},
  taskList: [],        // 任务清单列表
  loadingTaskList: false,
  current: '任务详情',
  pageNum: 1,
  pageSize: 5,
  total: 0,
  commentList: [],
  parentCollect: {},
  form: {},
  formVisible: false,
  rules: {}
});

// 加载任务详情
const loadTask = () => {
  request.get('/task/selectById/' + data.id).then(res => {
    data.task = res.data || {};
    // 任务加载完成后，加载任务清单
    loadTaskList();
  });
};

// 加载任务清单
const loadTaskList = () => {
  data.loadingTaskList = true;
  request.get(`/taskList/selectByTaskId/${data.id}`).then(res => {
    if (res.code === '200') {
      data.taskList = res.data || [];
    } else {
      ElMessage.error('加载任务清单失败：' + res.msg);
    }
    data.loadingTaskList = false;
  }).catch(() => {
    data.loadingTaskList = false;
  });
};

// 加载评论
const loadComment = () => {
  request.get('/comment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      taskId: data.id
    }
  }).then(res => {
    data.commentList = res.data?.list || [];
    data.total = res.data?.total || 0;
  });
};

// 加载收藏状态
const loadCollect = () => {
  request.get('/collect/selectAll', {
    params: {
      taskId: data.id,
      parentId: data.parent.id
    }
  }).then(res => {
    if (res.data?.length > 0) {
      data.parentCollect = res.data[0];
    } else {
      data.parentCollect = {};
    }
  });
};

// 加入任务单（任务清单版）
const addCart = (taskListItem) => {
  // 检查是否已完成
  if (taskListItem.status === '完成') {
    ElMessage.warning('该任务清单已完成，无法加入');
    return;
  }

  request.post('/cart/add', {
    taskListId: taskListItem.id,  // 新增：需要修改后端Cart实体支持taskListId
    taskId: data.id,              // 保留任务ID用于显示任务名称
    parentId: data.parent.id
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('加入任务单成功');
    } else {
      ElMessage.error(res.msg || '加入失败');
    }
  }).catch(err => {
    ElMessage.error('加入失败：' + err.message);
  });
};

// 立即申请任务（任务清单版）
const addOrder = () => {
  // 需要修改：应该基于选中的清单创建订单
  ElMessage.info('请先在任务清单中选择要申请的项');
};

// 取消收藏
const removeCollect = () => {
  if (!data.parentCollect?.id) return;
  request.delete('/collect/delete/' + data.parentCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      loadCollect();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 添加收藏
const addCollect = () => {
  request.post('/collect/add', {
    taskId: data.id,
    parentId: data.parent.id
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功');
      loadCollect();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const changeTab = (tabName) => {
  data.current = tabName;
};

onMounted(() => {
  loadTask();
  loadComment();
  loadCollect();
});
</script>

<style scoped>
.front-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.current-active {
  color: red;
  border-bottom: 2px solid red;
  padding-bottom: 10px
}

.card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 任务清单卡片样式 */
:deep(.el-card__body) {
  padding: 16px;
}
</style>