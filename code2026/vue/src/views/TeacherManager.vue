<template>
  <div>
    <div style="height: 60px; background-color: #2e3143; display: flex; align-items: center; border-bottom: 1px solid #ddd">
      <div style="flex: 1">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">中小学家委任务管理系统</div>
        </div>
      </div>
      <div style="width: fit-content; padding-right: 10px; display: flex; align-items: center;">
        <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
        <span style="color: #fff; margin-left: 5px">{{ data.user.name || '代码小白' }}</span>
      </div>
    </div>

    <div style="display: flex">
      <div style="width: 200px; border-right: 1px solid #ddd; min-height: calc(100vh - 60px)">
        <el-menu
            router
            style="border: none"
            :default-active="router.currentRoute.value.path"
            :default-openeds="['user']"
        >
          <el-menu-item index="/teacherManager/teacherHome">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-sub-menu index="info">
            <template #title>
              <el-icon><Promotion /></el-icon>
              <span>信息管理</span>
            </template>
            <el-menu-item index="/teacherManager/committeeMembers">
              <el-icon><OfficeBuilding/></el-icon>
              <span>我的家委</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/teacherCommittee">
              <el-icon><OfficeBuilding/></el-icon>
              <span>家委管理</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/committeeApply">
              <el-icon><Document /></el-icon>
              <span>家委申请审核</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/teacherTask">
              <el-icon><OfficeBuilding/></el-icon>
              <span>任务信息</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/teacherOrders">
              <el-icon><OfficeBuilding/></el-icon>
              <span>任务申请</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/cancelApply">
              <el-icon><OfficeBuilding/></el-icon>
              <span>提交任务管理</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/taskArchive">
              <el-icon><OfficeBuilding/></el-icon>
              <span>任务档案</span>
            </el-menu-item>
            <el-menu-item index="/teacherManager/teacherCollect">
              <el-icon><OfficeBuilding/></el-icon>
              <span>用户收藏</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/teacherManager/teacherParent">
            <el-icon><User /></el-icon>
            <span>家长管理</span>
          </el-menu-item>
          <el-menu-item index="/teacherManager/teacherPerson">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
          </el-menu-item>
          <el-menu-item index="/teacherManager/teacherPassword">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </el-menu-item>
          <el-menu-item @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出系统</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div style="flex: 1; width: 0; background-color: #f8f8ff; padding: 10px">
        <router-view @updateUser="updateUser" />
      </div>
    </div>

    <AIChat role="教师" :userId="data.user.id" :teacherId="data.user.id" :committeeId="data.user.committeeId" />
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import AIChat from "@/components/AIChat.vue";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}')
})

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}

const logout = () => {
  router.push('/login')
  ElMessage.success('退出成功')
  localStorage.removeItem('system-user')
}
</script>

<style scoped>
.el-menu-item.is-active {
  background-color: #d7d7e6 !important;
}
.el-menu-item:hover {
  color: #000;
}
</style>