<template>
  <div class="login-container">
    <!-- 粒子背景 Canvas -->
    <canvas id="particles" ref="canvasRef"></canvas>

    <div class="login-box">
      <div class="register-title">欢 迎 注 册</div>

      <el-form :model="data.form" ref="formRef" :rules="data.rules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item prop="newPassword">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.newPassword" placeholder="请确认密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button
              size="large"
              style="width: 100%"
              class="register-btn"
              @click="register">
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 修复后的登录链接 -->
      <div style="text-align: right; margin-top: 15px;">
        已有账号？请
        <a href="/login" class="login-link">登录</a >
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted } from "vue";
import { User, Lock } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import router from "@/router";

const data = reactive({
  form: {},
  rules: {
    username: [{ required: true, message: '请输入账号', trigger: 'blur'}],
    password: [{required: true, message: '请输入密码', trigger: 'blur'}],
    newPassword: [{required: true, message: '请确认密码', trigger: 'blur'}]
  }
});

const formRef = ref();
const canvasRef = ref(null);

let canvas, ctx, particles = [], animationFrame;

// Particle 类
class Particle {
  constructor() {
    this.x = Math.random() * canvas.width;
    this.y = Math.random() * canvas.height;
    this.size = Math.random() * 2.5 + 1;
    this.speedX = Math.random() * 0.6 - 0.3;
    this.speedY = Math.random() * 0.6 - 0.3;
  }

  update() {
    this.x += this.speedX;
    this.y += this.speedY;
    if (this.x < 0 || this.x > canvas.width) this.speedX *= -1;
    if (this.y < 0 || this.y > canvas.height) this.speedY *= -1;
  }

  draw() {
    ctx.fillStyle = 'rgba(147, 197, 253, 0.85)';
    ctx.beginPath();
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
    ctx.fill();
  }
}

function initParticles(count = 85) {
  particles = [];
  for (let i = 0; i < count; i++) {
    particles.push(new Particle());
  }
}

function connectParticles() {
  for (let i = 0; i < particles.length; i++) {
    for (let j = i + 1; j < particles.length; j++) {
      const dx = particles[i].x - particles[j].x;
      const dy = particles[i].y - particles[j].y;
      const distance = Math.sqrt(dx * dx + dy * dy);

      if (distance < 135) {
        ctx.strokeStyle = `rgba(165, 180, 252, ${1 - distance / 135})`;
        ctx.lineWidth = 0.7;
        ctx.beginPath();
        ctx.moveTo(particles[i].x, particles[i].y);
        ctx.lineTo(particles[j].x, particles[j].y);
        ctx.stroke();
      }
    }
  }
}

function animate() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  particles.forEach(p => {
    p.update();
    p.draw();
  });
  connectParticles();
  animationFrame = requestAnimationFrame(animate);
}

function handleMouseMove(e) {
  const rect = canvas.getBoundingClientRect();
  // 鼠标交互（可选，可删除这部分）
}

const register = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 简单校验两次密码是否一致
      if (data.form.password !== data.form.newPassword) {
        ElMessage.error("两次输入的密码不一致");
        return;
      }

      request.post('/register', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success("注册成功！");
          router.push('/login');
        } else {
          ElMessage.error(res.msg || "注册失败");
        }
      }).catch(err => {
        ElMessage.error("注册失败，请稍后重试");
        console.error(err);
      });
    }
  }).catch(error => {
    console.error(error);
  });
};

onMounted(() => {
  canvas = document.getElementById('particles');
  if (!canvas) return;
  ctx = canvas.getContext('2d');

  const resizeCanvas = () => {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
  };

  resizeCanvas();
  window.addEventListener('resize', resizeCanvas);

  initParticles(85);
  animate();

  canvas.addEventListener('mousemove', handleMouseMove);
});

onUnmounted(() => {
  if (animationFrame) cancelAnimationFrame(animationFrame);
});
</script>

<style scoped>
.login-container {
  height: 100vh;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;

  /* 与登录页一致的流动渐变背景 */
  background: linear-gradient(135deg, #0f172a, #1e2937, #312e81, #4338ca);
  background-size: 400% 400%;
  animation: gradientShift 18s ease infinite;
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 30% 20%, rgba(59, 130, 246, 0.15) 0%, transparent 50%),
  radial-gradient(circle at 70% 80%, rgba(147, 51, 234, 0.12) 0%, transparent 50%);
  z-index: 1;
  pointer-events: none;
}

canvas#particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.login-box {
  width: 380px;
  padding: 50px 40px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5),
  0 0 0 1px rgba(255, 255, 255, 0.1) inset,
  0 0 30px rgba(35, 179, 120, 0.2); /* 绿色辉光，呼应注册主题 */

  background-color: rgba(255, 255, 255, 0.09);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  position: relative;
  z-index: 2;
}

.register-title {
  font-size: 34px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  background: linear-gradient(90deg, #23b378, #4ade80, #86efac);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 25px rgba(35, 179, 120, 0.5);
  letter-spacing: 2px;
}

/* 输入框样式 */
.el-input__wrapper {
  background-color: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(255, 255, 255, 0.15) !important;
  color: #e2e8f0;
  border-radius: 10px;
}

.el-input__inner {
  color: #e2e8f0 !important;
  background: transparent !important;
}

/* 注册按钮 - 绿色主题 */
.register-btn {
  background: linear-gradient(90deg, #23b378, #4ade80) !important;
  border: none !important;
  font-weight: bold;
  color: white !important;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(35, 179, 120, 0.4);
}

.register-btn:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 25px rgba(74, 222, 128, 0.6);
}

/* 登录链接 */
.login-link {
  color: #60a5fa;
  text-decoration: none;
  transition: all 0.3s;
}

.login-link:hover {
  color: #a5b4fc;
  text-decoration: underline;
}
</style>