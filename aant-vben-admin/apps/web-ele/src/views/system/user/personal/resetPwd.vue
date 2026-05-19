<template>
  <el-form ref="formRef" :model="user" :rules="rules" label-width="80px">
    <el-form-item label="旧密码" prop="oldPassword">
      <el-input v-model="user.oldPassword" placeholder="请输入旧密码" type="password" show-password />
    </el-form-item>
    <el-form-item label="新密码" prop="newPassword">
      <el-input v-model="user.newPassword" placeholder="请输入新密码" type="password" show-password />
    </el-form-item>
    <el-form-item label="确认密码" prop="confirmPassword">
      <el-input v-model="user.confirmPassword" placeholder="请确认密码" type="password" show-password />
    </el-form-item>
    <el-form-item>
      <el-button type="primary"  @click="submit">保存</el-button>
      <el-button type="danger"  @click="closeCurrentTab()">关闭</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateUserPwd } from "#/api/system/user"

//验证工具类
import { ValidateUtil } from '#/utils/validateUtil';
const router = useRouter()
import { useTabs } from '@vben/hooks';
const {
  closeCurrentTab,
} = useTabs();
const formRef = ref()

const user = reactive({
  oldPassword: undefined,
  newPassword: undefined,
  confirmPassword: undefined
})

const equalToPassword = (rule, value, callback) => {
  if (user.newPassword !== value) {
    callback(new Error("两次输入的密码不一致"))
  } else {
    callback()
  }
}

const rules = reactive({
  oldPassword: [
    { required: true, message: "旧密码不能为空", trigger: "blur" }
  ],
  newPassword: [
    { required: true, message: "新密码不能为空", trigger: "blur" },
    { validator: ValidateUtil.validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
      { required: true, message: '确认密码不能为空', trigger: 'blur' },
      { 
        validator: ValidateUtil.validateConfirmPassword(
          () => user.newPassword, 
          '两次输入密码不一致'
        ), 
        trigger: 'blur' 
      }
    ],
})

const submit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      updateUserPwd({
        oldPassword: user.oldPassword,
        newPassword: user.newPassword
      }).then(response => {
        if (response.code === 200) {
          ElMessage.success("修改成功")
        } else {
          ElMessage.error(response.msg)
        }
      })
    }
  })
}

const close = () => {
  router.push({ path: "/index" })
}
</script>