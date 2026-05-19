<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="参数名称" prop="configName">
              <el-input v-model="queryParams.configName" placeholder="请输入参数名称" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="参数键名" prop="configKey">
              <el-input v-model="queryParams.configKey" placeholder="请输入参数键名" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="配置类型" prop="configType">
              <aa-dict-select v-model="queryParams.configType" dictType="sys_config_type" placeholder="请选择配置类型" 
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
          </el-form>
        </template>
        
        <!-- 查询按钮放入 btn 插槽 -->
        <template #btn>
          <el-button type="primary" :icon="Search" @click="handleQuery">
            查询
          </el-button>
          <el-button :icon="ElRefresh" @click="resetQuery">重置</el-button>
        </template>
      </aa-panel>
      
      <!-- 工具栏  -->
      <vxe-toolbar ref="toolbarRef" custom>
        <template #buttons>
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button type="primary" :icon="Plus" plain
                @click="handleAdd" v-access:code="['system:config:add']">
                新增
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="success" :icon="Edit" plain
                :disabled="single" @click="handleUpdate" v-access:code="['system:config:edit']">
                修改
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['system:config:remove']">
                删除
              </el-button>
            </el-col>
<!--            <el-col :span="1.5">
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['system:config:export']">
                导出
              </el-button>
            </el-col> -->
          </el-row>
        </template>
      </vxe-toolbar>
       
      <div class="table-wrapper">
        <vxe-table
          ref="configTable"  
          border
          round
          show-overflow
          size="medium"
          auto-resize
          :min-height="`${tableHeight}px`"
          :max-height="`${tableHeight}px`"
          :loading="loading"
          :row-config="rowConfig"
          :column-config="columnConfig"
          :data="configList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="configName" title="参数名称" sortable />
            <vxe-column field="configKey" title="参数键名" sortable />
            <vxe-column field="configValue" title="参数键值" sortable />
            <vxe-column field="configType" title="配置类型" sortable>
              <template #default="{ row }">
                <aa-dict-view :value="row.configType" dictType="sys_config_type" tag-type="success"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="createTime" title="创建时间" sortable />
            <vxe-column title="操作" align="center" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="info"
                  plain
                  @click="handleView(row)"
                  v-access:code="['system:config:view']"
                >查看</el-button>
                <el-button
                  size="small"
                  type="success"
                  plain
                  @click="handleUpdate(row)"
                  v-access:code="['system:config:edit']"
                >修改</el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['system:config:remove']"
                >删除</el-button>
              </template>
            </vxe-column>
          </vxe-table>
        
        <vxe-pager
          border
          size="medium"
          :loading="loading"
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :total="total"
          :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
          @page-change="handlePageChange">
        </vxe-pager>
       </div>
    </el-card>
    
    <!-- 新增/修改参数配置对话框 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="160px" :disabled="readonly">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="参数名称" prop="configName">
                <el-input clearable v-model="form.configName" placeholder="请输入参数名称" />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="参数键名" prop="configKey">
                <el-input clearable v-model="form.configKey" placeholder="请输入参数键名" />
              </el-form-item>
            </el-col>
			<el-col :span="24">
			  <el-form-item label="配置类型" prop="configType">
			    <aa-dict-radio v-model="form.configType" dictType="sys_config_type" @change="handleConfigTypeChange"></aa-dict-radio>
			  </el-form-item>
			</el-col>
            
            <!-- 单一值配置 -->
            <el-col :span="24" v-if="form.configType === '1'">
              <el-form-item label="参数键值" prop="configValue">
                <el-input clearable v-model="form.configValue" placeholder="请输入参数键值" />
              </el-form-item>
            </el-col>
            
            <!-- 多值配置 -->
            <el-col :span="24" v-if="form.configType === '2'">
              <el-form-item label="参数键值" prop="multiValueData">
                <div class="multi-value-container">
                  <div class="multi-value-header">
                    <el-button type="primary" size="small" @click="addMultiValueRow" :disabled="readonly">
                      <el-icon><Plus /></el-icon>新增一行
                    </el-button>
                  </div>
                  <vxe-table
                    border
                    round
                    show-overflow
                    size="small"
                    auto-resize
                    :data="multiValueData"
                    :edit-config="{ trigger: 'click', mode: 'cell', showStatus: true }"
                    :row-config="{ keyField: 'tempId' }"
                    style="margin-top: 10px;">
                    <vxe-column type="seq" width="60" title="序号"></vxe-column>
                    <vxe-column field="key" title="键名" :edit-render="{ name: 'input' }">
                      <template #edit="{ row }">
                        <vxe-input v-model="row.key" placeholder="请输入键名"></vxe-input>
                      </template>
                    </vxe-column>
                    <vxe-column field="value" title="键值" :edit-render="{ name: 'input' }">
                      <template #edit="{ row }">
                        <vxe-input v-model="row.value" placeholder="请输入键值"></vxe-input>
                      </template>
                    </vxe-column>
                    <vxe-column field="description" title="描述" :edit-render="{ name: 'input' }">
                      <template #edit="{ row }">
                        <vxe-input v-model="row.description" placeholder="请输入描述"></vxe-input>
                      </template>
                    </vxe-column>
                    <vxe-column title="操作" width="100" fixed="right" v-if="!readonly">
                      <template #default="{ row }">
                        <el-button
                          size="small"
                          type="danger"
                          text
                          @click="removeMultiValueRow(row)"
                        >删除</el-button>
                      </template>
                    </vxe-column>
                  </vxe-table>
                </div>
              </el-form-item>
            </el-col>

            <el-col :span="24">
              <el-form-item label="备注">
                <el-input clearable v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="100"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button v-if="!readonly" type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
          <el-button @click="cancel">{{readonly?'关 闭':'取 消'}}</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page, useVbenDrawer } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('800px') // 增加宽度以适应表格

// 导入参数配置API
import {
  pageConfig,
  getConfig,
  delConfig,
  addConfig,
  updateConfig,
  exportConfig
} from '#/api/system/config/index';

import { SystemConfigApiModel } from '#/api/system/config';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const readonly = ref(false)
const total = ref(0)
const configList = ref<SystemConfigApiModel.SysConfig[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 多值配置数据
const multiValueData = ref<Array<{ tempId: number; key: string; value: string; description: string }>>([])

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemConfigApiModel.createConfig();
const form = reactive<SystemConfigApiModel.SysConfig>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemConfigApiModel.createConfigQuery();
const queryParams = reactive<SystemConfigApiModel.SysConfigQuery>({ ...INIT_QUERY_PARAMS });

// 表单验证规则
const rules = reactive({
  configName: [{ required: true, message: '参数名称不能为空', trigger: 'blur' }],
  configKey: [{ required: true, message: '参数键名不能为空', trigger: 'blur' }],
  configValue: [{ required: true, message: '参数键值不能为空', trigger: 'blur' }],
  configType:  [{ required: true, message: '配置类型不能为空', trigger: 'blur' }],
  multiValueData: [
    { 
      validator: (rule: any, value: any, callback: any) => {
        if (form.configType === '2') {
          // 检查多值数据是否为空
          if (!multiValueData.value || multiValueData.value.length === 0) {
            callback(new Error('多值配置至少需要一行数据'));
            return;
          }
          
          // 检查键名是否唯一
          const keys = multiValueData.value.map(item => item.key);
          const uniqueKeys = new Set(keys);
          if (keys.length !== uniqueKeys.size) {
            callback(new Error('键名必须唯一，请检查重复的键名'));
            return;
          }
          
          // 检查键名是否为空
          for (const item of multiValueData.value) {
            if (!item.key || item.key.trim() === '') {
              callback(new Error('所有键名不能为空'));
              return;
            }
          }
        }
        callback();
      },
      trigger: 'blur'
    }
  ]
})

// 标题
const title = ref('')

// 配置类型变更处理
const handleConfigTypeChange = (value: string) => {
  if (value === '1') {
    // 切换到单一值，清空多值数据
    multiValueData.value = [];
  } else if (value === '2') {
    // 切换到多值，如果configValue有值且是JSON，尝试解析
    if (form.configValue) {
      try {
        const parsedValue = JSON.parse(form.configValue);
        if (Array.isArray(parsedValue)) {
          multiValueData.value = parsedValue.map((item: any, index: number) => ({
            tempId: Date.now() + index,
            key: item.key || '',
            value: item.value || '',
            description: item.description || ''
          }));
        }
      } catch (e) {
        // 如果不是JSON格式，初始化空数组
        multiValueData.value = [];
      }
    } else {
      multiValueData.value = [];
    }
  }
}

// 新增多值配置行
const addMultiValueRow = () => {
  multiValueData.value.push({
    tempId: Date.now() + Math.random(),
    key: '',
    value: '',
    description: ''
  });
}

// 删除多值配置行
const removeMultiValueRow = (row: any) => {
  const index = multiValueData.value.findIndex(item => item.tempId === row.tempId);
  if (index !== -1) {
    multiValueData.value.splice(index, 1);
  }
}

// 表单重置
const reset = () => {
  // 获取新的初始数据
  const newFormData = SystemConfigApiModel.createConfig();
  // 清空现有表单数据
  Object.keys(form).forEach(key => {
    delete form[key];
  });
  // 设置新的表单数据
  Object.assign(form, newFormData);
  // 清空多值数据
  multiValueData.value = [];
  // 重置表单验证
  if (formRef.value) {
    nextTick(() => {
      formRef.value?.clearValidate();
    });
  }
}

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////

const configTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'configId', // 推荐添加唯一键字段
  isCurrent: true,   // 可选：启用当前行高亮
  isChecked: true    // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

// 全选事件
const selectAllEvent = () => {
  getSelectEvent();
};

// 多选框选中数据
const handleSelectionChange = () => {
  getSelectEvent();
};

// 获取选择的行
const getSelectEvent = () => {
  if (!configTable.value) return [];
  
  const selectRecords = configTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.configId); 
  single.value = selectRecords.length !== 1;
  multiple.value = !selectRecords.length;
  return selectRecords;
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  getList();
};

const cellClickEvent: VxeTableEvents.CellClick<SystemConfigApiModel.SysConfig> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询参数配置列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await pageConfig(params)
    configList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取参数配置列表失败:', error)
    ElMessage.error('获取参数配置列表失败')
  } finally {
    loading.value = false
  }
}

// 取消按钮
const cancel = () => {
  open.value = false
  reset()
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 新增按钮操作
const handleAdd = () => {
  reset()
  readonly.value = false
  open.value = true
  title.value = '添加参数配置'
}

const handleView = async (row: SystemConfigApiModel.SysConfig) => {
  reset()
  readonly.value = true
  open.value = true
  openLoading.value = true
  title.value = '查看参数配置'
  
  const configId = row.configId 
  try {
    const response = await getConfig(configId)
    Object.assign(form, response.data)
    
    // 如果是多值配置，解析configValue
    if (form.configType === '2' && form.configValue) {
      try {
        const parsedValue = JSON.parse(form.configValue);
        if (Array.isArray(parsedValue)) {
          multiValueData.value = parsedValue.map((item: any, index: number) => ({
            tempId: Date.now() + index,
            key: item.key || '',
            value: item.value || '',
            description: item.description || ''
          }));
        }
      } catch (e) {
        console.error('解析多值配置失败:', e);
        multiValueData.value = [];
      }
    }
    
  } catch (error) {
    console.error('获取参数配置详情失败:', error)
    ElMessage.error('获取参数配置详情失败')
  } finally {
    openLoading.value = false
  }
}

// 修改按钮操作
const handleUpdate = async (row: SystemConfigApiModel.SysConfig) => {
  reset()
  readonly.value = false
  open.value = true
  title.value = '修改参数配置'
  openLoading.value = true
  
  const configId = row.configId || ids.value[0]
  try {
    const response = await getConfig(configId)
    Object.assign(form, response.data)
    
    // 如果是多值配置，解析configValue
    if (form.configType === '2' && form.configValue) {
      try {
        const parsedValue = JSON.parse(form.configValue);
        if (Array.isArray(parsedValue)) {
          multiValueData.value = parsedValue.map((item: any, index: number) => ({
            tempId: Date.now() + index,
            key: item.key || '',
            value: item.value || '',
            description: item.description || ''
          }));
        }
      } catch (e) {
        console.error('解析多值配置失败:', e);
        multiValueData.value = [];
      }
    }
    
  } catch (error) {
    console.error('获取参数配置详情失败:', error)
    ElMessage.error('获取参数配置详情失败')
  } finally {
    openLoading.value = false
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  // 如果是多值配置，先转换数据
  if (form.configType === '2') {
    // 检查键名唯一性
    const keys = multiValueData.value.map(item => item.key);
    const uniqueKeys = new Set(keys);
    if (keys.length !== uniqueKeys.size) {
      ElMessage.error('键名必须唯一，请检查重复的键名');
      return;
    }
    
    // 检查键名是否为空
    for (const item of multiValueData.value) {
      if (!item.key || item.key.trim() === '') {
        ElMessage.error('所有键名不能为空');
        return;
      }
    }
    
    // 转换为JSON字符串
    const formattedData = multiValueData.value.map(item => ({
      key: item.key,
      value: item.value,
      description: item.description
    }));
    form.configValue = JSON.stringify(formattedData);
  }
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  openLoading.value = true
  try {
    if (form.configId) {
      await updateConfig(form)
      ElMessage.success('修改成功')
    } else {
      await addConfig(form)
      ElMessage.success('新增成功')
    }
    
    open.value = false
    getList()
  } catch (error) {
    console.error('提交表单失败:', error)
  } finally {
    openLoading.value = false
  }
}

// 删除按钮操作
const handleDelete = async (row?: SystemConfigApiModel.SysConfig) => {
  const configIds = row?.configId || ids.value
  
  try {
    await ElMessageBox.confirm('是否确认删除选中的参数配置?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delConfig(configIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    openLoading.value = true;
    const response = await exportConfig(queryParams);
    
    // 使用 DownloadUtil 处理导出
    const filename = `参数配置数据_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error(error.message || '导出失败');
  } finally {
    openLoading.value = false;
  }
}

// 初始化
onMounted(() => {
  getList()
  
  const $table = configTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})
</script>

<style scoped>
.el-button-group {
  margin-left: 10px;
}

.multi-value-container {
  width: 100%;
}

.multi-value-header {
  margin-bottom: 10px;
}

/* 确保表格在抽屉中正常显示 */
:deep(.vxe-table) {
  font-size: 14px;
}

:deep(.vxe-table .vxe-body--column) {
  padding: 8px 4px;
}
</style>