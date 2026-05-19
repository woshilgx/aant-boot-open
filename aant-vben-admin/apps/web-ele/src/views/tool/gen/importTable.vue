<template>
  <!-- 导入表 -->
  <vxe-drawer
    title="导入表"
    v-model="visible"
    width="860px"
    resize
    esc-closable
    :mask="true"
    :show-close="true"
    :destroy-on-close="true"
	show-footer
  >
    <div style="padding: 20px;">
      <el-form :model="queryParams" ref="queryForm" :inline="true">
        <el-form-item label="表名称" prop="tableName">
          <el-input
            v-model="queryParams.tableName"
            placeholder="请输入表名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="表描述" prop="tableComment">
          <el-input
            v-model="queryParams.tableComment"
            placeholder="请输入表描述"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh"   @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-row style="margin-top: 15px;">
        <el-table
          @row-click="clickRow"
          ref="table"
          :data="dbTableList"
          @selection-change="handleSelectionChange"
          :height="tableHeight"
        >
          <el-table-column type="selection" width="55"></el-table-column>
          <el-table-column prop="tableName" label="表名称"></el-table-column>
          <el-table-column prop="tableComment" label="表描述"></el-table-column>
          <el-table-column prop="createTime" label="创建时间"></el-table-column>
          <el-table-column prop="updateTime" label="更新时间"></el-table-column>
        </el-table>
        
        <pagination
          v-show="total>0"
          :total="total"
          :page.sync="queryParams.pageNum"
          :limit.sync="queryParams.pageSize"
          @pagination="getList"
        />
      </el-row>
    </div>
	
	<template #footer>
		<div class="footer-buttons-center">
			<el-button type="primary" @click="handleImportTable" :loading="btnLoading">确 定</el-button>
			<el-button @click="visible = false">取 消</el-button>
		</div>
	</template>
  </vxe-drawer>
</template>

<script setup>
import { ref, reactive, computed ,defineProps } from 'vue'
import {Search,Refresh,} from '@element-plus/icons-vue'
import { listDbTable, importTable } from "#/api/tool/gen";
import { ElMessage } from 'element-plus'

const emit = defineEmits(['ok'])
const visible = ref(false)
const btnLoading = ref(false)
const tables = ref([])
const total = ref(0)
const dbTableList = ref([])
const table = ref(null)
const queryForm = ref(null)

// 计算表格高度
const tableHeight = computed(() => {
  return window.innerHeight - 245
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  tableName: undefined,
  tableComment: undefined
})

// 显示弹框
const show = () => {
  getList()
  visible.value = true
}

const clickRow = (row) => {
  table.value.toggleRowSelection(row)
}

// 多选框选中数据
const handleSelectionChange = (selection) => {
  tables.value = selection.map(item => item.tableName)
}

// 查询表数据
const getList = () => {
  listDbTable(queryParams).then(res => {
    if (res.code === 200) {
      dbTableList.value = res.rows
      total.value = res.total
    }
  })
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryForm.value.resetFields()
  handleQuery()
}

/** 导入按钮操作 */
const handleImportTable = async () => {
  if (!tables.value.length) {
    ElMessage.warning('请选择要导入的表')
    return
  }
  try {
	btnLoading.value = true
    const response = await importTable(tables.value)
	
    ElMessage.success(response.msg)
    if (response.code === 200) {
      visible.value = false
      emit('ok')
    }
  } catch (error) {
    console.error('导入表失败:', error)
    ElMessage.error('导入表失败')
  }finally{
	  btnLoading.value = false
  }
}

// 暴露方法给父组件
defineExpose({
  show
})
</script>