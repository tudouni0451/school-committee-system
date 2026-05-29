import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      redirect: '/manager/home',
      children: [
        { path: 'admin', component: () => import('@/views/manager/Admin.vue')},
        { path: 'home', component: () => import('@/views/manager/Home.vue')},
        { path: 'parent', component: () => import('@/views/manager/Parent.vue')},
        { path: 'password', component: () => import('@/views/manager/Password.vue')},
        { path: 'person', component: () => import('@/views/manager/Person.vue')},
        { path: 'teacher', component: () => import('@/views/manager/Teacher.vue')},
        { path: 'classroom', component: () => import('@/views/manager/Classroom.vue')},
        { path: 'skill', component: () => import('@/views/manager/Skill.vue')},
        { path: 'carousel', component: () => import('@/views/manager/Carousel.vue')},
        { path: 'task', component: () => import('@/views/manager/Task.vue')},
        { path: 'collect', component: () => import('@/views/manager/Collect.vue')},
        { path: 'committee', component: () => import('@/views/manager/Committee.vue')},
      ]
    },
    {
      path: '/front',
      component: () => import('@/views/Front.vue'),
      redirect: '/front/home',
      children: [
        { path: 'home', component: () => import('@/views/front/Home.vue')},
        { path: 'password', component: () => import('@/views/front/Password.vue')},
        { path: 'person', component: () => import('@/views/front/Person.vue')},
        { path: 'task', component: () => import('@/views/front/Task.vue')},
        { path: 'taskDetail', component: () => import('@/views/front/TaskDetail.vue')},
        { path: 'parentCollect', component: () => import('@/views/front/ParentCollect.vue')},
        { path: 'parentSkill', component: () => import('@/views/front/ParentSkill.vue')},
        { path: 'cart', component: () => import('@/views/front/Cart.vue')},
        { path: 'parentOrders', component: () => import('@/views/front/ParentOrders.vue')},
        { path: 'parentComment', component: () => import('@/views/front/ParentComment.vue')},
        { path: 'parentCommittee', component: () => import('@/views/front/ParentCommittee.vue') },
        { path: 'taskArchive', component: () => import('@/views/front/ParentTaskArchive.vue') },
      ]
    },
    {
      path: '/teacherManager',
      component: () => import('@/views/TeacherManager.vue'),
      redirect: '/teacherManager/teacherHome',
      children: [
        { path: 'teacherHome', component: () => import('@/views/teacherManager/TeacherHome.vue')},
        { path: 'teacherPassword', component: () => import('@/views/teacherManager/TeacherPassword.vue')},
        { path: 'teacherPerson', component: () => import('@/views/teacherManager/TeacherPerson.vue')},
        { path: 'teacherCollect', component: () => import('@/views/teacherManager/TeacherCollect.vue')},
        { path: 'teacherOrders', component: () => import('@/views/teacherManager/TeacherOrders.vue')},
        { path: 'teacherParent', component: () => import('@/views/teacherManager/TeacherParent.vue')},
        { path: 'teacherTask', component: () => import('@/views/teacherManager/TeacherTask.vue')},
        { path: 'teacherComment', component: () => import('@/views/teacherManager/TeacherComment.vue')},
        { path: 'teacherCommittee', component: () => import('@/views/teacherManager/TeacherCommittee.vue')},
        { path: 'committeeApply', component: () => import('@/views/teacherManager/TeacherCommitteeApply.vue')},
        { path: 'committeeMembers', component: () => import('@/views/teacherManager/TeacherCommitteeMembers.vue')},
        { path: 'cancelApply', component: () => import('@/views/teacherManager/TeacherCancelApply.vue')},
        { path: 'taskArchive', component: () => import('@/views/teacherManager/TeacherTaskArchive.vue')},
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') }
  ]
})

router.beforeEach(() => {
  window.scroll({top: 0, behavior: "smooth"})
})

export default router
