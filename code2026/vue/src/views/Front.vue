<template>
  <div>
    <div style="height: 60px; background-color: #2e3143; display: flex; align-items: center">
      <div style="width: 20%">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">中小学家委会任务管理系统</div>
        </div>
      </div>
      <div style="width: 60%; height:60px; display: flex; align-items: center">
        <div style="flex: 1">
          <el-menu router :default-active="router.currentRoute.value.path" style="background-color: #2e3143" ellipsis mode="horizontal">
            <el-menu-item index="/front/home">首页</el-menu-item>
            <el-menu-item index="/front/task">任务上新</el-menu-item>
            <el-menu-item index="/front/cart">任务单</el-menu-item>
            <el-menu-item index="/front/parentOrders">我的任务</el-menu-item>
            <el-menu-item index="/front/taskArchive">任务归档列表</el-menu-item>
          </el-menu>
        </div>
        <div style="width: fit-content" v-if="router.currentRoute.value.path !== '/front/task'">
          <el-input @keyup.enter="search" prefix-icon="Search" style="width:300px; height: 40px" v-model="data.taskName" placeholder="请输入任务名称"></el-input>
        </div>
      </div>
      <div style="width: 20%; text-align: right; padding-right: 10px;">
        <el-dropdown>
          <div style="display: flex; align-items: center">
            <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.parent.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
            <span style="color: #fff; margin-left: 5px">{{ data.parent.name || '代码小白' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click.native="router.push('/front/person')">个人信息</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/parentCommittee')">我的家委</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/parentCollect')">我的收藏</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/parentSkill')">我的技能</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/password')">修改密码</el-dropdown-item>
              <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

      </div>
    </div>

    <div style="background-color:#f0f2ff">
      <router-view @updateUser="updateUser" />
    </div>

    <Footer />
    <AIChat role="家长" :userId="data.parent.id" :committeeId="data.parent.committeeId" />

  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";
import Footer from "@/components/Footer.vue"
import AIChat from "@/components/AIChat.vue"

const data = reactive({
  parent: JSON.parse(localStorage.getItem('system-user') || '{}'),
  taskName: null
})

const search = () => {
  if (data.taskName) {
    router.push('/front/task?name=' + data.taskName)
    data.taskName = null
  }
}

if(!data.parent?.id) {
  ElMessage.error('请登录!')
  router.push('/login')
}

const logout = () => {
  localStorage.removeItem('system-user')
  router.push('/login')
  ElMessage.success("退出成功")
}

// 更新front里面的user对象为最新值
const updateUser = () => {
  data.parent = JSON.parse(localStorage.getItem('system-user') || '{}')
}
</script>

<style>
.el-tooltip__trigger {
  cursor: pointer;
  outline: none !important;
}

.el-menu--horizontal .el-menu-item{
  color: white;
  border: none;
}

.el-menu--horizontal {
  border: none !important;
}

.el-menu--horizontal .el-menu-item {
  border: none;
  height: 60px;
}

.el-menu--horizontal .el-menu-item.is-active{
  border: none;
  color: white !important;
  background-color: #0c9c7a !important;
}

.el-menu--horizontal .el-menu-item:not(.is-active):hover {
  color: white;
  background-color: #8db6ab !important;
}
</style>