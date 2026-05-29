<template>
  <div class="task-container">

    <!-- 搜索区域 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.currentCommitteeId" placeholder="请选择家委" @change="load" style="width: 200px; margin-right: 10px">
        <el-option
            v-for="item in data.committeeList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        ></el-option>
      </el-select>
      <el-input v-model="data.taskName" style="width: 300px; margin-right: 10px" placeholder="请输入名称查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 任务列表区域 -->
    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="name" label="任务名称" width="120"></el-table-column>
        <el-table-column prop="img" label="任务图片" width="120">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported style="width: 80px; height: 80px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="任务描述" width="120">
          <template #default="scope">
            <el-button type="primary" @click="view(scope.row.description)">查看详情</el-button>
          </template>
        </el-table-column>

        <!-- 任务清单列（包含状态） -->
        <el-table-column label="任务清单" width="400">
          <template #default="scope">
            <el-skeleton v-if="scope.row.loadingTaskList" :rows="2" animated/>
            <div v-else>
              <div v-if="scope.row.taskList && scope.row.taskList.length > 0">
                <div v-for="(item, idx) in scope.row.taskList" :key="idx"
                     style="width:300px; margin: 6px 0; padding: 8px; border: 1px solid #e5e7eb; border-radius: 6px; background: #f9fafb;">
                  <div style="margin-bottom: 4px;"><strong>📝 内容：</strong>{{ item.content }}</div>
                  <div style="margin-bottom: 4px;">
                    <strong>🎯 技能：</strong>
                    <el-tag type="success" size="small">{{ item.skillName || '未指定技能' }}</el-tag>
                  </div>
                  <div><strong>⏱️ 工作量：</strong>{{ item.workloadHours }} 小时</div>
                  <!-- 清单状态标签 -->
                  <div style="margin-top: 4px;">
                    <strong>🔖 状态：</strong>
                    <el-tag :type="item.status === '完成' ? 'success' : 'info'" size="small">{{
                        item.status || '待完成'
                      }}
                    </el-tag>
                  </div>
                  <div style="margin-top: 8px; text-align: right;">
                    <!-- 传入清单状态 item.status -->
                    <el-button type="info" size="small"
                               @click="showAssignDialog(scope.row.id, item.id, item.workloadHours, item.status)">分配详情
                    </el-button>
                  </div>
                </div>
              </div>
              <div v-else style="color: #9ca3af; text-align: center; padding: 10px;">暂无任务清单</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="views" label="浏览量" width="100"></el-table-column>
        <el-table-column prop="start" label="开始时间" width="150"></el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="150"></el-table-column>
        <el-table-column prop="status" label="任务状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="committeeName" label="关联家委" width="120"></el-table-column>
        <el-table-column label="推荐" width="100">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 8px;">
              <span>{{ scope.row.recommend === '是' ? '是' : '否' }}</span>
              <el-switch
                  @change="(newVal) => updateRecommend(scope.row, newVal)"
                  style="--el-switch-on-color: #13ce66; width: 40px;"
                  v-model="scope.row.recommendActive"
                  :active-value="true"
                  :inactive-value="false"
                  :disabled="scope.row.status === '已完成'"
              ></el-switch>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="发布者" width="100"></el-table-column>
        <el-table-column label="操作" align="center" width="160">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)" :disabled="scope.row.status === '已完成'">编辑
            </el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)" :disabled="scope.row.status === '已完成'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页区域 -->
    <div class="card">
      <el-pagination @current-change="(page) => { data.pageNum = page; load() }" background
                     layout="total, prev, pager, next" v-model:page-size="data.pageSize"
                     v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <!-- 新增/编辑弹窗（保持原样） -->
    <el-dialog
        title="任务信息"
        width="85%"
        v-model="data.formVisible"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="data.form"
          :rules="data.rules"
          label-width="100px"
          style="padding-right: 20px; padding-top: 10px"
      >
        <el-form-item prop="name" label="任务名称">
          <el-input v-model="data.form.name" placeholder="请输入任务名称"></el-input>
        </el-form-item>
        <el-form-item prop="img" label="任务图片">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="任务清单" required>
          <el-button type="primary" @click="addTaskListItem">添加清单项</el-button>
          <div style="margin-top: 12px;margin-left: 12px">
            <div
                v-for="(item, idx) in data.form.taskList"
                :key="idx"
                style="display: flex; gap: 16px; align-items: flex-start; margin-bottom: 12px;"
            >
              <el-form-item
                  :prop="`taskList[${idx}].content`"
                  :rules="[
                  { required: true, message: '工作内容不能为空', trigger: 'blur' }
                ]"
                  label="工作内容"
                  label-width="80px"
                  style="margin: 0; flex: 4; border: 1px solid #e5e7eb; border-radius: 8px; padding: 12px; background: #f9fafb;"
              >
                <el-input
                    v-model="item.content"
                    placeholder="请输入具体工作内容"
                    type="textarea"
                    :rows="2"
                ></el-input>
              </el-form-item>

              <el-form-item
                  :prop="`taskList[${idx}].skillId`"
                  :rules="[
                  { required: true, message: '请选择关联技能', trigger: 'change' }
                ]"
                  label="所需技能"
                  label-width="80px"
                  style="margin: 0; flex: 2; border: 1px solid #e5e7eb; border-radius: 8px; padding: 12px; background: #f9fafb;"
              >
                <el-select v-model="item.skillId" placeholder="选择技能标签" style="width: 100%">
                  <el-option
                      v-for="skill in data.skillList"
                      :key="skill.id"
                      :label="skill.name"
                      :value="skill.id"
                  ></el-option>
                </el-select>
              </el-form-item>

              <el-form-item
                  :prop="`taskList[${idx}].workloadHours`"
                  :rules="[
                  { required: true, message: '工作量不能为空', trigger: 'blur' },
                  { type: 'number', min: 0.5, message: '工作量最小为0.5小时', trigger: 'blur' }
                ]"
                  label="工作量"
                  label-width="80px"
                  style="margin: 0; flex: 1.8; border: 1px solid #e5e7eb; border-radius: 8px; padding: 12px; background: #f9fafb;"
              >
                <el-input-number
                    v-model="item.workloadHours"
                    placeholder="小时"
                    :min="0.5"
                    :step="0.5"
                    :precision="1"
                    controls-position="right"
                    style="width: 100%; min-width: 120px;"
                ></el-input-number>
              </el-form-item>

              <el-button
                  type="danger"
                  size="small"
                  @click="removeTaskListItem(idx)"
                  style="margin-top: 32px; align-self: flex-end;"
              >
                删除
              </el-button>
            </div>

            <div v-if="data.form.taskList.length === 0"
                 style="color: #9ca3af; padding: 20px; text-align: center; border: 1px dashed #d1d5db; border-radius: 8px;">
              暂无任务清单，请点击「添加清单项」新增
            </div>
          </div>
        </el-form-item>

        <el-form-item prop="start" label="开始时间">
          <el-date-picker
              v-model="data.form.start"
              type="date"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DD"
              @change="handleDateChange"
              style="width: 200px"
          />
        </el-form-item>
        <el-form-item prop="deadline" label="截止时间">
          <el-date-picker
              v-model="data.form.deadline"
              type="date"
              placeholder="选择截止时间"
              value-format="YYYY-MM-DD"
              @change="handleDateChange"
              style="width: 200px"
          />
        </el-form-item>

        <el-form-item prop="status" label="任务状态">
          <el-radio-group v-model="data.form.status" disabled>
            <el-radio-button label="未开始" value="未开始"></el-radio-button>
            <el-radio-button label="进行中" value="进行中"></el-radio-button>
            <el-radio-button label="已结束" value="已结束"></el-radio-button>
          </el-radio-group>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">
            状态由开始/截止时间自动计算，不可手动修改
          </div>
        </el-form-item>

        <el-form-item label="发布者" prop="teacherName">
          <el-input v-model="data.form.teacherName" disabled></el-input>
        </el-form-item>

        <!-- 关联家委 - 只显示当前教师管理的家委 -->
        <el-form-item label="关联家委" prop="committeeId">
          <el-select v-model="data.form.committeeId" placeholder="请选择关联家委" style="width: 100%">
            <el-option
                v-for="item in data.parentCommitteeList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item prop="recommend" label="推荐">
          <el-radio-group v-model="data.form.recommend">
            <el-radio-button label="否" value="否"></el-radio-button>
            <el-radio-button label="是" value="是"></el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item prop="description" label="任务描述">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 250px; overflow-y: hidden;"
                v-model="data.form.description"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情查看弹窗 -->
    <el-dialog
        title="任务详情"
        v-model="data.viewVisible"
        width="50%"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <div class="editor-content-view" style="padding: 20px" v-html="data.description"></div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.viewVisible = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配详情弹窗（基于清单状态只读） -->
    <el-dialog
        title="分配详情"
        v-model="data.assignDialogVisible"
        width="600px"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <div>
        <el-table :data="data.assignList" stripe border style="margin-bottom: 16px;">
          <el-table-column prop="parentName" label="家长姓名" width="150"></el-table-column>
          <el-table-column prop="assignedWorkload" label="工作量（小时）" width="150">
            <template #default="scope">
              <el-input-number
                  v-model="scope.row.assignedWorkload"
                  :min="0.5"
                  :step="0.5"
                  :precision="1"
                  size="small"
                  controls-position="right"
                  :disabled="data.currentListStatus === '完成'"
              ></el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="scope">
              <el-button type="danger" size="small" @click="removeAssignItem(scope.$index)"
                         :disabled="data.currentListStatus === '完成'">移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="display: flex; gap: 8px; align-items: center;">
          <el-select v-model="data.newAssignParentId" placeholder="选择家长" style="width: 200px;"
                     :disabled="data.currentListStatus === '完成'">
            <el-option
                v-for="p in data.parentOptions"
                :key="p.id"
                :label="p.name"
                :value="p.id"
            ></el-option>
          </el-select>
          <el-input-number
              v-model="data.newAssignWorkload"
              :min="0.5"
              :step="0.5"
              :precision="1"
              controls-position="right"
              style="width: 120px;"
              :disabled="data.currentListStatus === '完成'"
          ></el-input-number>
          <el-button type="primary" @click="addAssignItem" :disabled="data.currentListStatus === '完成'">添加
          </el-button>
        </div>
      </div>
      <template #footer>
        <span>
          <el-button @click="data.assignDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAssign" :disabled="data.currentListStatus === '完成'">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, watch, onBeforeUnmount, shallowRef, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import {useRouter, useRoute} from 'vue-router'
import '@wangeditor/editor/dist/css/style.css'
import {Editor, Toolbar} from '@wangeditor/editor-for-vue'

const router = useRouter()
const route = useRoute()
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
const formRef = ref()

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {
    taskList: [],
    committeeId: null,
    status: '未开始',
    recommend: '否',
    skillIds: []
  },
  assignDialogVisible: false,
  currentTaskId: null,
  currentTaskListId: null,
  assignList: [],
  parentOptions: [],
  newAssignParentId: null,
  newAssignWorkload: 0.5,
  currentTaskListWorkload: 0,
  currentListStatus: '', // 新增：当前清单状态
  currentTeacher: null,
  tableData: [],
  teacherList: [],
  classroomList: [],
  skillList: [],
  parentCommitteeList: [],
  taskName: null,
  viewVisible: false,
  description: null,
  currentCommitteeId: null,  // 当前选中的家委ID
  committeeList: [],  // 教师管理的家委列表
  rules: {
    name: [{required: true, message: '请输入任务名称', trigger: 'blur'}],
    img: [
      {
        required: true,
        message: '请上传图片',
        trigger: 'blur',
        validator: (rule, value, callback) => {
          if (data.form.id && data.form.img) {
            callback();
          } else if (!value) {
            callback(new Error('请上传图片'));
          } else {
            callback();
          }
        }
      },
    ],
    description: [{required: true, message: '请输入任务详情', trigger: 'blur'}],
    start: [{required: true, message: '请选择开始时间', trigger: 'change'}],
    deadline: [{required: true, message: '请选择截止时间', trigger: 'change'}],
    committeeId: [{required: true, message: '请选择关联家委', trigger: 'change'}],
    taskList: [
      {
        required: true,
        validator: (rule, value, callback) => {
          if (!value || value.length === 0) {
            callback(new Error('至少需要添加1条任务清单'));
          } else {
            callback();
          }
        },
        trigger: 'change'
      }
    ]
  }
})

// 加载教师管理的家委列表
const loadCommittees = () => {
  const currentTeacher = getCurrentTeacher();
  if (currentTeacher) {
    request.get(`/committee/selectByTeacherId/${currentTeacher.id}`).then(res => {
      console.log('家委列表返回:', res);
      if (res.code === '200' && res.data && res.data.length > 0) {
        data.committeeList = res.data;
        // 默认选择第一个家委
        data.currentCommitteeId = res.data[0].id;
        // 加载任务列表
        load().then(() => {
          checkRouteAndOpenAssign();  // 加载完成后检查路由参数
        });
      } else {
        // 没有家委，显示空列表
        console.log('没有找到家委');
        data.tableData = [];
        data.total = 0;
      }
    }).catch(err => {
      console.error('加载家委列表失败:', err);
      data.tableData = [];
      data.total = 0;
    });
  } else {
    console.log('未获取到教师信息');
  }
}

// 修改 showAssignDialog 以接收清单状态
const showAssignDialog = (taskId, taskListId, workload, listStatus) => {
  data.currentTaskId = taskId
  data.currentTaskListId = taskListId
  data.currentTaskListWorkload = Number(workload) || 0
  data.currentListStatus = listStatus  // 存储清单状态
  loadParentOptions(taskId)
  loadAssignList(taskListId)
  data.assignDialogVisible = true
}

const loadParentOptions = (taskId) => {
  request.get(`/task/getParentList/${taskId}`).then(res => {
    if (res.code === '200') {
      data.parentOptions = res.data || []
    } else {
      ElMessage.error('获取家长列表失败：' + res.msg)
    }
  }).catch(err => {
    ElMessage.error('获取家长列表失败：' + err.message)
  })
}

const loadAssignList = (taskListId) => {
  request.get(`/taskList/assign/${taskListId}`).then(res => {
    if (res.code === '200') {
      data.assignList = res.data || []
    } else {
      ElMessage.error('获取分配记录失败：' + res.msg)
    }
  }).catch(err => {
    ElMessage.error('获取分配记录失败：' + err.message)
  })
}

const addAssignItem = () => {
  if (data.currentListStatus === '完成') return  // 清单完成则不可操作
  if (!data.newAssignParentId) {
    ElMessage.warning('请选择家长')
    return
  }
  if (!data.newAssignWorkload || data.newAssignWorkload <= 0) {
    ElMessage.warning('请输入大于0的工作量')
    return
  }

  let currentTotal = data.assignList.reduce((sum, item) => sum + (Number(item.assignedWorkload) || 0), 0)
  let newWorkload = Number(data.newAssignWorkload)
  if (currentTotal + newWorkload > data.currentTaskListWorkload) {
    ElMessage.warning(`总工作量不能超过清单工作量 ${data.currentTaskListWorkload} 小时`)
    return
  }

  const exists = data.assignList.some(a => a.parentId === data.newAssignParentId)
  if (exists) {
    ElMessage.warning('该家长已分配，如需修改请先移除')
    return
  }

  const parent = data.parentOptions.find(p => p.id === data.newAssignParentId)
  if (!parent) return

  data.assignList.push({
    id: null,
    taskListId: data.currentTaskListId,
    parentId: data.newAssignParentId,
    parentName: parent.name,
    assignedWorkload: newWorkload
  })

  data.newAssignParentId = null
  data.newAssignWorkload = 0.5
}

const removeAssignItem = (index) => {
  if (data.currentListStatus === '完成') return
  data.assignList.splice(index, 1)
}

const saveAssign = () => {
  if (data.currentListStatus === '完成') return
  if (data.assignList.length === 0) {
    ElMessage.warning('至少分配一个家长')
    return
  }

  let total = data.assignList.reduce((sum, item) => sum + (Number(item.assignedWorkload) || 0), 0)
  if (total > data.currentTaskListWorkload) {
    ElMessage.warning(`分配总工作量不能超过清单工作量 ${data.currentTaskListWorkload} 小时`)
    return
  }

  const payload = {
    taskListId: data.currentTaskListId,
    assignList: data.assignList.map(item => ({
      parentId: item.parentId,
      assignedWorkload: item.assignedWorkload
    }))
  }

  request.post('/taskList/assign/save', payload).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      data.assignDialogVisible = false
      load()
    } else {
      ElMessage.error('保存失败：' + res.msg)
    }
  }).catch(err => {
    ElMessage.error('保存失败：' + err.message)
  })
}

// ---------- 通用函数：获取当前登录教师 ----------
const getCurrentTeacher = () => {
  const userStr = localStorage.getItem('user');
  return userStr ? JSON.parse(userStr) : null;
}

// ---------- 加载技能列表 ----------
const loadSkills = () => {
  request.get('/skill/selectAll', {params: {status: '启用'}}).then(res => {
    if (res && res.code == 200) {
      data.skillList = res.data || [];
    } else {
      data.skillList = [];
    }
  }).catch(err => {
    console.error('加载技能列表失败:', err);
    data.skillList = [];
  });
};

// ---------- wangEditor 初始化 ----------
const baseUrl = import.meta.env.VITE_BASE_URL
const editorRef = shallowRef()
const mode = 'default'
const editorConfig = {MENU_CONF: {}}
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',
  fieldName: 'file',
  onSuccess: (file, res) => {
    if (res.code === 200) {
      return res.data;
    } else {
      ElMessage.error('图片上传失败：' + res.msg);
      return null;
    }
  }
}
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
const handleCreated = (editor) => {
  editorRef.value = editor
}

const view = (description) => {
  data.description = description
  data.viewVisible = true
}

const handleImgSuccess = (res) => {
  data.form.img = res.data
}

request.get('/teacher/selectAll').then(res => {
  data.teacherList = (res && res.code === '200') ? res.data : [];
})

request.get('/classroom/selectAll').then(res => {
  data.classroomList = (res && res.code === '200') ? res.data : [];
})

const handleDateChange = () => {
  const {start, deadline} = data.form;
  if (!start || !deadline) return;
  const now = new Date();
  const startDate = new Date(start);
  const deadlineDate = new Date(deadline);

  if (now < startDate) {
    data.form.status = '未开始';
  } else if (now >= startDate && now <= deadlineDate) {
    data.form.status = '进行中';
  } else {
    data.form.status = '已结束';
  }
};

// 状态标签样式（增加“已完成”）
const getStatusType = (status) => {
  switch (status) {
    case '未开始':
      return 'info';
    case '进行中':
      return 'warning';
    case '已结束':
      return 'success';
    case '已完成':
      return 'success';
    default:
      return 'info';
  }
};

const loadParentCommittees = (teacherId) => {
  if (!teacherId) {
    data.parentCommitteeList = []
    data.form.committeeId = null
    return
  }
  request.get(`/committee/selectByTeacherId/${teacherId}`)
      .then(res => {
        if (res && res.code === '200') {
          data.parentCommitteeList = res.data || [];
        } else {
          data.parentCommitteeList = [];
        }
      })
      .catch(err => {
        console.error('加载家委列表失败:', err.message);
        data.parentCommitteeList = [];
      })
}

watch(() => data.form.teacherId, (newTeacherId) => {
  loadParentCommittees(newTeacherId)
  data.form.committeeId = null
})

const load = () => {
  if (!data.currentCommitteeId) {
    data.tableData = [];
    data.total = 0;
    return;
  }

  return request.get('/task/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.taskName,
      committeeId: data.currentCommitteeId  // 添加这个参数
    }
  }).then(res => {
    console.log('完整响应:', res);  // 添加这行调试

    // 尝试多种可能的数据结构
    let list = [];
    let total = 0;

    // 情况1: res.data.list 存在
    if (res.data?.list) {
      list = res.data.list;
      total = res.data.total || list.length;
    }
    // 情况2: res.data 直接是数组（分页数据在 res.data.records）
    else if (res.data?.records) {
      list = res.data.records;
      total = res.data.total || list.length;
    }
    // 情况3: res.data 直接是数组
    else if (Array.isArray(res.data)) {
      list = res.data;
      total = res.data.length;
    }
    // 情况4: res 本身就是数组
    else if (Array.isArray(res)) {
      list = res;
      total = res.length;
    }

    console.log('解析后的任务列表:', list);  // 添加这行调试
    console.log('任务数量:', total);

    if (list.length > 0 || total > 0) {
      data.tableData = list;
      data.total = total;

      // 加载每个任务的任务清单
      data.tableData.forEach(v => {
        v.loadingTaskList = true;
        v.taskList = [];

        // 计算任务状态（但保留“已完成”不被覆盖）
        if (v.status !== '已完成') {
          const now = new Date();
          const startDate = v.start ? new Date(v.start) : null;
          const deadlineDate = v.deadline ? new Date(v.deadline) : null;

          if (!startDate || !deadlineDate) {
            v.status = '已结束';
          } else if (now < startDate) {
            v.status = '未开始';
          } else if (now >= startDate && now <= deadlineDate) {
            v.status = '进行中';
          } else {
            v.status = '已结束';
          }
        }

        v.recommendActive = v.recommend === '是';

        request.get(`/taskList/selectByTaskId/${v.id}`)
            .then(taskRes => {
              let list = [];
              if (Array.isArray(taskRes)) {
                list = taskRes;
              } else if (taskRes && taskRes.code === '200' && Array.isArray(taskRes.data)) {
                list = taskRes.data;
              } else {
                list = [];
              }

              const processedList = list.map(item => {
                let workload = item.workloadHours !== undefined ? item.workloadHours : item.workload_hours;
                const workloadHours = workload !== undefined ? Number(workload).toFixed(1) : '0';
                return {
                  ...item,
                  workloadHours,
                  skillName: item.skillName || '未指定技能',
                  status: item.status || '待完成'
                };
              });

              v.taskList = processedList;
              v.loadingTaskList = false;
              data.tableData = [...data.tableData];
            })
            .catch(() => {
              v.taskList = [];
              v.loadingTaskList = false;
              data.tableData = [...data.tableData];
            });
      });

      data.tableData = [...data.tableData];
    } else {
      data.tableData = [];
      data.total = 0;
    }
  }).catch(err => {
    console.error('加载失败:', err);
    data.tableData = [];
    data.total = 0;
  });
};

const handleAdd = () => {
  loadSkills();

  const currentTeacher = getCurrentTeacher();
  if (!currentTeacher) {
    ElMessage.error('未获取到教师信息，请重新登录');
    router.push('/login');
    return;
  }

  data.form = {
    name: '',
    img: '',
    description: '',
    start: '',
    deadline: '',
    status: '未开始',
    recommend: '否',
    teacherId: currentTeacher.id,
    teacherName: currentTeacher.name,
    skillIds: [],
    taskList: [],
    committeeId: data.currentCommitteeId  // 添加这行，使用当前选中的家委
  }

  loadParentCommittees(currentTeacher.id);
  data.formVisible = true
}

const handleEdit = (row) => {
  if (row.status === '已完成') {
    ElMessage.warning('任务已完成，无法编辑');
    return;
  }
  loadSkills();

  const currentTeacher = getCurrentTeacher();
  if (!currentTeacher) {
    ElMessage.error('未获取到教师信息，请重新登录');
    router.push('/login');
    return;
  }

  data.form = JSON.parse(JSON.stringify(row))
  data.form.teacherId = currentTeacher.id;
  data.form.teacherName = currentTeacher.name;

  if (data.form.taskList) {
    data.form.taskList = data.form.taskList.map(item => ({
      ...item,
      workloadHours: item.workloadHours || 0
    }))
  }
  if (!data.form.taskList) data.form.taskList = []
  if (!data.form.skillIds) data.form.skillIds = []

  loadParentCommittees(currentTeacher.id);
  data.formVisible = true
}

const addTaskListItem = () => {
  data.form.taskList.push({
    content: '',
    skillId: null,
    workloadHours: 0.5,
    status: '待完成' // 新增清单默认状态
  })
}

const removeTaskListItem = (idx) => {
  data.form.taskList.splice(idx, 1)
}

const add = () => {
  request.post('/task/add', data.form).then(res => {
    console.log('新增响应:', res);  // 添加这行
    if (res && res.code === '200') {
      ElMessage.success('任务新增成功');
      data.formVisible = false;
      data.pageNum = 1;  // 重置到第一页
      load();  // 重新加载
    } else {
      ElMessage.error('新增失败：' + (res?.msg || '未知错误'));
    }
  }).catch(err => {
    console.error('新增失败:', err);  // 添加这行
    ElMessage.error('新增失败：' + err.message);
  })
}

const updateRecommend = (row, newVal) => {
  if (row.status === '已完成') return;
  const recommendStatus = newVal ? '是' : '否'
  request.put('/task/updateRecommend', {
    id: row.id,
    recommend: recommendStatus
  }).then(res => {
    if (res && res.code === '200') {
      row.recommend = recommendStatus
      row.recommendActive = newVal
      ElMessage.success('推荐状态更新成功')
    } else {
      row.recommendActive = !newVal
      ElMessage.error(res?.msg || '推荐状态更新失败')
    }
  }).catch(err => {
    row.recommendActive = !newVal
    ElMessage.error('推荐状态更新失败：' + err.message)
  })
}

const update = () => {
  request.put('/task/update', data.form).then(res => {
    if (res && res.code === '200') {
      load()
      ElMessage.success('任务编辑成功')
      data.formVisible = false
    } else {
      ElMessage.error('编辑失败：' + (res?.msg || '未知错误'));
    }
  }).catch(err => {
    ElMessage.error('编辑失败：' + err.message)
  })
}

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      data.form.id ? update() : add()
    } else {
      ElMessage.warning('请完善表单必填项')
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', {type: 'warning'}).then(() => {
    request.delete(`/task/delete/${id}`).then(res => {
      if (res && res.code === '200') {
        load()
        ElMessage.success('任务删除成功')
      } else {
        ElMessage.error('删除失败：' + (res?.msg || '未知错误'));
      }
    }).catch(err => {
      ElMessage.error('删除失败：' + err.message)
    })
  }).catch(() => {
    ElMessage.info('已取消删除');
  })
}

const reset = () => {
  data.taskName = null;
  data.pageNum = 1;
  // 不清空 currentCommitteeId，保留选中的家委
  load();
}

const checkRouteAndOpenAssign = () => {
  const taskId = route.query.taskId
  const taskListId = route.query.taskListId
  const openAssign = route.query.openAssign
  if (taskId && taskListId && openAssign === 'true') {
    const task = data.tableData.find(t => t.id === parseInt(taskId))
    if (task && task.taskList) {
      const item = task.taskList.find(li => li.id === parseInt(taskListId))
      if (item) {
        setTimeout(() => {
          // 传入清单状态
          showAssignDialog(task.id, item.id, item.workloadHours, item.status)
        }, 200)
      } else {
        console.warn('未找到对应的任务清单项')
      }
    } else {
      console.warn('未找到对应的任务')
    }
  }
}

onMounted(() => {
  const currentTeacher = getCurrentTeacher();
  if (currentTeacher) {
    data.currentTeacher = currentTeacher;
    loadParentCommittees(currentTeacher.id);
  } else {
    console.log('未找到登录教师信息');
  }
  loadSkills();
  loadClassroomList();
  loadCommittees();
})

const loadClassroomList = () => {
  request.get('/classroom/selectAll').then(res => {
    data.classroomList = (res && res.code === '200') ? res.data : [];
  })
}

window.$data = data;
window.$load = load;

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
</style>