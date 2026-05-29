<template>
  <div class="front-container">
    <div class="card" style="padding: 20px; min-height: 500px;">
      <div style="font-size: 20px; margin-bottom: 20px; text-align: center">我的技能标签</div>
      <div style="color: #666; margin-bottom: 30px; text-align: center">选择你的特长标签，方便任务匹配。可以多选哦~</div>

      <!-- 加载中 -->
      <div v-if="data.loading" style="text-align: center; padding: 100px">
        <el-icon class="is-loading" size="30"><Loading /></el-icon>
        <div style="margin-top: 10px">加载中...</div>
      </div>

      <!-- 无数据 -->
      <div v-else-if="data.availableSkills.length === 0" style="text-align: center; padding: 100px; color: #999">
        暂无可用技能标签
      </div>

      <!-- 标签列表 -->
      <el-checkbox-group v-model="data.selectedSkills" v-else style="margin-bottom: 30px;">
        <el-row :gutter="20">
          <el-col :span="24" v-for="skill in data.availableSkills" :key="skill.id" style="margin-bottom: 12px">
            <el-checkbox :label="skill.id" :value="skill.id" class="skill-checkbox">
              <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                <span style="font-weight: bold; font-size: 16px; min-width: 100px;">{{ skill.name }}</span>
                <span style="font-size: 14px; color: #666; flex: 1; text-align: right;">{{ skill.description || '暂无描述' }}</span>
              </div>
            </el-checkbox>
          </el-col>
        </el-row>
      </el-checkbox-group>

      <!-- 已选数量提示 -->
      <div style="margin: 20px 0; padding: 12px; background-color: #f0f0f0; border-radius: 5px; text-align: center">
        已选择 <span style="color: #409eff; font-weight: bold">{{ data.selectedSkills.length }}</span> 个技能标签
      </div>

      <!-- 按钮区域 -->
      <div style="margin-top: 20px; text-align: center; padding-bottom: 20px;">
        <el-button type="primary" size="large" @click="saveSkills" :loading="data.saving" style="width: 150px">
          保存我的标签
        </el-button>
        <el-button size="large" @click="resetSelection" style="width: 100px; margin-left: 20px">重置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Loading } from '@element-plus/icons-vue'

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  availableSkills: [],
  selectedSkills: [],
  loading: false,
  saving: false
});

// 获取所有启用的技能标签
const loadAvailableSkills = () => {
  data.loading = true;
  request.get('/parentSkill/getAvailableSkills').then(res => {
    data.availableSkills = res.data || [];
  }).finally(() => {
    data.loading = false;
  });
};

// 获取家长已选的技能标签ID
const loadParentSkills = () => {
  request.get(`/parentSkill/getParentSkills/${data.user.id}`).then(res => {
    data.selectedSkills = res.data || [];
  });
};

// 保存技能标签
const saveSkills = () => {
  data.saving = true;
  request.post('/parentSkill/saveParentSkills', {
    parentId: data.user.id,
    skillIds: data.selectedSkills
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功');
    } else {
      ElMessage.error(res.msg);
    }
  }).finally(() => {
    data.saving = false;
  });
};

// 重置选择（清空所有已选）
const resetSelection = () => {
  data.selectedSkills = [];
  ElMessage.info('已清空所有选择');
};

// 页面加载时调用
onMounted(() => {
  loadAvailableSkills();
  loadParentSkills();
});
</script>

<style scoped>
.front-container {
  background-color: #f8f8ff;
  min-height: calc(100vh - 120px);  /* 减去头部和底部的高度 */
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
  display: flex;
  justify-content: center;
  align-items: flex-start;  /* 从顶部开始排列 */
}

.card {
  background-color: white;
  border-radius: 5px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  width: 70%;
  max-width: 800px;
  margin: 0 auto;
}

.skill-checkbox {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-radius: 8px;
  transition: all 0.3s;
  width: 100%;
  border: 1px solid #ebeef5;
  background-color: #fafafa;
}

.skill-checkbox:hover {
  background-color: #f0f0f0;
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

</style>