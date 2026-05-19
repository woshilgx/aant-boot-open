<template>
  <el-form ref="basicInfoForm" :model="info" :rules="rules" label-width="180px">
    <el-row>
      <el-col :span="12">
        <el-form-item label="表名称" prop="tableName">
          <el-input :disabled="true" placeholder="请输入仓库名称" v-model="info.tableName" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="表描述" prop="tableComment">
          <el-input placeholder="请输入" v-model="info.tableComment" />
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="实体类名称" prop="className">
          <el-input placeholder="请输入" v-model="info.className" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="作者" prop="functionAuthor">
          <el-input placeholder="请输入" v-model="info.functionAuthor" />
        </el-form-item>
      </el-col>
<!--      <el-col :span="24">
        <el-form-item label="备注" prop="remark">
          <el-input type="textarea" :rows="2" v-model="info.remark"></el-input>
        </el-form-item>
      </el-col> -->
    </el-row>
  </el-form>
</template>

<script setup lang="ts">
import { ref, defineProps } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'

// 定义Props
interface Props {
  info: any
}

const props = withDefaults(defineProps<Props>(), {
  info: () => ({})
})

// 表单引用
const basicInfoForm = ref<FormInstance>()

// 表单验证规则
const rules = ref<FormRules>({
  tableName: [
    { required: true, message: "请输入表名称", trigger: "blur" }
  ],
  tableComment: [
    { required: true, message: "请输入表描述", trigger: "blur" }
  ],
  className: [
    { required: true, message: "请输入实体类名称", trigger: "blur" }
  ],
  functionAuthor: [
    { required: true, message: "请输入作者", trigger: "blur" }
  ]
})

// 暴露方法给父组件
defineExpose({
  getFormRef: () => basicInfoForm.value
})
</script>