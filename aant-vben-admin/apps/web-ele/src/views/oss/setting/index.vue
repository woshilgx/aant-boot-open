<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>OSS 存储设置</span>
          <div class="header-actions">
            <el-button 
              type="primary" 
              :icon="Check" 
              @click="handleSave"
              :loading="saving"
            >
              保存设置
            </el-button>
            <el-button 
              :icon="Refresh" 
              @click="handleRefresh"
              :loading="loading"
            >
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 按分组显示设置项 -->
      <div v-if="groupedSettings && Object.keys(groupedSettings).length > 0">
        <el-tabs v-model="activeTab" type="border-card">
          <el-tab-pane 
            v-for="(groupName, index) in Object.keys(groupedSettings)" 
            :key="index" 
            :label="groupName" 
            :name="groupName"
          >
            <div class="settings-group">
              <el-form
                ref="settingFormRef"
                :model="formModel"
                label-width="180px"
                :disabled="loading"
              >
                <template v-for="(item, idx) in groupedSettings[groupName]" :key="item.id || `${groupName}-${idx}`">
                  <el-form-item
                    :label="item.settingName"
                    :prop="`${groupName}.${idx}.settingValue`"
                  >
                    <!-- 文本输入框 -->
                    <el-input
                      v-if="item.inputType === OssSettingApiModel.InputType.INPUT"
                      v-model="item.settingValue"
                      :placeholder="`请输入${item.settingName}`"
                      clearable
                      style="width: 400px"
                    />
                    
                    <!-- 数字输入框 -->
                    <el-input-number
                      v-else-if="item.inputType === OssSettingApiModel.InputType.INPUT_NUMBER"
                      v-model="item.settingValue"
                      :placeholder="`请输入${item.settingName}`"
                      style="width: 400px"
                      :min="0"
                      controls-position="right"
                    />
                    
                    <!-- 下拉选择框 -->
                    <el-select
                      v-else-if="item.inputType === OssSettingApiModel.InputType.SELECT"
                      v-model="item.settingValue"
                      placeholder="请选择"
                      style="width: 400px"
                      clearable
                    >
                      <el-option
                        v-for="option in item.options || []"
                        :key="option.key"
                        :label="option.label"
                        :value="option.key"
                      />
                    </el-select>
                    
                    <!-- 单选框 -->
                    <el-radio-group
                      v-else-if="item.inputType === OssSettingApiModel.InputType.RADIO"
                      v-model="item.settingValue"
                    >
                      <el-radio
                        v-for="option in item.options || []"
                        :key="option.key"
                        :label="option.key"
                      >
                        {{ option.label }}
                      </el-radio>
                    </el-radio-group>
                    
                    <!-- 复选框 -->
                    <el-checkbox-group
                      v-else-if="item.inputType === OssSettingApiModel.InputType.CHECK_BOX"
                      v-model="item.settingValue"
                    >
                      <el-checkbox
                        v-for="option in item.options || []"
                        :key="option.key"
                        :label="option.key"
                      >
                        {{ option.label }}
                      </el-checkbox>
                    </el-checkbox-group>
                    
                    <!-- 开关 -->
                    <el-switch
                      v-else-if="item.inputType === OssSettingApiModel.InputType.SWITCH"
                      v-model="item.settingValue"
                      active-text="启用"
                      inactive-text="禁用"
                      :active-value="'true'"
                      :inactive-value="'false'"
                    />
                    
                    <!-- 多行文本框 -->
                    <el-input
                      v-else-if="item.inputType === OssSettingApiModel.InputType.TEXT_AREA"
                      v-model="item.settingValue"
                      type="textarea"
                      :rows="4"
                      :placeholder="`请输入${item.settingName}`"
                      style="width: 400px"
                      resize="none"
                    />
                    
                    <!-- 文件上传 -->
                    <el-upload
                      v-else-if="isFileType(item.inputType)"
                      class="upload-demo"
                      :action="uploadUrl"
                      :headers="uploadHeaders"
                      :on-success="handleUploadSuccess(item)"
                      :before-upload="beforeUpload"
                      :limit="1"
                    >
                      <el-button type="primary">点击上传</el-button>
                      <template #tip>
                        <div class="el-upload__tip">
                          请上传文件
                        </div>
                      </template>
                    </el-upload>
                    
                    <!-- 图片上传 -->
                    <el-upload
                      v-else-if="item.inputType === OssSettingApiModel.InputType.IMAGE"
                      class="upload-demo"
                      :action="uploadUrl"
                      :headers="uploadHeaders"
                      :on-success="handleUploadSuccess(item)"
                      :before-upload="beforeUpload"
                      list-type="picture"
                      :limit="1"
                    >
                      <el-button type="primary">点击上传图片</el-button>
                      <template #tip>
                        <div class="el-upload__tip">
                          请上传图片文件
                        </div>
                      </template>
                    </el-upload>
                    
                    <!-- 字典选择 -->
                    <aa-dict-select
                      v-else-if="item.inputType === OssSettingApiModel.InputType.DICT && item.dictType"
                      v-model="item.settingValue"
                      :dictType="item.dictType"
                      placeholder="请选择"
                      style="width: 400px"
                      clearable
                    />
                    
                    <!-- JSON编辑器（简单版） -->
                    <el-input
                      v-else-if="item.inputType === OssSettingApiModel.InputType.JSON"
                      v-model="item.settingValue"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入JSON格式数据"
                      style="width: 400px; font-family: monospace;"
                      resize="vertical"
                    />
                    
                    <!-- 时间范围选择器 -->
                    <el-time-picker
                      v-else-if="item.inputType === OssSettingApiModel.InputType.TIME_RANGE"
                      v-model="item.settingValue"
                      is-range
                      range-separator="至"
                      start-placeholder="开始时间"
                      end-placeholder="结束时间"
                      placeholder="选择时间范围"
                      style="width: 400px"
                    />
                    
                    <!-- 部门选择 -->
                    <aa-dept-select
                      v-else-if="item.inputType === OssSettingApiModel.InputType.DEPT"
                      v-model="item.settingValue"
                      placeholder="请选择部门"
                      style="width: 400px"
                      clearable
                    />
                    
                    <!-- 单个角色选择 -->
                    <aa-role-select
                      v-else-if="item.inputType === OssSettingApiModel.InputType.ROLE_SINGLE"
                      v-model="item.settingValue"
                      placeholder="请选择角色"
                      style="width: 400px"
                      clearable
                    />
                    
                    <!-- 多个角色选择 -->
                    <aa-role-select
                      v-else-if="item.inputType === OssSettingApiModel.InputType.ROLE_MULT"
                      v-model="item.settingValue"
                      multiple
                      placeholder="请选择角色"
                      style="width: 400px"
                      clearable
                    />
                    
                    <!-- 其他类型提示 -->
                    <div v-else class="unsupported-type">
                      <span class="text-gray-500">暂不支持的类型: {{ item.inputType }}</span>
                      <el-input
                        v-model="item.settingValue"
                        :placeholder="`请输入${item.settingName}`"
                        clearable
                        style="width: 400px"
                      />
                    </div>
                    
                    <!-- 描述信息 -->
                    <div v-if="item.desc" class="setting-desc">
                      <el-icon><InfoFilled /></el-icon>
                      <span>{{ item.desc }}</span>
                    </div>
                    
                    <!-- 备注信息 -->
                    <div v-if="item.remark" class="setting-remark">
                      <span class="text-gray-500">备注: {{ item.remark }}</span>
                    </div>
                  </el-form-item>
                  
                  <!-- 分组分隔线 -->
                  <el-divider v-if="idx < groupedSettings[groupName].length - 1" />
                </template>
              </el-form>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <!-- 无数据提示 -->
      <el-empty v-else description="暂无设置项" />
      
    </el-card>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui'
import { Check, Refresh, InfoFilled } from '@element-plus/icons-vue'

// 导入 OSS 设置 API
import {
  getSetting,
  saveSetting,
  OssSettingApiModel
} from '#/api/oss/setting'

// 状态管理
const loading = ref(false)
const saving = ref(false)
const activeTab = ref('')
const settingList = ref<OssSettingApiModel.SettingItem[]>([])

// 上传相关
const uploadUrl = ref('/api/oss/upload') // 根据实际情况修改
const uploadHeaders = ref({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
})

// 表单引用
const settingFormRef = ref<InstanceType<typeof ElForm>>()

// 表单模型
const formModel = reactive({})

// 计算属性：按分组整理设置项
const groupedSettings = computed(() => {
  return OssSettingApiModel.groupSettingsByGroupName(settingList.value)
})

// 计算属性：判断是否为文件类型
const isFileType = computed(() => (inputType: OssSettingApiModel.InputType) => {
  return OssSettingApiModel.isFileType(inputType)
})

// 获取设置数据
const fetchSetting = async () => {
  loading.value = true
  try {
    const response = await getSetting()
    settingList.value = response.data || []
    
    // 设置默认激活的标签页
    if (settingList.value.length > 0 && Object.keys(groupedSettings.value).length > 0) {
      activeTab.value = Object.keys(groupedSettings.value)[0]
    }
    
  } catch (error) {
    console.error('获取OSS设置失败:', error)
    ElMessage.error('获取设置失败')
  } finally {
    loading.value = false
  }
}

// 保存设置
const handleSave = async () => {
  if (!settingList.value.length) {
    ElMessage.warning('没有可保存的设置项')
    return
  }
  
  // 确认保存
  try {
    await ElMessageBox.confirm('确定要保存当前的设置吗？', '确认保存', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    // 用户取消操作
    return
  }
  
  saving.value = true
  try {
    // 准备保存数据，只包含必要的字段
    const saveData = settingList.value.map(item => ({
      id: item.id,
      settingKey: item.settingKey,
      settingValue: item.settingValue,
      settingName: item.settingName,
      settingType: item.settingType,
      inputType: item.inputType,
      groupName: item.groupName,
      componentName: item.componentName,
      jsonItemClass: item.jsonItemClass,
      dictType: item.dictType,
      remark: item.remark
    }))
    
    const response = await saveSetting(saveData)
    
    if (response.code === 200) {
      ElMessage.success(response.msg || '保存成功')
      // 重新获取设置以确保数据同步
      await fetchSetting()
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存设置失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 刷新设置
const handleRefresh = () => {
  fetchSetting()
}

// 文件上传相关方法
const beforeUpload = (file: File) => {
  // 文件上传前的验证
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('上传文件大小不能超过 10MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (item: OssSettingApiModel.SettingItem) => {
  return (response: any) => {
    if (response.code === 200) {
      item.settingValue = response.data?.url || response.data
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(response.msg || '上传失败')
    }
  }
}

// 重置表单
const resetForm = () => {
  if (settingFormRef.value) {
    settingFormRef.value.resetFields()
  }
}

// 格式化JSON显示
const formatJsonDisplay = (jsonString: string) => {
  try {
    const jsonObj = JSON.parse(jsonString)
    return JSON.stringify(jsonObj, null, 2)
  } catch {
    return jsonString
  }
}

// 初始化
onMounted(() => {
  fetchSetting()
})

// 监听settingList变化，更新formModel
// 注意：这里使用watch可能会导致性能问题，因为设置项可能很多
// 更好的做法是在需要验证时才构建formModel
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.settings-group {
  padding: 20px;
}

.el-form-item {
  margin-bottom: 24px;
}

.setting-desc {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.setting-remark {
  margin-top: 4px;
  font-size: 12px;
  color: #c0c4cc;
}

.unsupported-type {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.text-gray-500 {
  color: #999;
  font-style: italic;
}

.footer-buttons {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: center;
  gap: 20px;
}

.upload-demo {
  display: block;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .el-form-item {
    margin-bottom: 20px;
  }
  
  :deep(.el-form-item__label) {
    text-align: left !important;
    line-height: 1.5;
    margin-bottom: 8px;
    display: block;
    width: 100% !important;
    float: none !important;
  }
  
  :deep(.el-form-item__content) {
    margin-left: 0 !important;
    display: block;
    width: 100%;
  }
  
  .el-input,
  .el-select,
  .el-input-number,
  .el-textarea,
  .aa-dict-select,
  .aa-dept-select,
  .aa-role-select {
    width: 100% !important;
  }
  
  .footer-buttons {
    flex-direction: column;
    gap: 12px;
  }
  
  .footer-buttons .el-button {
    width: 100%;
  }
  
  .settings-group {
    padding: 10px;
  }
}
</style>