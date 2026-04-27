<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-title">
        <img src="@/assets/logo.svg" alt="logo" class="logo" />
        <h1>企业OA办公系统</h1>
        <p>Enterprise OA System</p>
      </div>
      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            prefix-icon="User" 
            size="large"
            @blur="checkCaptchaForUser"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <transition name="fade">
          <el-form-item v-if="showCaptcha" prop="captchaCode">
            <div class="captcha-row">
              <el-input
                v-model="loginForm.captchaCode"
                placeholder="请输入验证码"
                prefix-icon="Key"
                size="large"
                style="flex: 1;"
                maxlength="4"
                @keyup.enter="handleLogin"
              />
              <div class="captcha-img" @click="refreshCaptcha" title="点击刷新验证码">
                <img 
                  v-if="captchaImgSrc" 
                  :src="captchaImgSrc" 
                  alt="验证码"
                  class="captcha-image"
                />
                <span v-else class="loading-text">加载中...</span>
              </div>
            </div>
          </el-form-item>
        </transition>
        
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
        
        <div class="login-hint" v-if="loginFailCount > 0">
          <el-alert 
            :title="loginFailCount >= 3 ? '已连续失败' + loginFailCount + '次，请输入验证码' : '已连续失败' + loginFailCount + '次，连续失败3次将需要验证码'" 
            :type="loginFailCount >= 3 ? 'warning' : 'info'"
            :closable="false"
            show-icon
          />
        </div>
      </el-form>
      <div class="login-footer">
        <p>© 2024 企业OA办公系统</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted, nextTick } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const showCaptcha = ref(false)
const loginFailCount = ref(0)
const captchaUuid = ref('')
const captchaImgSrc = ref('')

const lastCheckedUsername = ref('')

const loginForm = reactive({
  username: '',
  password: '',
  captchaCode: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 4, message: '验证码为4位字符', trigger: 'blur' }
  ]
}

const refreshCaptcha = async () => {
  console.log('开始刷新验证码...')
  loginForm.captchaCode = ''
  
  try {
    const res = await request({
      url: '/captcha/generate-json',
      method: 'get'
    })
    
    if (res.code === 200 && res.data) {
      captchaUuid.value = res.data.uuid
      captchaImgSrc.value = res.data.imgBase64
      console.log('验证码刷新成功: uuid=', captchaUuid.value)
    } else {
      console.error('验证码接口返回错误:', res)
      ElMessage.error('验证码获取失败，请重试')
    }
  } catch (e) {
    console.error('验证码获取失败:', e)
    ElMessage.error('验证码获取失败，请刷新页面重试')
  }
}

const generateUuid = () => {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
    const r = Math.random() * 16 | 0
    const v = c === 'x' ? r : (r & 0x3 | 0x8)
    return v.toString(16)
  })
}

const checkCaptchaForUser = async () => {
  const username = loginForm.username.trim()
  
  if (!username) {
    showCaptcha.value = false
    loginFailCount.value = 0
    lastCheckedUsername.value = ''
    return
  }
  
  if (username === lastCheckedUsername.value) {
    return
  }
  
  lastCheckedUsername.value = username
  
  try {
    const res = await request({
      url: '/auth/check-captcha',
      method: 'get',
      params: { username }
    })
    
    if (res.code === 200) {
      const wasShowingCaptcha = showCaptcha.value
      showCaptcha.value = res.data.needCaptcha || false
      loginFailCount.value = res.data.failCount || 0
      
      if (showCaptcha.value) {
        if (!captchaImgSrc.value || !wasShowingCaptcha) {
          await refreshCaptcha()
        }
      }
    }
  } catch (e) {
    console.error('Check captcha error:', e)
  }
}

const isValidationError = (e) => {
  if (!e) return false
  if (e.captchaCode || e.username || e.password) {
    return true
  }
  if (Array.isArray(e) && e.length > 0) {
    return true
  }
  return false
}

const handleLogin = async () => {
  loading.value = true
  try {
    await loginFormRef.value.validate()
    
    const loginData = {
      username: loginForm.username,
      password: loginForm.password
    }
    
    if (showCaptcha.value) {
      loginData.captchaCode = loginForm.captchaCode
      loginData.captchaUuid = captchaUuid.value
    }
    
    await userStore.login(loginData)
    
    loginFailCount.value = 0
    showCaptcha.value = false
    lastCheckedUsername.value = ''
    
    ElMessage.success('登录成功')
  } catch (e) {
    console.error('Login error:', e)
    
    if (isValidationError(e)) {
      ElMessage.warning('请填写完整的登录信息')
      loading.value = false
      return
    }
    
    const errorData = e.data || (e.response && e.response.data) || e
    
    if (errorData && errorData.data && errorData.data.needCaptcha) {
      showCaptcha.value = true
      loginFailCount.value = errorData.data.failCount || 3
      
      await nextTick()
      await refreshCaptcha()
      
      if (errorData.message) {
        ElMessage.error(errorData.message)
      }
    } else if (errorData && errorData.message) {
      loginFailCount.value++
      
      if (loginFailCount.value >= 3) {
        showCaptcha.value = true
        await nextTick()
        await refreshCaptcha()
      }
      
      ElMessage.error(errorData.message)
    } else {
      loginFailCount.value++
      
      if (loginFailCount.value >= 3) {
        showCaptcha.value = true
        await nextTick()
        await refreshCaptcha()
      }
      
      ElMessage.error(e.message || '登录失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  showCaptcha.value = false
  loginFailCount.value = 0
  
  console.log('onMounted: 测试验证码生成功能')
  try {
    await refreshCaptcha()
    showCaptcha.value = true
    console.log('验证码生成成功，临时显示以便测试')
  } catch (e) {
    console.error('验证码生成失败:', e)
  }
})

watch(showCaptcha, async (newVal) => {
  if (newVal && !captchaImgSrc.value) {
    await refreshCaptcha()
  }
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  
  .login-box {
    width: 420px;
    background-color: #fff;
    border-radius: 10px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
    padding: 40px;
    
    .login-title {
      text-align: center;
      margin-bottom: 30px;
      
      .logo {
        width: 60px;
        height: 60px;
      }
      
      h1 {
        margin: 16px 0 8px;
        font-size: 28px;
        color: #333;
        font-weight: 500;
      }
      
      p {
        color: #999;
        font-size: 14px;
      }
    }
    
    .login-form {
      .login-btn {
        width: 100%;
      }
      
      .captcha-row {
        display: flex;
        gap: 12px;
        
        .captcha-img {
          width: 140px;
          height: 40px;
          border: 1px solid #dcdfe6;
          border-radius: 4px;
          cursor: pointer;
          display: flex;
          align-items: center;
          justify-content: center;
          overflow: hidden;
          background-color: #f5f7fa;
          
          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
          
          .loading-text {
            font-size: 12px;
            color: #909399;
          }
          
          &:hover {
            border-color: #409eff;
          }
        }
      }
      
      .login-hint {
        margin-top: 16px;
      }
    }
    
    .login-footer {
      text-align: center;
      margin-top: 30px;
      color: #999;
      font-size: 12px;
    }
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

:deep(.dark) {
  .login-container {
    .login-box {
      background-color: var(--bg-secondary);
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.4);
      
      .login-title {
        h1 {
          color: var(--text-primary);
        }
        
        p {
          color: var(--text-muted);
        }
      }
    }
  }
}
</style>
