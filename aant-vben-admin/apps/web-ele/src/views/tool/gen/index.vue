<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <!-- 搜索面板 -->
      <aa-panel :max-height="'220px'" :min-height="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="表名称" prop="tableName">
              <el-input
                v-model="queryParams.tableName"
                placeholder="请输入表名称"
                clearable
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="表描述" prop="tableComment">
              <el-input
                v-model="queryParams.tableComment"
                placeholder="请输入表描述"
                clearable
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="创建时间">
              <el-date-picker
                v-model="dateRange"
                style="width: 240px"
                value-format="YYYY-MM-DD"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
          </el-form>
        </template>

        <!-- 查询按钮放入 btn 插槽 -->
        <template #btn>
          <el-button type="primary" :icon="Search" @click="handleQuery">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </template>
      </aa-panel>

      <!-- 工具栏 -->
      <vxe-toolbar ref="toolbarRef" custom>
        <template #buttons>
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button
                type="primary"
                :icon="Download"
                plain
                @click="handleGenTable"
                v-access:code="['tool:gen:code']"
              >
                生成
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="info"
                :icon="Upload"
                plain
                @click="openImportTable"
                v-access:code="['tool:gen:import']"
              >
                导入
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="success"
                :icon="Edit"
                plain
                :disabled="single"
                @click="handleEditTable"
                v-access:code="['tool:gen:edit']"
              >
                修改
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="danger"
                :icon="Delete"
                plain
                :disabled="multiple"
                @click="handleDelete"
                v-access:code="['tool:gen:remove']"
              >
                删除
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>

      <!-- 表格 -->
      <div class="table-wrapper">
        <vxe-table
          ref="tableRef"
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
          :data="tableList"
          :sort-config="{ trigger: 'cell', orders: ['desc', 'asc', null], remote: true }"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent"
        >
          <vxe-column type="checkbox" width="40" />
          <vxe-column type="seq" title="序号" width="50" />
          <vxe-column field="tableName" title="表名称" sortable :show-overflow-tooltip="true" width="240" />
          <vxe-column field="tableComment" title="表描述" sortable :show-overflow-tooltip="true" width="230" />
          <vxe-column field="className" title="实体" sortable :show-overflow-tooltip="true" width="230" />
          <vxe-column field="updateTime" title="更新时间" sortable width="160" />
          <vxe-column title="操作" align="center" width="280" fixed="right">
            <template #default="{ row }">
              <el-button
			    type="info"
                plain
                size="small"
                @click="handlePreview(row)"
                v-access:code="['tool:gen:preview']"
              >
                预览
              </el-button>
              <el-button
			   type="success"
                plain
                size="small"
                @click="handleEditTable(row)"
                v-access:code="['tool:gen:edit']"
              >
                编辑
              </el-button>
              <el-button
                plain
				type="danger"
                size="small"
                @click="handleDelete(row)"
                v-access:code="['tool:gen:remove']"
              >
                删除
              </el-button>
              <el-button
			    type="warning"
                plain
                size="small"
                @click="handleGenTable(row)"
                v-access:code="['tool:gen:code']"
              >
                生成代码
              </el-button>
            </template>
          </vxe-column>
        </vxe-table>

        <!-- 分页 -->
        <vxe-pager
          border
          size="medium"
          :loading="loading"
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :total="total"
          :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
          @page-change="handlePageChange"
        >
        </vxe-pager>
      </div>

      <!-- 预览对话框 -->
     <vxe-drawer :title="preview.title" v-model="preview.open" width="90%"  resize esc-closable>
        <el-tabs v-model="preview.activeName">
          <el-tab-pane
            v-for="(value, key) in preview.data"
            :label="key.substring(key.lastIndexOf('/') + 1, key.indexOf('.vm'))"
            :name="key.substring(key.lastIndexOf('/') + 1, key.indexOf('.vm'))"
            :key="key"
          >
            <pre>{{ value }}</pre>
          </el-tab-pane>
        </el-tabs>
      </vxe-drawer>

      <!-- 导入表组件 -->
     <import-table ref="importRef" @ok="handleQuery" />
	 
	 <vxe-drawer :title="drawerTitle"  v-model="drawerOpen" :width="drawerWidth" :loading="drawerLoading" resize esc-closable>
	    <template #default>
          <div>
			  <!-- 动态加载 editTable 组件，并传递 currentId 作为 prop -->
			  <!-- 确保抽屉打开且有 ID 时才渲染组件，避免不必要的初始化 -->
			  <!-- 使用 key 强制重新渲染组件，当 currentId 变化时 -->
			  <component 
				:is="editTableComponent" 
				v-if="drawerOpen && currentId" 
				:tableId="currentId" 
				:key="componentKey"
				@closeDrawer="drawerOpen = false"
			  />
	 	  </div>
	   </template>
	 </vxe-drawer>
    </el-card>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, nextTick, computed,markRaw, defineAsyncComponent } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Download, Upload, Edit, Delete, View } from '@element-plus/icons-vue'
import { Page } from '@vben/common-ui'
import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table'



// API
import { listTable, previewTable, delTable, batchGenCode } from '#/api/tool/gen'
import type { GenTableApiModel } from '#/api/tool/gen'
const EditTable = defineAsyncComponent(() => import('./editTable.vue'))

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
import { dynamicTableHeight } from '#/utils/dynamicTableHeight'
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('1380px')

// 使用动态高度 Hook
const tableHeight = dynamicTableHeight()

// 组件引用
const tableRef = ref<VxeTableInstance>()
const toolbarRef = ref<VxeToolbarInstance>()
const importRef = ref<InstanceType<typeof ImportTable>>()
const queryForm = ref()

// 状态管理
const loading = ref(true)
const tableList = ref<GenTableApiModel.GenTable[]>([])
const ids = ref<number[]>([])
const tableNames = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)
const total = ref(0)
const dateRange = ref<string[]>([])
const uniqueId = ref('')

const drawerTitle = ref('')
const drawerOpen = ref(false)
const drawerLoading = ref(false)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  tableName: undefined,
  tableComment: undefined
})

// 预览参数
const preview = reactive({
  open: false,
  title: '代码预览',
  data: {} as Record<string, string>,
  activeName: 'domain.java'
})

// 表格配置
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'tableId',
  isCurrent: true,
  isChecked: true
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

// 获取表格数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      ...queryParams,
      createTimeBetween: dateRange.value,
    }
    
    const response = await listTable(params)
    tableList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取生成表列表失败:', error)
    ElMessage.error('获取生成表列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置按钮操作
const resetQuery = () => {
  dateRange.value = []
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

// 生成代码操作
const handleGenTable = async (row?: GenTableApiModel.GenTable) => {
  try {
    const names = row?.tableName || tableNames.value.join(',');
    
    if (!names) {
      ElMessage.error('请选择要生成的数据');
      return;
    }
    
    // 调用批量生成代码接口
    const response = await batchGenCode(names);
    
    // 使用工具类下载文件
   const filename = DownloadUtil.generateTimestampFilename(`generated-${names}`);
   DownloadUtil.downloadResponse(response, filename, 'application/zip',true);
    
    ElMessage.success('代码生成并下载成功');
  } catch (error) {
    console.error('生成代码失败:', error);
    ElMessage.error('生成代码失败');
  }
};

// 打开导入表弹窗
const openImportTable = () => {
  if (importRef.value) {
    importRef.value.show()
  }
}

// 预览按钮
const handlePreview = async (row: GenTableApiModel.GenTable) => {
  try {
    const response = await previewTable(row.tableId!)
    preview.data = response.data
    preview.open = true
  } catch (error) {
    console.error('预览代码失败:', error)
    ElMessage.error('预览代码失败')
  }
}

// 多选框选中数据
const handleSelectionChange = () => {
  const selectRecords = tableRef.value?.getCheckboxRecords() || []
  ids.value = selectRecords.map(item => item.tableId!)
  tableNames.value = selectRecords.map(item => item.tableName)
  single.value = selectRecords.length !== 1
  multiple.value = selectRecords.length === 0
}

// 全选事件
const selectAllEvent = () => {
  handleSelectionChange()
}

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage
  queryParams.pageSize = pageSize
  getList()
}

// 单元格点击事件
const cellClickEvent: VxeTableEvents.CellClick<GenTableApiModel.GenTable> = ({ row, column }) => {
  // 可以添加特定的单元格点击逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  // 可以添加排序逻辑
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc'; // 修复字段名
  getList();
}

const currentId = ref<number | null>(null) // 存储当前要编辑的 ID
const componentKey = ref(0) // 用于强制重新渲染组件的 key

// 2. 使用 markRaw避免不必要的响应式开销
const editTableComponent = markRaw(EditTable)

// 监听 drawerOpen 的变化，如果关闭则重置
watch(drawerOpen, (newVal) => {
  if (!newVal) {
    // 抽屉关闭时，可以重置 currentId 和 componentKey
     currentId.value = null
     componentKey.value++
  }
})

// 监听 currentId 的变化，当其变化时更新组件 key 以强制重新渲染 editTable 组件
watch(currentId, (newId) => {
  if (newId) {
    componentKey.value++ // 改变 key 会使 component 重新创建
  }
})

// 修改按钮操作
const handleEditTable = (row?: GenTableApiModel.GenTable) => {
  currentId.value = row?.tableId || ids.value[0];
  drawerTitle.value = `【${row.tableName}】-生成代码配置`;
  drawerOpen.value = true;
}

// 删除按钮操作
const handleDelete = async (row?: GenTableApiModel.GenTable) => {
  const tableIds = row?.tableId ? [row.tableId] : ids.value
  
  try {
    await ElMessageBox.confirm('是否确认删除数据项?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delTable(tableIds.join(','))
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 初始化
onMounted(() => {
  getList()
  
  // 连接表格和工具栏
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})
</script>

<style scoped>
.table-wrapper {
  margin-top: 16px;
}

:deep(.vxe-table--render-wrapper) {
  border-radius: 4px;
}

:deep(.vxe-toolbar) {
  padding: 0;
  margin-bottom: 16px;
}
</style>