<template>
  <div class="ai-chat-wrapper">
    <!-- 浮动按钮 -->
    <div class="ai-chat-btn" @click="togglePanel" :class="{ active: showPanel }">
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </div>

    <!-- 聊天面板 -->
    <transition name="slide-up">
      <div v-if="showPanel" class="ai-chat-panel">
        <div class="ai-chat-header">
          <span>AI 智能助手</span>
          <el-icon class="close-btn" @click="showPanel = false"><Close /></el-icon>
        </div>

        <div class="ai-chat-body" ref="chatBody">
          <div v-if="messages.length === 0" class="ai-welcome">
            <p>你好！我是家委会任务管理系统的 AI 助手。</p>
            <p>你可以问我：</p>
            <ul>
              <li v-if="role === '家长'">我有哪些待完成的任务？</li>
              <li v-if="role === '教师'">班级任务完成情况怎么样？</li>
              <li v-if="role === '管理员'">系统有多少个进行中的任务？</li>
              <li>今天有什么任务要截止？</li>
            </ul>
          </div>

          <div v-for="(msg, i) in messages" :key="i" :class="['ai-msg', msg.role]">
            <div class="ai-msg-content" v-html="renderContent(msg.content)"></div>
          </div>

          <div v-if="loading" class="ai-msg assistant">
            <div class="ai-msg-content typing">思考中<span class="dots">...</span></div>
          </div>
        </div>

        <div class="ai-chat-footer">
          <el-input
            v-model="inputText"
            placeholder="输入问题，如：我有哪些待完成的任务？"
            @keyup.enter="sendMessage"
            :disabled="loading"
          />
          <el-button type="primary" @click="sendMessage" :disabled="loading || !inputText.trim()" :icon="Promotion" circle />
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { ChatDotRound, Close, Promotion } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const showPanel = ref(false)
const inputText = ref('')
const loading = ref(false)
const messages = ref([])
const chatBody = ref(null)

const props = defineProps({
  role: { type: String, default: '家长' },
  userId: { type: Number, default: null },
  teacherId: { type: Number, default: null },
  committeeId: { type: Number, default: null }
})

function togglePanel() {
  showPanel.value = !showPanel.value
  if (showPanel.value) {
    nextTick(() => scrollToBottom())
  }
}

function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  nextTick(() => scrollToBottom())

  request.post('/ai/chat', {
    question: text,
    userId: props.userId,
    role: props.role,
    teacherId: props.teacherId,
    committeeId: props.committeeId
  }).then(res => {
    if (res.code === '200') {
      messages.value.push({ role: 'assistant', content: res.data })
    } else {
      messages.value.push({ role: 'assistant', content: '抱歉，出了点问题：' + res.msg })
    }
  }).catch(() => {
    messages.value.push({ role: 'assistant', content: '网络请求失败，请检查后端服务是否启动。' })
  }).finally(() => {
    loading.value = false
    nextTick(() => scrollToBottom())
  })
}

function scrollToBottom() {
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}

function renderContent(text) {
  if (!text) return ''
  // 简单 markdown：**粗体**、\n 换行、- 列表
  return text
    .replace(/\*\*(.+?)\*\*/g, '<b>$1</b>')
    .replace(/\n/g, '<br>')
    .replace(/^- (.+)$/gm, '· $1')
}
</script>

<style scoped>
.ai-chat-wrapper {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
}
.ai-chat-btn {
  width: 52px; height: 52px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  color: #fff;
  box-shadow: 0 4px 16px rgba(59,130,246,0.4);
  transition: all 0.3s;
}
.ai-chat-btn:hover { transform: scale(1.08); }
.ai-chat-btn.active { background: #ef4444; }

.ai-chat-panel {
  position: absolute;
  bottom: 64px;
  right: 0;
  width: 380px;
  height: 520px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.ai-chat-header {
  padding: 14px 18px;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  color: #fff;
  font-weight: bold;
  font-size: 15px;
  display: flex; justify-content: space-between; align-items: center;
}
.ai-chat-header .close-btn { cursor: pointer; opacity: 0.8; }
.ai-chat-header .close-btn:hover { opacity: 1; }

.ai-chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 14px;
  background: #f8f9fb;
}
.ai-welcome {
  color: #666;
  font-size: 13px;
  line-height: 1.8;
}
.ai-welcome ul {
  padding-left: 16px;
  margin: 8px 0;
}
.ai-welcome li {
  color: #3b82f6;
  cursor: pointer;
  margin: 4px 0;
}

.ai-msg {
  margin-bottom: 12px;
  display: flex;
}
.ai-msg.user { justify-content: flex-end; }
.ai-msg.assistant { justify-content: flex-start; }
.ai-msg-content {
  max-width: 85%;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.7;
  word-break: break-word;
}
.ai-msg.user .ai-msg-content {
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  color: #fff;
  border-bottom-right-radius: 4px;
}
.ai-msg.assistant .ai-msg-content {
  background: #fff;
  color: #333;
  border: 1px solid #e5e7eb;
  border-bottom-left-radius: 4px;
}
.typing .dots {
  animation: blink 1.4s infinite;
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.ai-chat-footer {
  padding: 10px 14px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 8px;
  align-items: center;
}
.ai-chat-footer .el-input { flex: 1; }

.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s ease;
}
.slide-up-enter-from, .slide-up-leave-to {
  opacity: 0;
  transform: translateY(12px);
}
</style>
