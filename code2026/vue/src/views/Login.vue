<template>
  <div class="login-container">
    <!-- 粒子背景 Canvas -->
    <canvas id="particles" ref="canvasRef"></canvas>

    <div class="login-box">
      <div class="login-title" style="font-weight: bold; font-size: 30px; text-align: center; margin-bottom: 30px; color: #1967e3">
        欢 迎 登 录
      </div>
      <el-form :model="data.form" ref="formRef" :rules="data.rules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" style="width: 100%" v-model="data.form.role">
            <el-option value="家长" label="家长"></el-option>
            <el-option value="教师" label="教师"></el-option>
            <el-option value="管理员" label="管理员"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" type="primary" style="width: 100%" @click="login">登 录</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align: right;">
        还没有账号？请 <a href="/register" class="register-link">注册</a >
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
  form: { role: '家长' },
  rules: {
    username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  }
});

const formRef = ref();
const canvasRef = ref(null);

let canvas, ctx, particles = [], animationFrame;
let mouse = { x: 0, y: 0, radius: 120 };

// Particle 类
class Particle {
  constructor() {
    this.x = Math.random() * canvas.width;
    this.y = Math.random() * canvas.height;
    this.size = Math.random() * 2.5 + 1;
    //随机位置、随机大小(1~3.5)、随机速度(±0.3)
    this.speedX = Math.random() * 0.6 - 0.3;
    this.speedY = Math.random() * 0.6 - 0.3;
  }

  update() {
    this.x += this.speedX;
    this.y += this.speedY;
    //移动粒子，碰到边缘反弹（乘以 -1 反向）
    if (this.x < 0 || this.x > canvas.width) this.speedX *= -1;
    if (this.y < 0 || this.y > canvas.height) this.speedY *= -1;
  }

  draw() {
    //用浅蓝色半透明圆点绘制
    ctx.fillStyle = 'rgba(147, 197, 253, 0.85)';
    ctx.beginPath();
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
    ctx.fill();
  }
}

// 初始化粒子
function initParticles(count = 85) {
  particles = [];
  for (let i = 0; i < count; i++) {
    particles.push(new Particle());
  }
}

// 绘制粒子连线
//双重循环，计算每两个粒子之间的距离，小于 135px 则画一条半透明的线，距离越近线越不透明（${1 - distance/135}）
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

//每帧清除画布 → 更新并绘制所有粒子 → 画连线 → 请求下一帧
function animate() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  particles.forEach(p => {
    p.update();
    p.draw();
  });
  connectParticles();
  animationFrame = requestAnimationFrame(animate);
}

// 鼠标移动处理
function handleMouseMove(e) {
  const rect = canvas.getBoundingClientRect();
  mouse.x = e.clientX - rect.left;
  mouse.y = e.clientY - rect.top;
}

// 登录方法（保持不变）
const login = () => {
  //触发 Element Plus 表单验证，回调参数 valid 表示验证是否通过
  formRef.value.validate((valid) => {
    if (valid) {
      //封装好的 axios POST 请求，向 /login 接口发送 { username, password, role }
      request.post('/login', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success("登录成功");

          //存储用户信息
          localStorage.setItem('system-user', JSON.stringify(res.data));
          localStorage.setItem('user', JSON.stringify(res.data));

          //根据后端返回的 role 字段，分别跳转到不同的首页路径。
          if (res.data.role === '管理员') {
            router.push('/manager/home');
          } else if (res.data.role === '家长') {
            router.push('/front/home');
          } else if (res.data.role === '教师') {
            router.push('/teacherManager/teacherHome');
          }
        } else {
          ElMessage.error(res.msg);
        }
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
  //启动动画
  animate();

  canvas.addEventListener('mousemove', handleMouseMove);
  canvas.addEventListener('mouseleave', () => {
    mouse.x = -9999;
    mouse.y = -9999;
  });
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

  /* 流动渐变背景 */
  background: linear-gradient(135deg, #0f172a, #1e2937, #312e81, #4338ca);
  background-size: 400% 400%;
  animation: gradientShift 18s ease infinite;
}

/* 流动渐变动画 */
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 暗色遮罩 */
.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background:
      radial-gradient(circle at 30% 20%, rgba(59, 130, 246, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 70% 80%, rgba(147, 51, 234, 0.12) 0%, transparent 50%);
  z-index: 1;
  pointer-events: none;
}

/* Canvas 粒子层 */
canvas#particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: auto;
}

/*毛玻璃效果（backdrop-filter: blur(16px)），半透背景 */
.login-box {
  width: 380px;
  padding: 50px 40px;
  border-radius: 16px;
  box-shadow:
      0 8px 32px rgba(0, 0, 0, 0.5),
      0 0 0 1px rgba(255, 255, 255, 0.1) inset;

  background-color: rgba(255, 255, 255, 0.09);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  position: relative;
  z-index: 2;
}

/* 标题辉光效果 */
.login-box > div[style*="font-weight: bold"] {
  font-size: 32px;
  background: linear-gradient(90deg, #60a5fa, #a5b4fc, #c084fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 20px rgba(96, 165, 250, 0.5);
  margin-bottom: 40px;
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

.el-select .el-input__wrapper {
  background-color: rgba(255, 255, 255, 0.08) !important;
}

/* 登录按钮 */
.el-button--primary {
  background: linear-gradient(90deg, #3b82f6, #6366f1, #8b5cf6) !important;
  border: none !important;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);
}

.el-button--primary:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 25px rgba(99, 102, 241, 0.6);
}

/* 注册链接 */
.login-box a {
  color: #60a5fa;
  text-decoration: none;
  transition: all 0.3s;
}

.login-box a:hover {
  color: #a5b4fc;
  text-decoration: underline;
}
.login-title {
  font-size: 34px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  background: linear-gradient(90deg, #60a5fa, #a5b4fc, #c4b5fd);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 25px rgba(96, 165, 250, 0.6);
  letter-spacing: 2px;
}
</style>