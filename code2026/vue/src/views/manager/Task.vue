<template>
  <div class="task-container">

    <!-- 搜索区域 -->
    <!-- 通过任务名称和家委筛选任务列表 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.taskName" clearable style="width: 300px; margin-right: 10px" placeholder="任务名称"></el-input>
      <el-select v-model="data.committeeId" clearable placeholder="请选择家委" style="width: 200px; margin-right: 10px">
        <el-option
            v-for="item in data.committeeList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        ></el-option>
      </el-select>
      <!-- 触发 load 方法重新加载表格数据 -->
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <!-- 任务列表表格 -->
    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增任务</el-button>
      </div>
      <el-table :data="data.tableData" stripe border style="width: 100%">
        <el-table-column prop="name" label="任务名称" min-width="150"></el-table-column>
        <el-table-column prop="img" label="任务图片" width="120">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported style="width: 80px; height: 80px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="任务描述" width="120">
          <template #default="scope">
            <el-button type="primary" @click="viewDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>

        <!-- 任务清单列 -->
        <el-table-column label="任务清单" min-width="400">
          <template #default="scope">
            <el-skeleton v-if="scope.row.loadingTaskList" :rows="2" animated />
            <div v-else style="width: 100%">
              <div v-if="scope.row.taskList && scope.row.taskList.length > 0">
                <div v-for="(item, idx) in scope.row.taskList" :key="idx"
                     style="width: 100%; margin: 6px 0; padding: 8px; border: 1px solid #e5e7eb; border-radius: 6px; background: #f9fafb; box-sizing: border-box;">
                  <div style="margin-bottom: 4px;"><strong>📝 内容：</strong>{{ item.content }}</div>
                  <div style="margin-bottom: 4px;">
                    <strong>🎯 技能：</strong>
                    <el-tag type="success" size="small">{{ item.skillName || '未指定技能' }}</el-tag>
                  </div>
                  <div><strong>⏱️ 工作量：</strong>{{ item.workloadHours }} 小时</div>
                  <div style="margin-top: 4px;">
                    <strong>🔖 状态：</strong>
                    <el-tag :type="item.status === '完成' ? 'success' : 'info'" size="small">{{ item.status || '待完成' }}</el-tag>
                  </div>
                </div>
              </div>
              <div v-else style="color: #9ca3af; text-align: center; padding: 10px;">暂无任务清单</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="views" label="浏览量" width="80"></el-table-column>
        <el-table-column prop="start" label="开始时间" width="150"></el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="150"></el-table-column>
        <el-table-column prop="status" label="任务状态" width="100">
          <template #default="scope">
            <!-- 任务状态通过getStatusType映射标签颜色：未开始(info)、进行中(warning)、已结束(danger)、已完成(success)-->
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="committeeName" label="关联家委" min-width="120"></el-table-column>
        <el-table-column prop="teacherName" label="发布教师" min-width="100"></el-table-column>
        <el-table-column label="推荐" width="80">
          <template #default="scope">
            <!-- 绑定recommendActive（由后端字段recommend转换：'是'->true，'否'->false） -->
            <el-switch
                @change="(newVal) => updateRecommend(scope.row, newVal)"
                style="--el-switch-on-color: #13ce66;"
                v-model="scope.row.recommendActive"
                :active-value="true"
                :inactive-value="false"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="150">
          <template #default="scope">
            <!-- 编辑和删除按钮，分别调用handleEdit和handleDelete -->
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div style="margin-top: 20px; text-align: right;">
        <el-pagination
            @current-change="(page) => { data.pageNum = page; load() }"
            background
            layout="total, prev, pager, next"
            v-model:page-size="data.pageSize"
            v-model:current-page="data.pageNum"
            :total="data.total"
        />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <!-- 任务名称（必填）、图片上传（必填）、富文本描述（必填）、开始时间、截止时间-->
    <el-dialog
        :title="data.form.id ? '编辑任务' : '新增任务'"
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

        <!-- 可添加/删除清单项，每个清单项包含：工作内容（文本域）、所需技能（下拉，数据来自技能表）、工作量（数字输入框，步长0.5） -->
        <el-form-item label="任务清单" required>
          <el-button type="primary" @click="addTaskListItem">添加清单项</el-button>
          <div style="margin-top: 12px; margin-left: 12px; width: 100%;">
            <div
                v-for="(item, idx) in data.form.taskList"
                :key="idx"
                style="display: flex; gap: 16px; align-items: flex-start; margin-bottom: 12px; width: 100%;"
            >
              <el-form-item
                  :prop="`taskList[${idx}].content`"
                  :rules="[ { required: true, message: '工作内容不能为空', trigger: 'blur' } ]"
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
                  :rules="[ { required: true, message: '请选择关联技能', trigger: 'change' } ]"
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

            <div v-if="data.form.taskList.length === 0" style="color: #9ca3af; padding: 20px; text-align: center; border: 1px dashed #d1d5db; border-radius: 8px;">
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

        <!-- 关联家委（下拉，数据来自家委表）、发布教师（下拉，数据来自教师表）、推荐（是/否） -->
        <el-form-item prop="committeeId" label="关联家委">
          <el-select v-model="data.form.committeeId" placeholder="请选择关联家委" style="width: 100%">
            <el-option
                v-for="item in data.committeeList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item prop="teacherId" label="发布教师">
          <el-select v-model="data.form.teacherId" placeholder="请选择发布教师" style="width: 100%">
            <el-option
                v-for="item in data.teacherList"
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

    <!-- 详情查看弹窗 通过 v-html 渲染富文本内容-->
    <el-dialog title="任务详情" v-model="data.viewVisible" width="50%">
      <div v-html="data.detailDescription" class="editor-content-view"></div>
      <template #footer>
        <el-button @click="data.viewVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, onBeforeUnmount, shallowRef, onMounted } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";
import '@wangeditor/editor/dist/css/style.css';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload';
const formRef = ref();

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {
    //taskList是动态数组，存储每个清单项
    taskList: [],
    committeeId: null,
    teacherId: null,
    status: '未开始',
    recommend: '否',
    skillIds: []
  },
  tableData: [],
  teacherList: [],
  committeeList: [],
  skillList: [],
  taskName: '',
  committeeId: null,
  viewVisible: false,
  detailDescription: '',
  rules: {
    name: [ { required: true, message: '请输入任务名称', trigger: 'blur' } ],
    img: [ { required: true, message: '请上传图片', trigger: 'blur' } ],
    description: [ { required: true, message: '请输入任务详情', trigger: 'blur' } ],
    start: [ { required: true, message: '请选择开始时间', trigger: 'change' } ],
    deadline: [ { required: true, message: '请选择截止时间', trigger: 'change' } ],
    committeeId: [ { required: true, message: '请选择关联家委', trigger: 'change' } ],
    teacherId: [ { required: true, message: '请选择发布教师', trigger: 'change' } ],
    taskList: [
      {
        required: true,
        validator: (rule, value, callback) => {
          if (!value || value.length === 0) callback(new Error('至少需要添加1条任务清单'));
          else callback();
        },
        trigger: 'change'
      }
    ]
  }
});

//加载辅助数据的方法
//加载教师列表 获取所有教师
const loadTeacherList = () => {
  request.get('/teacher/selectAll').then(res => {
    if (res && res.code === '200') {
      data.teacherList = res.data || [];
    } else {
      ElMessage.error('加载教师列表失败');
    }
  });
};
//加载所有家委 获取所有家委
const loadCommitteeList = () => {
  request.get('/committee/selectAll').then(res => {
    if (res.code === '200') {
      data.committeeList = res.data || [];
    } else {
      ElMessage.error('加载家委列表失败');
    }
  });
};
//加载技能列表 获取启用的技能列表
const loadSkills = () => {
  request.get('/skill/selectAll', { params: { status: '启用' } }).then(res => {
    if (res && res.code == 200) data.skillList = res.data || [];
  });
};

// 加载任务列表
const load = () => {
  //分页查询任务（管理员视角），支持按名称、家委筛选
  request.get('/task/admin/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      //||undefined确保空字符串不会作为参数发送
      name: data.taskName || undefined,
      committeeId: data.committeeId || undefined
    }
  }).then(res => {
    if (res.data?.list) {
      data.tableData = res.data.list;
      data.total = res.data.total;

      data.tableData.forEach(v => {
        v.loadingTaskList = true;
        v.taskList = [];

        //前端动态计算任务状态（保留“已完成”不被覆盖）
        //“已完成”是终态，一旦设置不会自动改变
        if (v.status !== '已完成') {
          const now = new Date();
          const startDate = v.start ? new Date(v.start) : null;
          const deadlineDate = v.deadline ? new Date(v.deadline) : null;

          if (!startDate || !deadlineDate) v.status = '已结束';
          else if (now < startDate) v.status = '未开始';
          else if (now >= startDate && now <= deadlineDate) v.status = '进行中';
          else v.status = '已结束';
        }

        v.recommendActive = v.recommend === '是';

        request.get(`/taskList/selectByTaskId/${v.id}`)
            .then(taskRes => {
              let list = [];
              if (Array.isArray(taskRes)) list = taskRes;
              else if (taskRes && taskRes.code === '200' && Array.isArray(taskRes.data)) list = taskRes.data;

              const processedList = list.map(item => ({
                ...item,
                workloadHours: (item.workloadHours ?? item.workload_hours ?? 0).toFixed(1),
                skillName: item.skillName || '未指定技能',
                status: item.status || '待完成'
              }));
              //将处理后的清单数组赋给当前任务对象的 taskList 属性
              v.taskList = processedList;
              v.loadingTaskList = false;
              data.tableData = [...data.tableData];
            })
            .catch(() => {
              //请求失败时，清空清单并关闭骨架屏，同样强制刷新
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
    //如果主接口请求失败，清空表格数据和总数，避免显示旧数据
    console.error('加载失败:', err);
    data.tableData = [];
    data.total = 0;
  });
};

// 新增任务 清空表单，打开弹窗
const handleAdd = () => {
  loadSkills();
  data.form = {
    name: '',
    img: '',
    description: '',
    start: '',
    deadline: '',
    status: '未开始',
    recommend: '否',
    teacherId: null,
    committeeId: null,
    skillIds: [],
    taskList: []
  };
  data.formVisible = true;
};

// 编辑任务（管理员可编辑任何状态的任务）
const handleEdit = (row) => {
  loadSkills();
  //深拷贝当前行数据到data.form，确保任务清单数组正确复制
  data.form = JSON.parse(JSON.stringify(row));
  if (data.form.taskList) {
    data.form.taskList = data.form.taskList.map(item => ({
      ...item,
      workloadHours: item.workloadHours || 0
    }));
  }
  if (!data.form.taskList) data.form.taskList = [];
  if (!data.form.skillIds) data.form.skillIds = [];
  data.formVisible = true;
};

// 新增保存
const add = () => {
  //调用POST/task/admin/add，传递完整表单数据（包含任务基本信息+taskList数组）
  request.post('/task/admin/add', data.form).then(res => {
    if (res && res.code === '200') {
      load();
      ElMessage.success('任务新增成功');
      data.formVisible = false;
    } else {
      ElMessage.error('新增失败：' + (res?.msg || '未知错误'));
    }
  }).catch(err => {
    ElMessage.error('新增失败：' + err.message);
  });
};

// 编辑保存
const update = () => {
  request.put('/task/admin/update', data.form).then(res => {
    if (res && res.code === '200') {
      load();
      ElMessage.success('任务编辑成功');
      data.formVisible = false;
    } else {
      ElMessage.error('编辑失败：' + (res?.msg || '未知错误'));
    }
  }).catch(err => {
    ElMessage.error('编辑失败：' + err.message);
  });
};

//保存
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      //先校验表单，若通过则根据有无id决定调用add或update
      data.form.id ? update() : add();
    } else {
      ElMessage.warning('请完善表单必填项');
    }
  });
};

// 删除任务（管理员可删除任何状态的任务）
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' })
      .then(() => {
        request.delete(`/task/admin/delete/${id}`).then(res => {
          if (res && res.code === '200') {
            load();
            ElMessage.success('任务删除成功');
          } else {
            ElMessage.error('删除失败：' + (res?.msg || '未知错误'));
          }
        }).catch(err => {
          ElMessage.error('删除失败：' + err.message);
        });
      })
      .catch(() => {});
};

// 重置搜索
const reset = () => {
  data.taskName = '';
  data.committeeId = null;
  data.pageNum = 1;
  load();
};

// 更新推荐状态（管理员可修改任何状态的推荐）
const updateRecommend = (row, newVal) => {
  const recommendStatus = newVal ? '是' : '否';
  request.put('/task/updateRecommend', {
    id: row.id,
    recommend: recommendStatus
  }).then(res => {
    if (res && res.code === '200') {
      row.recommend = recommendStatus;
      row.recommendActive = newVal;
      ElMessage.success('推荐状态更新成功');
    } else {
      row.recommendActive = !newVal;
      ElMessage.error(res?.msg || '更新失败');
    }
  }).catch(err => {
    row.recommendActive = !newVal;
    ElMessage.error('更新失败：' + err.message);
  });
};

// 查看详情
const viewDetail = (row) => {
  data.detailDescription = row.description;
  data.viewVisible = true;
};

// 图片上传成功
const handleImgSuccess = (res) => {
  data.form.img = res.data;
};

//任务清单操作
//添加清单项时设置默认工作量0.5小时，状态为待完成
const addTaskListItem = () => {
  data.form.taskList.push({
    content: '',
    skillId: null,
    workloadHours: 0.5,
    status: '待完成'
  });
};
const removeTaskListItem = (idx) => {
  data.form.taskList.splice(idx, 1);
};

// 状态计算
const handleDateChange = () => {
  const { start, deadline } = data.form;
  if (!start || !deadline) return;
  const now = new Date();
  const startDate = new Date(start);
  const deadlineDate = new Date(deadline);
  if (now < startDate) data.form.status = '未开始';
  else if (now >= startDate && now <= deadlineDate) data.form.status = '进行中';
  else data.form.status = '已结束';
};

// 状态标签样式
const getStatusType = (status) => {
  switch (status) {
    case '未开始': return 'info';
    case '进行中': return 'warning';
    case '已结束': return 'danger';
    case '已完成': return 'success';
    default: return 'info';
  }
};

// wangEditor 初始化
const baseUrl = import.meta.env.VITE_BASE_URL;
const editorRef = shallowRef();
const mode = 'default';
const editorConfig = { MENU_CONF: {} };
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',
  fieldName: 'file',
  onSuccess: (file, res) => {
    if (res.code === 200) return res.data;
    else {
      ElMessage.error('图片上传失败：' + res.msg);
      return null;
    }
  }
};
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});
const handleCreated = (editor) => {
  editorRef.value = editor;
};

// 挂载 生命周期
onMounted(() => {
  loadTeacherList();
  loadCommitteeList();
  loadSkills();
  load();
});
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