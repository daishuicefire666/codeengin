<template>
  <div class="dolphinscheduler-container">
    <iframe
      ref="iframeRef"
      :src="iframeSrc"
      frameborder="0"
      class="dolphinscheduler-frame"
    ></iframe>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import Cookies from 'js-cookie'

const iframeRef = ref<HTMLIFrameElement | null>(null)
const iframeSrc = ref('about:blank') // 初始为空白页

// 判断当前环境
const isDevelopment = import.meta.env.DEV
const baseApiUrl = isDevelopment 
  ? '/dolphinscheduler' 
  : 'http://dolphinscheduler.5gfusion.com/dolphinscheduler'

// 创建一个配置了跨域凭证的 axios 实例
const apiClient = axios.create({
  withCredentials: true, // 允许跨域请求携带凭证
})

// 创建需要设置的目标域
const targetDomain = computed(() => {
  // 在开发环境下，使用当前域
  if (isDevelopment) {
    return undefined // 使用默认值，通常是当前域
  } 
  // 在生产环境中，使用目标系统的域名
  return '5gfusion.com'
})

const handleLogin = async () => {
  try {
    // 根据环境使用不同的 URL
    const loginUrl = `${baseApiUrl}/login`
    console.log('使用登录 URL:', loginUrl)
    
    const response = await apiClient.post(
      loginUrl,
      null,
      {
        params: {
          userName: 'admin',
          userPassword: 'dolphinscheduler123'
        }
      }
    )

    console.log('登录响应:', response.data)

    if (response.data) {
      // 获取会话信息
      const sessionId = response.data.sessionId || response.data.data?.sessionId
      const securityConfigType = response.data.securityConfigType || response.data.data?.securityConfigType || ''
      
      if (sessionId) {
        console.log('登录成功，sessionId:', sessionId)
        
        // 根据环境设置 cookie
        const cookieOptions = targetDomain.value ? {
          domain: targetDomain.value,
          path: '/',
          sameSite: 'none' as const,
          secure: window.location.protocol === 'https:'
        } : {
          path: '/'
        }
        
        Cookies.set('sessionId', sessionId, cookieOptions)
        Cookies.set('securityConfigType', securityConfigType, cookieOptions)
        
        // 额外尝试使用 document.cookie 方式设置 (适用于生产环境)
        if (!isDevelopment) {
          try {
            document.cookie = `sessionId=${sessionId}; domain=.5gfusion.com; path=/; ${window.location.protocol === 'https:' ? 'secure;' : ''} SameSite=None;`
            document.cookie = `securityConfigType=${securityConfigType}; domain=.5gfusion.com; path=/; ${window.location.protocol === 'https:' ? 'secure;' : ''} SameSite=None;`
            
            // 也尝试设置给具体的子域
            document.cookie = `sessionId=${sessionId}; domain=dolphinscheduler.5gfusion.com; path=/; ${window.location.protocol === 'https:' ? 'secure;' : ''} SameSite=None;`
            document.cookie = `securityConfigType=${securityConfigType}; domain=dolphinscheduler.5gfusion.com; path=/; ${window.location.protocol === 'https:' ? 'secure;' : ''} SameSite=None;`
          } catch (error) {
            console.warn('使用 document.cookie 设置 cookie 失败:', error)
          }
        }
        
        console.log('Cookie 设置完成，正在加载 iframe 内容...')
        
        // 根据环境使用不同的 iframe URL
        const iframeTargetUrl = isDevelopment
          ? '/dolphinscheduler/ui/projects/142498624422016/workflow/definitions/create'
          : 'http://dolphinscheduler.5gfusion.com/dolphinscheduler/ui/projects/142498624422016/workflow/definitions/create'
          
        iframeSrc.value = iframeTargetUrl
        
        // 监听 iframe 加载完成事件
        if (iframeRef.value) {
          iframeRef.value.onload = () => {
            console.log('iframe 加载完成')
          }
        }
      } else {
        console.error('未找到 sessionId')
      }
    }
  } catch (error) {
    console.error('登录失败:', error)
  }
}

onMounted(() => {
  handleLogin()
})
</script>

<style scoped>
.dolphinscheduler-container {
  width: 100%;
  height: 100%;
  margin: 0;
  padding: 0;
  overflow: hidden;
  display: flex;
}

.dolphinscheduler-frame {
  width: 100%;
  height: 100%;
  border: none;
  margin: 0;
  padding: 0;
  display: block;
}
</style> 