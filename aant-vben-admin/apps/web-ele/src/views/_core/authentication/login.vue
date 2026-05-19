<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';
import type { BasicOption } from '@vben/types';

import { computed, markRaw, ref, onMounted, watch  } from 'vue';

import { AuthenticationLogin, SliderCaptcha, z } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { useAuthStore } from '#/store';

import { ElForm, ElFormItem, ElInput, ElDialog, ElAlert } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ElLoading,ElMessage, ElMessageBox } from 'element-plus'

import { getCaptchaImage, getPublicKeyApi } from '#/api';
import { encrypt } from '#/utils/jsencrypt';
import { updateExpiredPassword } from '#/api/system/user';
import { ValidateUtil } from '#/utils/validateUtil';

defineOptions({ name: 'Login' });

const authStore = useAuthStore();

const MOCK_USER_OPTIONS: BasicOption[] = [
  {
    label: 'Super',
    value: 'vben',
  },
  {
    label: 'Admin',
    value: 'admin',
  },
  {
    label: 'User',
    value: 'jack',
  },
];

const formRef = ref();

const formSchema = computed((): VbenFormSchema[] => {
  const schemas = [
// {
//       component: 'VbenSelect',
//       componentProps: {
//         options: MOCK_USER_OPTIONS,
//         placeholder: $t('authentication.selectAccount'),
//       },
//       fieldName: 'selectAccount',
//       label: $t('authentication.selectAccount'),
//       rules: z
//         .string()
//         .min(1, { message: $t('authentication.selectAccount') })
//         .optional()
//         .default('vben'),
//     },
    {
      component: 'VbenInput',
      componentProps: {
        placeholder: $t('authentication.usernameTip'),
		autocomplete: "off",
      },
      dependencies: {
        trigger(values, form) {
          if (values.selectAccount) {
            const findUser = MOCK_USER_OPTIONS.find(
              (item) => item.value === values.selectAccount,
            );
            if (findUser) {
              form.setValues({
                password: '',
                username: findUser.value,
              });
            }
          }
        },
        triggerFields: ['selectAccount'],
      },
      fieldName: 'username',
      label: $t('authentication.username'),
      rules: z.string().min(1, { message: $t('authentication.usernameTip') }),
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: $t('authentication.password'),
      },
      fieldName: 'password',
      label: $t('authentication.password'),
      rules: z.string().min(1, { message: $t('authentication.passwordTip') }),
    },
  ];

  // 动态添加验证码规则
  // if (enableCaptcha.value) {
  //   schemas.push({
  //     component: 'div', // 占位组件
  //     fieldName: 'captcha',
	 //  label: $t('authentication.captcha'),
  //     rules: z.string()
  //       .min(4, { message: $t('authentication.verifyRequiredTip') })
  //       .refine(val => !!val, $t('authentication.verifyRequiredTip'))
  //   });
  // }

  return schemas;
});


//验证码处理
const enableCaptcha = ref(true);
const captchaValue = ref('');
const captchaUrl = ref('')
// 添加验证码加载状态
const captchaLoading = ref(false)
const loadingInstance = ref<any>(null)

// RSA加密相关
const isEncrypting = ref(false)
// 存储原始密码
const originalPassword = ref('')

// ========== 密码过期弹窗相关 ==========
const showPasswordExpiredDialog = ref(false)
const passwordExpiredFormRef = ref<FormInstance>()
const passwordExpiredLoading = ref(false)
const passwordExpiredCaptchaUrl = ref('')
const passwordExpiredCaptchaLoading = ref(false)

// 密码过期表单数据
const passwordExpiredForm = ref({
  username: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
  code: '',
  uuid: ''
})

// 密码过期表单验证规则
const passwordExpiredRules = ref<FormRules>({
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { validator: ValidateUtil.validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请输入确认密码', trigger: 'blur' },
    {
      validator: ValidateUtil.validateConfirmPassword(
        () => passwordExpiredForm.value.newPassword,
        '两次输入密码不一致'
      ),
      trigger: 'blur'
    }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, message: '验证码长度不能少于4位', trigger: 'blur' }
  ]
})

// 刷新密码过期弹窗的验证码
async function refreshPasswordExpiredCaptcha() {
  try {
    passwordExpiredCaptchaLoading.value = true
    const res = await getCaptchaImage()
    if (res) {
      passwordExpiredCaptchaUrl.value = `data:image/png;base64,${res.data.img}`
      passwordExpiredForm.value.code = ''
      passwordExpiredForm.value.uuid = res.data.uuid
      passwordExpiredFormRef.value?.clearValidate('code')
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
    ElMessage.error('获取验证码失败')
  } finally {
    passwordExpiredCaptchaLoading.value = false
  }
}

// 提交密码过期修改
async function handlePasswordExpiredSubmit() {
  if (!passwordExpiredFormRef.value) return

  const valid = await passwordExpiredFormRef.value.validate()
  if (!valid) return

  passwordExpiredLoading.value = true
  try {
    await updateExpiredPassword({
      username: passwordExpiredForm.value.username,
      oldPassword: passwordExpiredForm.value.oldPassword,
      newPassword: passwordExpiredForm.value.newPassword,
      confirmPassword: passwordExpiredForm.value.confirmPassword,
      code: passwordExpiredForm.value.code,
      uuid: passwordExpiredForm.value.uuid
    })

    ElMessage.success('密码修改成功，请重新登录')

    // ========== 方案 1：清除旧 Token，防止前端继续使用指向过期 LoginUser 的旧 Token ==========
    // 密码修改成功后，必须清除当前 Token（指向修改前的 LoginUser）
    // 否则前端会继续使用旧 Token，导致调用 /getRoutersByVben 时获取到过期的密码信息
    await authStore.logout(false)  // false = 不跳转，因为已经在登录页了

    showPasswordExpiredDialog.value = false

    // 重置表单
    resetPasswordExpiredForm()
  } catch (error: any) {
    console.error('修改密码失败:', error)
    // 刷新验证码
    refreshPasswordExpiredCaptcha()
  } finally {
    passwordExpiredLoading.value = false
  }
}

// 取消密码过期修改
function handlePasswordExpiredCancel() {
  showPasswordExpiredDialog.value = false
  resetPasswordExpiredForm()
}

// 重置密码过期表单
function resetPasswordExpiredForm() {
  passwordExpiredForm.value = {
    username: '',
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    code: '',
    uuid: ''
  }
  if (passwordExpiredFormRef.value) {
    passwordExpiredFormRef.value.resetFields()
  }
} 

//刷新验证码
const refreshCaptcha = async () => {
	  try {
		  
		// loadingInstance.value = ElLoading.service({
		//         lock: true,
		//         text: '加载中',
		//         background: 'rgba(255, 255, 255, 0.7)'
		//  })
			  
		captchaLoading.value = true
	    // 调用API获取验证码
	    const res = await getCaptchaImage()
	    if (res) {
	      // 假设接口返回数据结构为 { data: { img: string; key: string } }
	      captchaUrl.value = `data:image/png;base64,${res.data.img}` // 使用base64格式
	      captchaForm.value.code = ''
		  captchaForm.value.uuid = res.data.uuid
	      captchaFormRef.value?.clearValidate('code')
	    }
	  } catch (error) {
	    console.error('获取验证码失败:', error)
		ElMessage.error('获取验证码失败:',error)
	  } finally {
		captchaLoading.value = false
		// loadingInstance.value?.close()
  }
}

// 表单引用（Element Plus）
const captchaFormRef = ref<FormInstance>()
// 本地验证码表单数据
const captchaForm = ref({
  code: '',
  uuid: '',
})

// 验证规则
const captchaRules = ref<FormRules>({
  code: [
    { 
      required: true, 
      message: () => $t('authentication.captchaRequiredError'), 
      trigger: 'blur' 
    },
    { 
      min: 4, 
      message: () => $t('authentication.captchaLengthError'), 
      trigger: 'blur' 
    }
  ]
})

/** 处理登录 */
async function handleLogin(values: any) {
	// 1. 验证验证码表单
	await captchaFormRef.value?.validate()
 try {
	  // console.log("处理登录")
	  // console.log(values)
	  // console.log(captchaForm.value.code)
	  
	  originalPassword.value = values.password
	  
	   // 获取公钥配置并加密密码
	  const publicKeyResult = await getPublicKeyApi()
	  if (publicKeyResult.data?.openEncrytion) {
		// 开启加密，对密码进行RSA加密
		isEncrypting.value = true
		if (!publicKeyResult.data.data) {
		  throw new Error('获取公钥失败')
		}
		// 使用现有的encrypt方法进行加密
		const encryptedPassword = encrypt(values.password, publicKeyResult.data.data)
		if (!encryptedPassword) {
		  throw new Error('密码加密失败')
		}
		values.password = encryptedPassword
	  }
		  
	  values.code = captchaForm.value.code    //验证码
	  values.uuid = captchaForm.value.uuid   //验证码标识
	  values.loginType = 'PASSWORD'
	  
	  await authStore.authLogin(values);
    }catch (error: any) {
	  // ========== 检测密码过期错误 ==========
	  if (error?.code === 408 || error?.message?.includes('密码过期')) {
	    // 显示密码过期弹窗
	    showPasswordExpiredDialog.value = true
	    // 预填充用户名和旧密码
	    passwordExpiredForm.value.username = values.username
	    passwordExpiredForm.value.oldPassword = originalPassword.value
	    // 加载验证码
	    refreshPasswordExpiredCaptcha()
	    return
	  }

	  // 其他错误，刷新验证码
	  refreshCaptcha()
	}
}

// 初始化时加载验证码
onMounted(() => {
  if (enableCaptcha.value) {
    refreshCaptcha();
  }
})

</script>

<template>
  <AuthenticationLogin
    ref="formRef"
    :form-schema="formSchema"
    :loading="authStore.loginLoading"
    @submit="handleLogin">
	
	   <template v-if="enableCaptcha" #captcha>
		  <el-form
			ref="captchaFormRef"
			:model="captchaForm"
			:rules="captchaRules"
			label-position="top"
			class="captcha-form"
		  >
			<el-form-item 
			  prop="code"
			  :validate-trigger="['blur', 'change']"
			>
			  <div class="captcha-container">
				<el-input
				  v-model="captchaForm.code"
				  :placeholder="$t('authentication.captchaRequiredError')"
				  clearable
				>
				</el-input>
				<div class="captcha-image">
				  <!-- 添加加载状态 -->
				  <div v-if="captchaLoading" class="captcha-loading">
					<span>加载中...</span>
				  </div>	
					
				  <img
					v-show="!captchaLoading"
					:src="captchaUrl"
					@click="refreshCaptcha"
					alt="验证码"
					class="captcha-img"
				  >
				</div>
			  </div>
			</el-form-item>
		  </el-form>
		</template>
		
  </AuthenticationLogin>

  <!-- ========== 密码过期弹窗 ========== -->
  <el-dialog
    v-model="showPasswordExpiredDialog"
    title="密码已过期"
    width="500px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
  >
    <el-alert
      title="安全提示"
      type="warning"
      :closable="false"
      style="margin-bottom: 20px"
    >
      您的密码已过期，为了账户安全，请修改密码后继续登录
    </el-alert>

    <el-form
      ref="passwordExpiredFormRef"
      :model="passwordExpiredForm"
      :rules="passwordExpiredRules"
      label-width="100px"
    >
      <el-form-item label="用户名">
        <el-input
          v-model="passwordExpiredForm.username"
          disabled
          placeholder="请输入用户名"
        />
      </el-form-item>

      <el-form-item label="旧密码" prop="oldPassword">
        <el-input
          v-model="passwordExpiredForm.oldPassword"
          type="password"
          show-password
          placeholder="请输入旧密码"
        />
      </el-form-item>

      <el-form-item label="新密码" prop="newPassword">
        <el-input
          v-model="passwordExpiredForm.newPassword"
          type="password"
          show-password
          placeholder="请输入新密码"
        />
        <div class="password-tips">
          至少8位，包含数字、大写字母、小写字母、特殊字符中的3种及以上
        </div>
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="passwordExpiredForm.confirmPassword"
          type="password"
          show-password
          placeholder="请输入确认密码"
        />
      </el-form-item>

      <el-form-item label="验证码" prop="code">
        <div class="captcha-container">
          <el-input
            v-model="passwordExpiredForm.code"
            placeholder="请输入验证码"
            clearable
          />
          <div class="captcha-image">
            <div v-if="passwordExpiredCaptchaLoading" class="captcha-loading">
              <span>加载中...</span>
            </div>
            <img
              v-show="!passwordExpiredCaptchaLoading"
              :src="passwordExpiredCaptchaUrl"
              @click="refreshPasswordExpiredCaptcha"
              alt="验证码"
              class="captcha-img"
            />
          </div>
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handlePasswordExpiredCancel">取消</el-button>
      <el-button
        type="primary"
        :loading="passwordExpiredLoading"
        @click="handlePasswordExpiredSubmit"
      >
        确定修改
      </el-button>
    </template>
  </el-dialog>

</template>


<style scoped>
.captcha-form :deep(.el-form-item__content) {
  margin-left: 0 !important;
}

.captcha-container {
  display: grid;
  grid-template-columns: 1fr 120px;
  gap: 12px;
}

.captcha-img {
  height: 40px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.captcha-img:hover {
  border-color: #409eff;
}

:deep(.el-form-item__label) {
  display: none; /* 隐藏Element Plus默认标签 */
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  padding-left: 8px;
}

/* 新增加载样式 */
.captcha-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.loading-icon {
  animation: rotate 1.5s linear infinite;
  font-size: 24px;
  color: var(--el-color-primary);
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.loading-cursor {
  cursor: progress !important;
}

.captcha-image {
  position: relative;
  height: 40px;
}

/* 密码提示文字样式 */
.password-tips {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}
</style>