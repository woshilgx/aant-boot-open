<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <!-- 缓存服务器信息面板 -->
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="Redis版本" :value="cacheInfo.info?.redis_version || 'N/A'" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="运行模式" :value="cacheInfo.info?.redis_mode || 'N/A'" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="已用内存" :value="formatMemory(cacheInfo.info?.used_memory_human)" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="Key数量" :value="cacheInfo.dbSize || 0" />
            </el-col>
          </el-row>
        </template>
      </aa-panel>
      
      <el-row :gutter="10" class="mt-10">
        <!-- 键名列表 -->
        <el-col :span="14">
          <el-card style="height: calc(100vh - 230px)">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span><i class="el-icon-key"></i> 键名列表</span>
                <div>
                  <el-input
                    v-model="searchKey"
                    placeholder="搜索键名"
                    style="width: 260px; margin-right: 10px;"
                    clearable
                    @clear="handleSearch"
                    @keyup.enter="handleSearch"
                  >
                    <template #append>
                      <el-button :icon="Search" @click="handleSearch" />
                    </template>
                  </el-input>
                  <el-button
                    type="text"
                    :icon="Refresh"
                    @click="refreshCacheKeys"
                  >刷新</el-button>
                  <el-button
                    type="text"
                    :icon="Delete"
                    @click="handleBatchDelete"
                    v-access:code="['monitor:cache:del']"
                  >批量删除</el-button>
				  <el-button
				    type="text"
				    :icon="Delete"
				    @click="handleClearCacheAll"
				    v-access:code="['monitor:cache:del']"
				  >清理全部</el-button>
                </div>
              </div>
            </template>
            
            <vxe-table
              ref="cacheKeyTable"
              border
              round
              show-overflow
              size="medium"
              auto-resize
              :height="tableHeight"
              :loading="loading"
              :row-config="rowConfig"
              :column-config="columnConfig"
              :data="formattedCacheKeys"
              :sort-config="{trigger: 'cell', orders: ['desc', 'asc', null], remote: true}"
              @cell-click="handleCacheValue"
              @checkbox-all="selectKeyAllEvent"
              @checkbox-change="handleKeySelectionChange">
              <vxe-column type="checkbox" width="40" />
              <vxe-column type="seq" title="序号" width="60" />
              <vxe-column field="key" title="缓存键名" sortable />
              <vxe-column title="操作" width="80" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button
                    size="small"
                    type="danger"
                    plain
                    :icon="Delete"
                    @click="handleClearCacheKey(row.key)"
                    v-access:code="['monitor:cache:del']"
                  >删除</el-button>
                </template>
              </vxe-column>
            </vxe-table>
            
			
			<vxe-pager
			  :loading="loading"
			  v-model:currentPage="keyQueryParams.pageNum"
			  v-model:pageSize="keyQueryParams.pageSize"
			  :total="keyTotal"
			  @page-change="handleKeyPageChange"> </vxe-pager> 
          </el-card>
        </el-col>

        <!-- 缓存内容 -->
        <el-col :span="10">
          <el-card style="height: calc(100vh - 230px)">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span><i class="el-icon-document"></i> 缓存内容</span>
<!--                <el-button
                  type="text"
                  :icon="Delete"
                  @click="handleClearCacheAll"
                  v-access:code="['monitor:cache:del']"
                >清理全部</el-button> -->
              </div>
            </template>
            
            <el-form :model="cacheForm" label-width="100px">
              <el-form-item label="缓存键名:">
                <el-input v-model="cacheForm.cacheName" disabled/>
              </el-form-item>
			   <el-form-item label="数据类型:">
			      <el-input v-model="cacheForm.dataType" disabled />
			  </el-form-item>
              <el-form-item label="缓存内容:">
                <el-input
                  v-model="cacheForm.cacheValue"
                  type="textarea"
                  :rows="15"
                  disabled
                  resize="none"
                />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh, Delete } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight(300);

// 导入缓存API
import {
  getCacheInfo,
  pageCacheKeys,
  getCacheValue,
  clearCacheKey,
  clearCacheAll,
  deleteByKey,
  batchDelete
} from '#/api/monitor/cache';

import { SystemCacheApiModel } from '#/api/monitor/cache';

// 状态管理
const loading = ref(false)
const cacheKeys = ref<string[]>([])
const keyTotal = ref(0)
const searchKey = ref('')
const cacheForm = reactive({
  cacheKey: '',
  cacheValue: ''
})
const cacheInfo = reactive<SystemCacheApiModel.CacheInfo>({
  info: {},
  dbSize: 0,
  commandStats: []
})

// 选择状态
const selectedCacheKeys = ref<string[]>([])

// 键名查询参数
const INIT_KEY_QUERY_PARAMS = SystemCacheApiModel.createCacheKeyQuery();
const keyQueryParams = reactive<SystemCacheApiModel.CacheKeyQuery>({ ...INIT_KEY_QUERY_PARAMS });

// 表格引用
const cacheKeyTable = ref<VxeTableInstance>()

// 将字符串数组转换为对象数组，以便VXE Table正确处理
const formattedCacheKeys = computed(() => {
  return cacheKeys.value.map((key, index) => ({
    id: index, // 使用索引作为唯一ID
    key: key   // 保留原始键名
  }));
});

// 表格配置
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'id', // 使用id作为唯一标识
  isCurrent: true,
  isChecked: true
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

// 格式化内存显示
const formatMemory = (memory: string) => {
  return memory || '0B'
}

// 缓存键名表格选择事件
const selectKeyAllEvent = () => {
  getCacheKeySelectEvent();
};

const handleKeySelectionChange = () => {
  getCacheKeySelectEvent();
};

const getCacheKeySelectEvent = () => {
  if (!cacheKeyTable.value) return [];
  
  const selectRecords = cacheKeyTable.value.getCheckboxRecords();
  // 提取实际的键名字符串
  selectedCacheKeys.value = selectRecords.map(record => record.key); 
  return selectRecords;
};

// 键名分页事件
const handleKeyPageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  keyQueryParams.pageNum = currentPage;
  keyQueryParams.pageSize = pageSize;
  getAllCacheKeys();
};

// 搜索键名
const handleSearch = () => {
  keyQueryParams.pageNum = 0; // 重置到第一页
  getAllCacheKeys();
};

// 查询缓存服务器信息
const getCacheInfoData = async () => {
  try {
    const response = await getCacheInfo()
    Object.assign(cacheInfo, response.data)
  } catch (error) {
    console.error('获取缓存信息失败:', error)
    ElMessage.error('获取缓存信息失败')
  }
}

// 获取所有缓存键名
const getAllCacheKeys = async () => {
  loading.value = true
  try {
    const response = await pageCacheKeys({
      ...keyQueryParams,
      searchKey: searchKey.value
    })
    
    cacheKeys.value = response.data.keys || []
    keyTotal.value = response.data.total || 0
    
  } catch (error) {
    console.error('获取缓存键名列表失败:', error)
    ElMessage.error('获取缓存键名列表失败')
  } finally {
    loading.value = false
  }
}

// 刷新缓存键名列表
const refreshCacheKeys = () => {
  searchKey.value = ''; // 清空搜索条件
  keyQueryParams.pageNum = 0; // 重置到第一页
  getAllCacheKeys();
  getCacheInfoData();
  ElMessage.success('刷新键名列表成功')
}

// 清理指定键名缓存
const handleClearCacheKey = async (cacheKey: string) => {
  try {
    await ElMessageBox.confirm(`是否确认删除缓存键名"${cacheKey}"?`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteByKey(cacheKey)
    ElMessage.success(`删除缓存键名[${cacheKey}]成功`)
    getAllCacheKeys()
    // 如果删除的是当前查看的缓存，清空缓存内容
    if (cacheForm.cacheKey === cacheKey) {
      Object.assign(cacheForm, {
        cacheKey: '',
        cacheValue: ''
      })
    }
  } catch (error) {
    // 用户取消操作
  }
}

// 批量删除缓存
const handleBatchDelete = async () => {
  if (selectedCacheKeys.value.length === 0) {
    ElMessage.warning('请选择要删除的缓存键')
    return
  }
  
  try {
    await ElMessageBox.confirm(`是否确认删除选中的 ${selectedCacheKeys.value.length} 个缓存?`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await batchDelete(selectedCacheKeys.value)
    ElMessage.success(response.data || '批量删除成功')
    getAllCacheKeys()
    // 清空选择
    selectedCacheKeys.value = []
    // 如果删除的包含当前查看的缓存，清空缓存内容
    if (selectedCacheKeys.value.includes(cacheForm.cacheKey)) {
      Object.assign(cacheForm, {
        cacheKey: '',
        cacheValue: ''
      })
    }
  } catch (error) {
    // 用户取消操作
  }
}

// 查询缓存内容详细
const handleCacheValue = async (row: { row?: any }) => {
  // 现在row是一个对象，包含id和key属性
  const cacheKey = row.row.key
  if (!cacheKey) return
  try {
    const response = await getCacheValue(cacheKey)
    Object.assign(cacheForm, response.data)
  } catch (error) {
    console.error('获取缓存内容失败:', error)
    ElMessage.error('获取缓存内容失败')
  }
}

// 清理全部缓存
const handleClearCacheAll = async () => {
  try {
    await ElMessageBox.confirm('是否确认清理全部缓存?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await clearCacheAll()
    ElMessage.success('清理全部缓存成功')
    // 刷新所有数据
    getAllCacheKeys()
    getCacheInfoData()
    Object.assign(cacheForm, {
      cacheKey: '',
      cacheValue: ''
    })
  } catch (error) {
    // 用户取消操作
  }
}

// 初始化
onMounted(() => {
  getAllCacheKeys()
  getCacheInfoData()
})
</script>

<style scoped>
.mt-10 {
  margin-top: 10px;
}

.el-statistic {
  text-align: center;
}

:deep(.vxe-table--body-wrapper) {
  max-height: calc(100vh - 400px) !important;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>