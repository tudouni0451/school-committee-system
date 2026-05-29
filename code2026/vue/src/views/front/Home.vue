<template>
  <div class="front-container">
    <!-- 第一行 -->
    <div style="display: flex; grid-gap: 20px; margin-bottom: 40px">
      <div style="flex:1">
        <!-- 左侧轮播区 -->
        <el-carousel height="500px">
          <el-carousel-item v-for="item in data.carouseList" :key="item.id">
            <img @click="router.push('/front/taskDetail?id=' + item.taskId)" :src="item.img" alt="" style="width: 95%; height: 500px; cursor: pointer">
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="card" style="width: 260px">
        <!-- 右侧推荐卡片 -->
        <div style="display: flex; align-items: center; padding-bottom: 10px; border-bottom: 1px solid red">
          <img src="@/assets/imgs/love.png" alt="" style="width: 25px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 5px">为你推荐</div>
        </div>
        <div style="padding: 20px 0">
<!--          “查看更多”按钮跳转到任务列表页面-->
          <div class="top-item" @click="router.push('/front/taskDetail?id=' + item.id)" style="cursor:pointer; display: flex; grid-gap: 10px; margin-bottom: 25px;" v-for="item in data.recommendTask" :key="item.id">
            <img style="width: 65px; height: 50px; object-fit: cover;" :src="item.img" alt="">
            <div>
              <div class="line2" style="margin-bottom: 5px">{{ item.name }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 第二行 -->
    <div class="card" style="padding: 20px">
      <div style="display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/ing.png" alt="" style="width: 20px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 5px">任务进行中</div>
        </div>
        <div @click="router.push('/front/parentTask');" style="cursor: pointer; font-size: 16px">查看更多</div>
      </div>
      <div style="margin-bottom: 40px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.ingTask" :key="item.id">
            <div @click="router.push('/front/taskDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: 350px">
              <img :src="item.img" alt="" style="width:100%; height:260px; border-radius: 5px 5px; object-fit: cover;">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 16px">{{ item.name }}</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 第三行 -->
      <div style="display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/new.png" alt="" style="width: 20px">
          <div style="color: red; font-weight: bold; font-size: 20px; margin-left: 5px">最新上架任务</div>
        </div>
        <div @click="router.push('/front/parentTask');" style="cursor: pointer; font-size: 16px">查看更多</div>
      </div>
      <div style="margin-bottom: 40px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.newTask" :key="item.id">
            <div @click="router.push('/front/taskDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: 350px">
              <img :src="item.img" alt="" style="width:100%; height:260px; border-radius: 5px 5px; object-fit: cover;">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 16px">{{ item.name }}</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  carouseList: [],
  ingTask: [],
  newTask: [],
  recommendTask: [],
  committeeId: null
});

//获取当前登录家长的家委ID
const getCommitteeId = () => {
  const userStr = localStorage.getItem('system-user');
  if (userStr) {
    const user = JSON.parse(userStr);
    data.committeeId = user.committeeId;
    //如果家长信息中没有committeeId，需要先查询
    if (!data.committeeId) {
      request.get('/parent/selectById/' + user.id).then(res => {
        if (res.code === '200' && res.data) {
          data.committeeId = res.data.committeeId;
          //更新localStorage
          user.committeeId = data.committeeId;
          localStorage.setItem('system-user', JSON.stringify(user));
          //查询完成后加载数据
          loadAllData();
        } else {
          //没有家委，清空所有列表
          clearAllData();
        }
      });
    } else {
      loadAllData();
    }
  }
};

//清空所有数据（家长无家委时）
const clearAllData = () => {
  data.carouseList = [];
  data.ingTask = [];
  data.newTask = [];
  data.recommendTask = [];
};

//加载所有数据
const loadAllData = () => {
  if (!data.committeeId) {
    clearAllData();
    return;
  }
  loadCarousel();
  loadIngTasks();
  loadNewTasks();
  loadRecommendTasks();
};

//加载轮播图（按家委过滤）
const loadCarousel = () => {
  request.get('/carousel/selectAll', {
    params: {
      committeeId: data.committeeId
    }
  }).then(res => {
    data.carouseList = res.data || [];
  });
};

//加载进行中的任务（按家委过滤）
const loadIngTasks = () => {
  request.get('/task/selectAll', {
    params: {
      status: '进行中',
      committeeId: data.committeeId
    }
  }).then(res => {
    if (res.code === '200') {
      const allTasks = res.data || [];
      data.ingTask = allTasks.sort((v1, v2) => v2.views - v1.views).slice(0, 4);
    }
  });
};

//加载最新任务（按家委过滤）
const loadNewTasks = () => {
  request.get('/task/selectAll', {
    params: {
      committeeId: data.committeeId,
      status: '进行中'
    }
  }).then(res => {
    if (res.code === '200') {
      const allTasks = res.data || [];
      data.newTask = allTasks.sort((a, b) => b.id - a.id).slice(0, 4);
    }
  });
};

//加载推荐任务（按家委过滤）
const loadRecommendTasks = () => {
  request.get('/task/selectAll', {
    params: {
      status: '进行中',
      recommend: '是',
      committeeId: data.committeeId
    }
  }).then(res => {
    if (res.code === '200') {
      const allTasks = res.data || [];
      data.recommendTask = allTasks.slice(0, 5);
    }
  });
};

//生命周期
onMounted(() => {
  getCommitteeId();
});
</script>

<style scoped>
.item {
  cursor: pointer;
}
.item:hover {
  border: 1px solid red;
}
.top-item:hover {
  color: red;
}
.card {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.front-container {
  padding: 20px;
}
.line1, .line2 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>