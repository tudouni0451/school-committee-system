<template>
  <div>
    <!-- 第一块：查询+重置区域 -->
    <div class="card" style="margin-bottom: 5px;">
      <!-- 年级输入框：v-model="data.grade" 是“双向绑定”——输入框填的内容会同步到data.grade变量，变量变了输入框也会变；placeholder是提示文字；style是样式（宽度300px，右边距10px） -->
      <el-input v-model="data.grade" style="width: 300px; margin-right: 10px" placeholder="请输入年级查询"></el-input>
      <!-- 查询按钮：type="primary"是Element Plus的主色调按钮；@click="load"是点击按钮触发load()函数 -->
      <el-button type="primary" @click="load">查询</el-button>
      <!-- 重置按钮：type="info"是信息色按钮；点击触发reset()函数；style设置左右边距10px -->
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 第二块：新增/升级按钮 + 班级表格 -->
    <div class="card" style="margin-bottom: 5px">
      <!-- 按钮行：display: flex; justify-content: space-between; 是让两个按钮分别靠左右显示 -->
      <div style="margin-bottom: 10px; display: flex; justify-content: space-between;">
        <!-- 新增按钮：点击触发handleAdd()函数 -->
        <el-button type="primary" @click="handleAdd">新增</el-button>
        <el-button type="warning" @click="manualUpgrade" :loading="data.upgrading">
          手动升级测试
        </el-button>
      </div>

      <!-- 班级表格：:data="data.tableData"是表格绑定的数据（从data.tableData拿）；stripe是斑马纹样式 -->
      <el-table :data="data.tableData" stripe>
        <!-- 年级列：label是表头文字；prop是绑定tableData里的“grade”字段（比如tableData里某行是{grade: '一', ...}，这列就显示“一”） -->
        <el-table-column label="年级" prop="grade"></el-table-column>
        <el-table-column label="班级" prop="room"></el-table-column>
        <el-table-column label="展示名" prop="displayName" min-width="150">
          <template #default="scope">
            <el-tag v-if="scope.row.isGraduated === 1" type="warning">
              {{ scope.row.displayName }}
            </el-tag>
            <span v-else>{{ scope.row.displayName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="毕业年份" prop="graduateYear" min-width="100">
          <template #default="scope">
            <!-- 有毕业年份→显示年份；没年份但已毕业→显示“待设置”（灰色）；否则显示“-” -->
            <span v-if="scope.row.graduateYear">{{ scope.row.graduateYear }}</span>
            <span v-else-if="scope.row.isGraduated === 1" style="color: #999;">待设置</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.isGraduated === 1" type="warning" size="small">已毕业</el-tag>
            <el-tag v-else type="success" size="small">在读</el-tag>
          </template>
        </el-table-column>

        <!-- 备注列：有备注显示备注，否则显示灰色“-” -->
        <el-table-column label="备注" prop="remark" min-width="150">
          <template #default="scope">
            <span v-if="scope.row.remark">{{ scope.row.remark }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>

        <!-- 管理者列：显示teacherName字段 -->
        <el-table-column label="管理者" prop="teacherName" min-width="150"></el-table-column>
        <el-table-column label="操作" align="center" width="160">
          <template #default="scope">
            <!-- 编辑按钮：点击触发handleEdit(scope.row)，把当前行数据传进去 -->
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <!-- 删除按钮：点击触发handleDelete(scope.row.id)，把当前行的id传进去 -->
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <!-- 分页按钮带背景色 -->
      <!-- 分页显示的元素：总条数、每页条数选择、上一页、页码、下一页 -->
      <!-- 双向绑定每页条数（比如10条/页） -->
      <!-- 双向绑定当前页码（比如第1页） -->
      <!-- 总数据条数（从后端拿） -->
      <!-- 页码变了触发handleCurrentChange() -->
      <!-- 每页条数变了触发handleSizeChange() -->
      <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
      />
    </div>

    <!-- 新增/编辑弹窗：title是标题；width是宽度；v-model="data.formVisible"控制弹窗显示/隐藏；:close-on-click-modal="false"是点击弹窗外层不关闭；destroy-on-close是关闭弹窗时销毁内容（清空表单） -->
    <el-dialog title="班级信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <!-- 表单：ref="formRef"是表单引用（用于校验）；:model="data.form"绑定表单数据；:rules="data.rules"是表单校验规则；label-width是标签宽度；style是右边距 -->
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px">

        <!-- 年级下拉框（一到六） -->
        <el-form-item label="年级" prop="grade">
          <el-select style="width: 100%" v-model="data.form.grade" placeholder="请选择年级">
            <el-option v-for="item in data.gradeOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>

        <!-- 班级下拉框（1-10） -->
        <el-form-item label="班级" prop="room">
          <el-select style="width: 100%" v-model="data.form.room" placeholder="请选择班级">
            <el-option v-for="num in data.roomOptions" :key="num" :label="num + '班'" :value="num.toString()"></el-option>
          </el-select>
        </el-form-item>

        <!-- 备注输入框：多行文本；v-model绑定form.remark；placeholder提示；:rows="3"是行数；show-word-limit显示字数限制 -->
        <el-form-item label="备注" prop="remark">
          <el-input
              type="textarea"
              v-model="data.form.remark"
              placeholder="请输入班级备注信息（如：重点班、实验班等）"
              :rows="3"
              show-word-limit
          ></el-input>
        </el-form-item>

        <!-- 管理者输入框：disabled是禁用（不能编辑） -->
        <el-form-item label="管理者">
          <el-input v-model="data.form.teacherName" disabled></el-input>
        </el-form-item>

      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
// 导入请求工具（封装了axios，用于调后端接口）
import request from "@/utils/request";
// 导入Vue的响应式API：reactive（复杂数据响应式）、ref（简单数据/引用响应式）
import {reactive, ref} from "vue";
// 导入Element Plus的弹窗/提示组件：ElMessageBox（确认框）、ElMessage（消息提示）
import {ElMessageBox, ElMessage} from "element-plus";

// 表单引用：用于后续表单校验（比如点保存时检查必填项）
const formRef = ref()
// 核心数据仓库：reactive让里面的所有数据都“响应式”（变了页面自动更）
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  teacherList: [],
  grade: null,
  teacherId: null,
  upgrading: false,

  // 年级下拉选项（一到六年级）：label是显示的文字，value是实际存的值
  gradeOptions: [
    { label: '一年级', value: '一' },
    { label: '二年级', value: '二' },
    { label: '三年级', value: '三' },
    { label: '四年级', value: '四' },
    { label: '五年级', value: '五' },
    { label: '六年级', value: '六' }
  ],

  // 班级下拉选项（1-10班）
  roomOptions: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10],

  // 表单校验规则
  rules: {
    grade: [
      { required: true, message: '请选择年级', trigger: 'change' },
    ],
    room: [
      { required: true, message: '请选择班级', trigger: 'change' },
    ],
  }
})

// 手动升级函数：核心是调后端升级接口
const manualUpgrade = () => {
  // 弹确认框：提示用户确认升级；type='warning'是警告色
  ElMessageBox.confirm('确认手动触发年级升级吗？所有非毕业班年级+1，六年级将变为毕业班。', '提示', {
    type: 'warning'
  }).then(() => { // 用户点“确认”后执行
    data.upgrading = true
    // 调后端接口：POST请求，地址/classroom/manualUpgrade
    request.post('/classroom/manualUpgrade').then(res => {
      if (res.code === '200') {
        ElMessage.success(res.data || '升级成功') // 弹成功提示
        load()  // 重新加载表格数据（看升级后的结果）
      } else {
        ElMessage.error(res.msg) // 失败弹错误提示
      }
    }).finally(() => { // 不管成功/失败，最后都执行
      data.upgrading = false // 停止转圈
    })
  }).catch(() => {}) // 用户点“取消”，啥也不做
}

// 加载教师列表（调后端/teacher/selectAll接口）
request.get('/teacher/selectAll').then(res => {
  data.teacherList = res.data
})

// 核心加载数据函数：调后端分页查询接口，渲染表格
const load = () => {
  // GET请求：地址/classroom/selectPage；params是传的参数（页码、每页条数、查询年级）
  request.get('/classroom/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      grade: data.grade
    }
  }).then(res => {
    // 后端返回成功
    if (res.code === '200') {
      // 把后端返回的列表赋值给tableData（没有就给空数组）
      data.tableData = res.data?.list || [];
      // 把总条数赋值给total（没有就给0）
      data.total = res.data?.total || 0;

      // 强制刷新表格：因为Vue的响应式可能没检测到数组变化，用[...arr]新建数组触发更新
      data.tableData = [...data.tableData];

      // 控制台打印数据（调试用）
      console.log('当前表格数据：', data.tableData);
    } else {
      ElMessage.error(res.msg) // 失败弹错误
    }
  })
}
// 页面加载时自动执行load()，显示初始数据
load()

// 新增按钮点击函数：打开新增弹窗
const handleAdd = () => {
  // 清空表单数据（初始化）
  data.form = {
    grade: '',
    room: '',
    displayName: '',  // 初始化展示名
    gradeLevel: '',   // 初始化年级数字
    isGraduated: 0,   // 默认非毕业班
    remark: ''
  }
  data.formVisible = true // 显示弹窗
}

// 编辑按钮点击函数：打开编辑弹窗，传当前行数据
const handleEdit = (row) => {
  console.log('编辑的班级数据：', row)  // 控制台打印（调试）
  // 深拷贝行数据到form：防止修改form时直接改表格数据（JSON.parse+JSON.stringify是简单的深拷贝）
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true // 显示弹窗
}

// 新增保存函数：调后端新增接口
const add = () => {
  // 如果选了年级和班级，自动生成展示名和年级数字
  if (data.form.grade && data.form.room) {
    data.form.displayName = data.form.grade + '（' + data.form.room + '）班'; // 比如“一（1）班”
    const gradeMap = {'一':'1', '二':'2', '三':'3', '四':'4', '五':'5', '六':'6'}; // 年级映射表
    data.form.gradeLevel = gradeMap[data.form.grade] || ''; // 把“一”转成“1”
  }

  console.log('保存的班级数据：', data.form); // 调试用

  // POST请求：地址/classroom/add；传form数据
  request.post('/classroom/add', data.form).then(res => {
    if (res.code === '200') {
      load() // 重新加载表格
      ElMessage.success('操作成功') // 成功提示
      data.formVisible = false // 关闭弹窗
    } else {
      ElMessage.error(res.msg) // 失败提示
    }
  })
}

// 编辑保存函数：调后端修改接口
const update = () => {
  // 如果修改了年级或班级，且不是毕业班，自动更新展示名
  if (data.form.grade && data.form.room && data.form.isGraduated !== 1) {
    data.form.displayName = data.form.grade + '（' + data.form.room + '）班';
    const gradeMap = {'一':'1', '二':'2', '三':'3', '四':'4', '五':'5', '六':'6'};
    data.form.gradeLevel = gradeMap[data.form.grade] || '';
  }

  // PUT请求：地址/classroom/update；传form数据
  request.put('/classroom/update', data.form).then(res => {
    if (res.code === '200') {
      load() // 重新加载表格
      ElMessage.success('操作成功')
      data.formVisible = false // 关闭弹窗
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存按钮函数：先校验表单，再判断新增/编辑
const save = () => {
  // 调用表单校验：formRef.value是表单实例；validate是校验函数；valid是校验结果（true=通过）
  formRef.value.validate(valid => {
    if (valid) {
      // 如果form里有id（编辑），调update()；否则调add()（新增）
      data.form.id ? update() : add()
    }
  })
}

// 删除函数：调后端删除接口
const handleDelete = (id) => {
  // 弹确认框：提示删除风险
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    // DELETE请求：地址/classroom/delete/{id}；传id
    request.delete('/classroom/delete/' + id).then(res => {
      if (res.code === '200') {
        load() // 重新加载表格
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {}) // 点取消啥也不做
}

// 重置函数：清空查询条件，重新加载
const reset = () => {
  data.grade = null // 清空年级输入框
  load() // 重新加载数据（查所有）
}

// 页码改变函数：切换页码时执行
const handleCurrentChange = (val) => {
  console.log('当前页码变为：', val); // 调试
  data.pageNum = val; // 更新当前页码
  load(); // 重新加载当前页数据
}

// 每页条数改变函数：改每页条数时执行
const handleSizeChange = (val) => {
  console.log('每页条数变为：', val); // 调试
  data.pageSize = val; // 更新每页条数
  data.pageNum = 1; // 重置到第1页（比如从10条/页改20条/页，回到第一页）
  load();  // 重新加载
}
</script>