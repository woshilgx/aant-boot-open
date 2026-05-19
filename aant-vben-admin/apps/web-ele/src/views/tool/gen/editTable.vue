<template>
	 <div class="container">
		<el-tabs v-model="activeName">
		  <el-tab-pane label="生成信息" name="basic">
			<basic-info-form ref="basicInfoRef" :info="info" />
			<gen-info-form ref="genInfoRef" :info="info" />
		  </el-tab-pane>
		  <el-tab-pane label="字段信息" name="cloum">
			<el-table ref="dragTableRef" :data="columns" border row-key="columnId" :max-height="tableHeight" class="rounded-table">
			  <el-table-column label="序号" type="index" min-width="5%" class-name="allowDrag" />
			  <el-table-column
				label="字段列名"
				prop="columnName"
				min-width="10%"
				:show-overflow-tooltip="true"
			  />
			  <el-table-column label="字段描述" min-width="10%">
				<template #default="{ row }">
				  <el-input v-model="row.columnComment"></el-input>
				</template>
			  </el-table-column>
			  <el-table-column
				label="物理类型"
				prop="columnType"
				min-width="10%"
				:show-overflow-tooltip="true"
			  />
			  <el-table-column label="Java类型" min-width="11%">
				<template #default="{ row }">
				  <el-select v-model="row.javaType">
					<el-option label="Long" value="Long" />
					<el-option label="String" value="String" />
					<el-option label="Integer" value="Integer" />
					<el-option label="Double" value="Double" />
					<el-option label="BigDecimal" value="BigDecimal" />
					<el-option label="Date" value="Date" />
				  </el-select>
				</template>
			  </el-table-column>
			  <el-table-column label="java属性" min-width="10%">
				<template #default="{ row }">
				  <el-input v-model="row.javaField"></el-input>
				</template>
			  </el-table-column>

			  <el-table-column label="插入" min-width="5%">
				<template #default="{ row }">
				  <el-checkbox true-value="1" false-value="0" v-model="row.isInsert"></el-checkbox>
				</template>
			  </el-table-column>
			  <el-table-column label="编辑" min-width="5%">
				<template #default="{ row }">
				  <el-checkbox true-value="1" false-value="0" v-model="row.isEdit"></el-checkbox>
				</template>
			  </el-table-column>
			  <el-table-column label="列表" min-width="5%">
				<template #default="{ row }">
				  <el-checkbox true-value="1" false-value="0" v-model="row.isList"></el-checkbox>
				</template>
			  </el-table-column>
			  <el-table-column label="查询" min-width="5%">
				<template #default="{ row }">
				  <el-checkbox true-value="1" false-value="0" v-model="row.isQuery"></el-checkbox>
				</template>
			  </el-table-column>
			  <el-table-column label="查询方式" min-width="10%">
				<template #default="{ row }">
				  <el-select v-model="row.queryType">
					<el-option label="=" value="EQ" />
					<el-option label="!=" value="NE" />
					<el-option label=">" value="GT" />
					<el-option label=">=" value="GTE" />
					<el-option label="<" value="LT" />
					<el-option label="<=" value="LTE" />
					<el-option label="LIKE" value="LIKE" />
					<el-option label="BETWEEN" value="BETWEEN" />
				  </el-select>
				</template>
			  </el-table-column>
			  <el-table-column label="必填" min-width="5%">
				<template #default="{ row }">
				  <el-checkbox true-value="1" false-value="0" v-model="row.isRequired"></el-checkbox>
				</template>
			  </el-table-column>
			  <el-table-column label="栅格布局" min-width="12%">
				<template #default="{ row }">
				  <el-select v-model="row.rowType">
					<el-option label="el-col:8" value="8" />
					<el-option label="el-col:12" value="12" />
					<el-option label="el-col:24 " value="24" />
				  </el-select>
				</template>
			  </el-table-column>
			  <el-table-column label="显示类型" min-width="12%">
				<template #default="{ row }">
				  <el-select v-model="row.htmlType">
					<el-option label="文本框" value="input" />
					<el-option label="文本域" value="textarea" />
					<el-option label="富文本" value="editor" />
					<el-option label="下拉框" value="select" />
					<el-option label="单选框" value="radio" />
					<el-option label="复选框" value="checkbox" />
					<el-option label="日期控件" value="datetime" />
					<el-option label="行政区划" value="area" />
					<el-option label="文件库" value="imgUpload" />
					<el-option label="附件上传" value="fileUpload" />
					<el-option label="金额" value="money" />
					<el-option label="地图选点" value="mapPointSelect" />
				  </el-select>
				</template>
			  </el-table-column>
			  <el-table-column label="字典类型" min-width="12%">
				<template #default="{ row }">
				  <el-select
					v-if="row.htmlType === 'select' || row.htmlType === 'radio' || row.htmlType === 'checkbox'"
					v-model="row.dictType"
					clearable
					filterable
					placeholder="请选择"
				  >
					<el-option
					  v-for="dict in dictOptions"
					  :key="dict.dictType"
					  :label="dict.dictName"
					  :value="dict.dictType"
					>
					  <span style="float: left">{{ dict.dictName }}</span>
					  <span style="float: right; color: #8492a6; font-size: 13px">{{ dict.dictType }}</span>
					</el-option>
				  </el-select>
				</template>
			  </el-table-column>
			</el-table>
		  </el-tab-pane>
		</el-tabs>
		
		<div class="drawer-buttons">
		  <el-button type="primary" @click="submitForm" :loading="btnLoading">提交</el-button>
		  <el-button @click="close">返回</el-button>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, computed, watch, defineProps, withDefaults } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Sortable } from 'sortablejs'
import type { GenTableApiModel } from '#/api/tool/gen'

// API
import { getGenTable, updateGenTable } from '#/api/tool/gen'
import { getDictTypeOptions } from '#/api/system/dict/type'

// 组件
import BasicInfoForm from './basicInfoForm.vue'
import GenInfoForm from './genInfoForm.vue'

// 路由
const route = useRoute()
const router = useRouter()

// 定义emit事件
const emit = defineEmits(['closeDrawer'])

// 组件引用
const basicInfoRef = ref<InstanceType<typeof BasicInfoForm>>()
const genInfoRef = ref<InstanceType<typeof GenInfoForm>>()
const dragTableRef = ref()

// 状态管理
const activeName = ref('cloum')
const btnLoading = ref(false)
const columns = ref<GenTableApiModel.GenTableColumn[]>([])
const dictOptions = ref<any[]>([])
const info = reactive<Partial<GenTableApiModel.GenTable>>({})

// 定义 Props
interface Props {
  tableId?: number | null // 接收从父组件传递过来的 ID
}
const props = withDefaults(defineProps<Props>(), {
  tableId: null
})

// 计算表格高度
const tableHeight = computed(() => {
  return window.innerHeight - 245
})

// 获取表详细信息
const fetchTableData = async (tableId: number) => {
  if (!tableId) return
  
  try {
    const response = await getGenTable(Number(tableId))
    columns.value = response.data.rows || []
    Object.assign(info, response.data.info)
    
    // 设置默认值
    if (info.menuId === '') {
      info.menuId = null
    }
    
    // 设置默认模板
    if (!info.genTem) {
      info.genTem = 'vxe'
    }
  } catch (error) {
    console.error('获取表信息失败:', error)
    ElMessage.error('获取表信息失败')
  }
}

// 监听 tableId 的变化，以便在 prop 变化时获取新的数据
watch(() => props.tableId, (newVal) => {
  if (newVal) {
    fetchTableData(newVal)
  }
}, { immediate: true }) // immediate: true 意味着在组件挂载时也会立即执行一次

// 获取字典选项
const fetchDictOptions = async () => {
  try {
    const response = await getDictTypeOptions()
    dictOptions.value = response.data || []
  } catch (error) {
    console.error('获取字典选项失败:', error)
    ElMessage.error('获取字典选项失败')
  }
}

// 提交表单
const submitForm = async () => {
  btnLoading.value = true
  
  try {
    // 获取子组件的表单验证结果
    const basicForm = basicInfoRef.value?.getFormRef()
    const genForm = genInfoRef.value?.getFormRef()
    
    if (!basicForm || !genForm) {
      ElMessage.error('表单引用未找到')
      btnLoading.value = false
      return
    }
    
    const [basicValid, genValid] = await Promise.all([
      getFormPromise(basicForm),
      getFormPromise(genForm)
    ])
    
    if (basicValid && genValid) {
		  
      const genTable = {
		...info,
        columns:columns.value
      }
	  
      const response = await updateGenTable(genTable)
      ElMessage.success(response.msg || '操作成功')
      
      if (response.code === 200) {
        close()
      }
    } else {
      ElMessage.error('表单校验未通过，请重新检查提交内容')
    }
  } catch (error) {
    console.error('提交表单失败:', error)
    ElMessage.error('提交表单失败')
  } finally {
    btnLoading.value = false
  }
}

// 表单验证Promise封装
const getFormPromise = (form: any): Promise<boolean> => {
  return new Promise(resolve => {
    form.validate((valid: boolean) => {
      resolve(valid)
    })
  })
}

// 关闭页面 - 修改为触发emit事件
const close = () => {
  emit('closeDrawer')
}

// 初始化Sortable拖拽
const initSortable = () => {
  nextTick(() => {
    if (!dragTableRef.value) return
    
    const el = dragTableRef.value.$el.querySelectorAll('.el-table__body-wrapper > table > tbody')[0]
    
    if (!el) return
    
    Sortable.create(el, {
      handle: '.allowDrag',
      onEnd: (evt: any) => {
        const { oldIndex, newIndex } = evt
        if (oldIndex === newIndex) return
        
        const targetRow = columns.value.splice(oldIndex, 1)[0]
        columns.value.splice(newIndex, 0, targetRow)
        
        // 更新排序
        columns.value.forEach((column, index) => {
          column.sort = index + 1
        })
      }
    })
  })
}

// 初始化
onMounted(async () => {
  await fetchDictOptions()
  initSortable()
})
</script>

<style scoped>
.allowDrag {
  cursor: move;
}

/* 容器添加相对定位 */
.container {
  position: relative;
  min-height: 100%;
  padding-bottom: 100px; /* 为底部按钮留出空间 */
  box-sizing: border-box;
}

/* 按钮固定定位在底部 */
.drawer-buttons {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  padding: 10px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

/* 表格圆角样式 */
.rounded-table {
  border-radius: 3px;
}
</style>