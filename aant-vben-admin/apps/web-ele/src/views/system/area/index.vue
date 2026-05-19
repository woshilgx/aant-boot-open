<template>
  <Page auto-content-height >
    <el-card shadow="never">
      <vxe-toolbar ref="toolbarRef" :refresh="{ queryMethod }" custom>
        <template #buttons>
          <el-button
              type="primary"
              plain
              @click="handleAdd"
              v-access:code="['area:area:add']"
          >新增</el-button>
        </template>
        <template #tools>
                      <el-input
                          v-model="searchValue"
                          placeholder="请输入名称"
                          clearable
                          style="width: 200px; margin-right: 10px;"
                          @change="handleQuery"
                      />
          <el-button @click="expandAllEvent">展开所有</el-button>
          <el-button @click="clearExpandEvent">关闭所有</el-button>
        </template>
      </vxe-toolbar>

      <vxe-table
          border
          round
          :loading="loading"
          ref="tableRef"
          min-height="520"
          :row-config="rowConfig"
          :column-config="columnConfig"
          :tree-config="treeConfig"
          :data="filteredTableData"
          @toggle-tree-expand="toggleExpandChangeEvent"
      >
			<vxe-column field="name" title="名称" tree-node fixed="left"/>
			<vxe-column field="doSort" title="排序" width="150"/>
			<vxe-column field="code" title="区域编码" width="150"/>
			<vxe-column field="type" title="区域类型" width="150">
				<template #default="{ row }">
				  <aa-dict-view :value="row.type" dictType="area_type" tag-type="success"></aa-dict-view>
				</template>
			</vxe-column>
			<vxe-column field="remark" title="备注信息" width="150"/>
        <vxe-column title="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div>
              <el-button
                  size="small"
                  plain
                  type="success"
                  @click="handleUpdate(row)"
                  v-access:code="['area:area:edit']"
              >修改</el-button>
              <el-button
                  size="small"
                  plain
                  type="primary"
                  @click="handleAdd(row)"
                  v-access:code="['area:area:add']"
              >新增</el-button>
              <el-button
                  size="small"
                  plain
                  type="danger"
                  @click="handleDelete(row)"
                  v-access:code="['area:area:remove']"
              >删除</el-button>
            </div>
          </template>
        </vxe-column>
      </vxe-table>
    </el-card>

    <vxe-drawer :title="title" v-model="openDrawer" :width="drawerWidth" :loading="openLoading" resize show-footer esc-closable>
      <template #default>
        <div style="padding-right: 40px;">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
            <el-row justify="start">
                              <el-col :span="12">
                                <el-form-item label="父级编号" prop="parentId">
                                  <el-tree-select
                                      v-model="form.parentId"
                                      :data="areaOptions"
                                      :props="treeProps"
                                      node-key="id"
                                      :render-after-expand="false"
                                      check-strictly
                                      filterable
                                      placeholder="选择父级编号"
                                      :default-expanded-keys="defaultExpandedKeys"
                                      style="width: 100%"
                                  />
                                </el-form-item>
                              </el-col>
                              <el-col :span="24">
                                <el-form-item label="所有父级编号" prop="parentIds">
                                  <el-input v-model="form.parentIds" type="textarea" placeholder="请输入所有父级编号" show-word-limit maxlength="200" clearable/>
                                </el-form-item>
                              </el-col>
                              <el-col :span="12">
                                <el-form-item label="名称" prop="name">
                                  <el-input v-model="form.name" placeholder="请输入名称" clearable/>
                                </el-form-item>
                              </el-col>
                              <el-col :span="12">
                                <el-form-item label="排序" prop="doSort">
								  <el-input-number v-model="form.doSort" style="width: 100%;" controls-position="right" :min="0" />
                                </el-form-item>
                              </el-col>
                              <el-col :span="12">
                                <el-form-item label="区域编码" prop="code">
                                  <el-input v-model="form.code" placeholder="请输入区域编码" clearable/>
                                </el-form-item>
                              </el-col>
							  <el-col :span="12">
								  <el-form-item label="区域类型" prop="type">
									<aa-dict-select v-model="form.type" dictType="area_type"></aa-dict-select>
								  </el-form-item>
							  </el-col>
                              <el-col :span="24">
                                <el-form-item label="备注信息" prop="remark">
                                  <el-input v-model="form.remark" type="textarea" placeholder="请输入备注信息" show-word-limit maxlength="200" clearable/>
                                </el-form-item>
                              </el-col>
            </el-row>
          </el-form>
        </div>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button type="primary" @click="submitForm" :loading="openLoading">保存</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script lang="ts" setup>
  import { ref, reactive, onMounted, computed, onBeforeUnmount, nextTick } from 'vue'
  import { Page } from '@vben/common-ui'
  import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
  import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table'

  import {
    listArea,
    getArea,
    delArea,
    addArea,
    updateArea
  } from "#/api/system/area/index"
  import { SysAreaApiModel } from '#/api/system/area/index';

  // 使用响应式 drawer 宽度
  const drawerWidth = ref('800px')
  const loading = ref(false)
  const openLoading = ref(false)
  const openDrawer = ref(false)
  const toolbarRef = ref<VxeToolbarInstance>()
  const tableRef = ref<VxeTableInstance<SysAreaApiModel.SysArea>>()
  const tableData = ref<SysAreaApiModel.SysArea[]>([])
  const formRef = ref<InstanceType<typeof ElForm>>()
  const title = ref('')

  // 表单初始化
  const INIT_FORM_DATA = SysAreaApiModel.createArea();
  const form = reactive<SysAreaApiModel.SysArea>({ ...INIT_FORM_DATA });

  // 查询参数初始化
  const INIT_QUERY_PARAMS = SysAreaApiModel.createAreaQuery();
  const queryParams = reactive<SysAreaApiModel.SysAreaQuery>({ ...INIT_QUERY_PARAMS });

  // 完善 rowConfig 的类型声明
  const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
    isHover: true,
    keyField: 'id',
    isCurrent: true,
    isChecked: true
  })

  const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
    resizable: true
  })

  const treeConfig = reactive<VxeTablePropTypes.TreeConfig>({
    transform: true,
    rowField: 'id',
    parentField: 'parentId',
  })

  // 表单校验规则
  const rules = reactive({
            parentId: [{
					required: true,
					message: "父级编号不能为空",
					rigger: "blur"
            }],
            name: [{
					required: true,
					message: "名称不能为空",
					trigger: "blur"
            }],
            code: [{
					required: true,
					message: "区域编码不能为空",
					trigger: "blur"
            }],
            type: [{
					required: true,
					message: "区域类型不能为空",
					trigger: "blur"
            }],
  })

  // 部门树结构数据
  const areaOptions = ref([])
  const defaultExpandedKeys = ref([])
  // 树形选择器配置
  const treeProps = reactive({
    value: 'id',
    label: 'name',
    children: 'children'
  })

  // 表单重置
  const reset = () => {
    // 获取新的初始数据
    const newFormData = SysAreaApiModel.createArea();
    // 清空现有表单数据
    Object.keys(form).forEach(key => {
      delete form[key];
    });
    // 设置新的表单数据
    Object.assign(form, newFormData);
    // 重置表单验证
    if (formRef.value) {
      nextTick(() => {
        formRef.value?.clearValidate();
      });
    }
  }

  // 加载数据
  const loadData = async () => {
    loading.value = true
    try {
      const result = await listArea(queryParams)
      tableData.value = result?.data
	  //默认展开所有节点
      // nextTick(() => {
      //   expandAllEvent()
      // })
    } catch (error) {
      console.error("获取区域数据失败:", error)
    } finally {
      loading.value = false
    }
  }

  const toggleExpandChangeEvent: VxeTableEvents.ToggleTreeExpand = (params) => {
    const $table = tableRef.value
    if ($table) {
      const { row, expanded } = params
      console.log('节点展开事件', expanded, '获取父节点：', $table.getTreeParentRow(row))
    }
  }

  const expandAllEvent = () => {
    const $table = tableRef.value
    if ($table) {
         $table.setAllTreeExpand(true)
    }
  }

  const clearExpandEvent = () => {
    const $table = tableRef.value
    if ($table) {
          $table.clearTreeExpand()
    }
  }

  // 树刷新
  const queryMethod = () => {
    loadData()
  }

  // 添加搜索值引用
  const searchValue = ref('')
  // 过滤后的表格数据
  const filteredTableData = computed(() => {
    if (!searchValue.value) return tableData.value

    const searchLower = searchValue.value.toLowerCase()
    const filterNode = (node) => {
      // 检查当前节点是否匹配
      const isMatch = node.name?.toLowerCase().includes(searchLower)

      // 递归处理子节点
      if (node.children) {
        const children = node.children
            .map(child => ({ ...child }))
            .filter(child => filterNode(child))

        // 如果当前节点匹配或子节点有匹配，则保留该节点
        return isMatch || children.length > 0
      }
      return isMatch
    }

    // 处理原始数据
    return tableData.value
        .map(item => ({ ...item, children: item.children ? [...item.children] : [] }))
        .filter(filterNode)
  })

  // 搜索处理函数
  const handleSearch = () => {
    expandAllEvent()
  }

  // 查询按钮操作
  const handleQuery = () => {
    loadData()
  }

  // 新增按钮操作
  const handleAdd = (row) => {
    reset()
    openDrawer.value = true
    getTreeselect()
    title.value = '新增区域'

    if (row != null) {
      form.id = undefined
      form.parentId = row.id
    }
  }

  // 修改按钮操作
  const handleUpdate = async (row) => {
    reset()
    openDrawer.value = true
    getTreeselect()
    title.value = '修改区域'

    openLoading.value = true
    try {
      const res = await getArea(row.id)
	  console.log(res);
	  if (res.data) {
	    Object.assign(form, res.data)
	  }
	} finally {
      openLoading.value = false
    }
  }

  // 提交表单
  const submitForm = async () => {
    if (!formRef.value) return

    const valid = await formRef.value.validate()
    if (!valid) return

    openLoading.value = true
    try {
      if (form.id) {
        await updateArea(form)
        ElMessage.success('修改成功')
      } else {
        await addArea(form)
        ElMessage.success('新增成功')
      }

      openDrawer.value = false
      loadData()
    } catch (error) {
      console.error('提交表单失败:', error)
    } finally {
      openLoading.value = false
    }
  }

  // 删除操作
  const handleDelete = async (row) => {
    try {
      await ElMessageBox.confirm(
          `是否确认删除该数据项?`,
          '警告',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
      )
	
      await delArea([row.id])
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      // 用户点击取消
    }
  }

  // 取消按钮
  const cancel = () => {
    openDrawer.value = false
    reset()
  }

  // 获取树结构
  const getTreeselect = async () => {
    const res = await listArea()
    areaOptions.value = []
    const treeData = { id: '0', name: '顶级节点', children: [] }
    treeData.children = handleTree(res.data)
    areaOptions.value.push(treeData)

    // 设置默认展开的节点
    defaultExpandedKeys.value = ['0']
    if (treeData.children && treeData.children.length > 0) {
      treeData.children.forEach(child => {
        defaultExpandedKeys.value.push(child.id)

        if (child.children && child.children.length > 0) {
          child.children.forEach(grandChild => {
            defaultExpandedKeys.value.push(grandChild.id)
          })
        }
      })
    }
  }

  const handleTree = (data) => {
    const map = {}
    const tree = []

    // 创建映射
    data.forEach(item => {
      map[item.id] = { ...item, children: [] }
    })

    // 构建树
    data.forEach(item => {
      const parent = map[item.parentId]
      if (parent) {
        parent.children.push(map[item.id])
      } else {
        tree.push(map[item.id])
      }
    })

    // 按orderNum排序
    const sortTree = (nodes) => {
      return nodes.sort((a, b) => {
        const aOrder = parseInt(a.orderNum) || 0
        const bOrder = parseInt(b.orderNum) || 0
        return aOrder - bOrder
      }).map(node => {
        if (node.children && node.children.length > 0) {
          node.children = sortTree(node.children)
        }
        return node
      })
	    return nodes
     }

    return sortTree(tree)
  }

  onMounted(() => {
    loadData()
    const $table = tableRef.value
    const $toolbar = toolbarRef.value
    if ($table && $toolbar) {
       $table.connect($toolbar)
    }
  })
</script>

<style scoped>
  .footer-buttons-center {
    display: flex;
    justify-content: center;
    gap: 10px;
  }
</style>