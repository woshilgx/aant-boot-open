<template>
  <el-form ref="formRef" :model="user" :rules="rules" label-width="80px">
    <el-form-item label="用户昵称" prop="nickName">
      <el-input v-model="user.nickName" clearable/>
    </el-form-item> 
    <el-form-item label="手机号码" prop="phonenumber">
      <el-input v-model="user.phonenumber" maxlength="11" clearable/>
    </el-form-item>
    <el-form-item label="邮箱" prop="email">
      <el-input v-model="user.email" maxlength="50" clearable/>
    </el-form-item>
    <el-form-item label="性别">
      <el-radio-group v-model="user.sex">
        <el-radio value="0">男</el-radio>
        <el-radio value="1">女</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item>
      <el-button type="primary"  @click="submit">保存</el-button>
      <el-button type="danger"  @click="closeCurrentTab()">关闭</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateUserProfile } from "#/api/system/user"
//验证工具类
import { ValidateUtil } from '#/utils/validateUtil';
import { useTabs } from '@vben/hooks';
const {
  closeCurrentTab,
} = useTabs();

const router = useRouter()
const formRef = ref()
const emit = defineEmits(['updateSuccess']) // 添加事件发射器

const props = defineProps({
  user: {
    type: Object,
    default: () => ({})
  }
})

// 创建响应式用户对象
const user = reactive({ ...props.user })

// 添加watch监听props.user的变化
watch(() => props.user, (newVal) => {
  Object.assign(user, newVal)
}, { deep: true, immediate: true })

// 表单校验
const rules = reactive({
  nickName: [
    { required: true, message: "用户昵称不能为空", trigger: "blur" }
  ],
  email: [
    { required: true, message: "邮箱地址不能为空", trigger: "blur" },
    { validator: ValidateUtil.validateEmail, trigger: ["blur", "change"] }
  ],
  phonenumber: [
    { required: true, message: "手机号码不能为空", trigger: "blur" },
    { validator: ValidateUtil.validatePhone, trigger: "blur" }
  ]
})

const submit = () => {
  formRef.value.validate(valid => {
    if (valid) {
      updateUserProfile(user).then(response => {
        if (response.code === 200) {
          ElMessage.success("修改成功")
          emit('updateSuccess') // 发射更新成功事件
        } else {
          ElMessage.error(response.msg)
        }
      })
    }
  })
}
</script>
