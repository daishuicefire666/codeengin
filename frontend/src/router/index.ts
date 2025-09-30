import { createRouter, createWebHistory } from 'vue-router'
import axios from 'axios'
import Cookies from 'js-cookie'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
      children: [
        {
          path: '',
          name: 'dashboard',
          component: () => import('../views/DashboardView.vue')
        },
        {
          path: 'data-platform',
          name: 'data-platform',
          component: () => import('../views/dataplatform/DataPlatformLayout.vue'),
          redirect: '/data-platform/database',
          children: [
            {
              path: 'database',
              name: 'database',
              component: () => import('../views/database/DatabaseConfig.vue')
            },
            {
              path: 'kafka',
              name: 'kafka',
              component: () => import('../views/kafka/KafkaConfig.vue')
            },
            {
              path: 'tasks',
              name: 'tasks',
              component: () => import('../views/tasks/ScheduledTaskView.vue')
            }
          ]
        },
        {
          path: 'table/:id',
          name: 'table',
          component: () => import('../views/table/TableList.vue')
        },
        {
          path: 'schedule-logs',
          name: 'schedule-logs',
          component: () => import('../views/schedule/ScheduleLogView.vue')
        },
        {
          path: 'docs',
          name: 'docs',
          component: () => import('../views/docs/DocsLayout.vue'),
          redirect: '/docs/usage',
          children: [
            {
              path: 'usage',
              name: 'docs-usage',
              component: () => import('../views/docs/UsageDocView.vue')
            },
            {
              path: 'design',
              name: 'docs-design',
              component: () => import('../views/docs/DesignDocView.vue')
            }
          ]
        },
        {
          path: 'dolphinscheduler',
          name: 'dolphinscheduler',
          component: () => import('../views/dolphinscheduler/DolphinSchedulerView.vue'),
          beforeEnter: async (to, from, next) => {
            try {
              const response = await axios.post(
                'http://dolphinscheduler.5gfusion.com/dolphinscheduler/login',
                null,
                {
                  params: {
                    userName: 'admin',
                    userPassword: 'dolphinscheduler123'
                  }
                }
              )

              if (response.data) {
                const iframeSrc = `http://dolphinscheduler.5gfusion.com/dolphinscheduler/ui/projects/142498624422016/workflow/definitions/create`
                
                const iframe = document.querySelector('.dolphinscheduler-frame') as HTMLIFrameElement
                if (iframe) {
                  iframe.src = iframeSrc
                }
                
                next()
              } else {
                console.error('登录失败')
                next(false)
              }
            } catch (error) {
              console.error('登录失败:', error)
              next(false)
            }
          }
        }
      ]
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },
  ],
})

export default router
