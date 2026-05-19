<template>
  <Page auto-content-height >
	<el-card  shadow="never">
		<vxe-toolbar ref="toolbarRef" refresh :refresh-options="{ queryMethod }" custom>
			<template  #buttons> 
			   <el-button type="primary" plain @click="handleAdd">新增</el-button>
			</template>
			<template #tools>
				 <el-input
					  v-model="searchValue"
					  placeholder="请输入菜单名称"
					  clearable
					  style="width: 200px; margin-right: 10px;"
					  @change="handleSearch"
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
		:row-config="rowConfig"
        :column-config="columnConfig"
        :tree-config="treeConfig"
        :data="filteredTableData"
		show-overflow
        @toggle-tree-expand="toggleExpandChangeEvent"
      >
	  
		  <vxe-column field="menuName" title="菜单名称" tree-node fixed="left" width="180">
			  <template #default="{ row }">
				      <div style="display: flex; align-items: center; white-space: nowrap;">
				        <IconifyIcon 
				          :icon="row.icon" 
				          style="flex-shrink: 0; margin-right: 5px; min-width: 16px;font-size: 16px"
				        />
				        <span style="text-overflow: ellipsis;">
				          {{ row.menuName }}
				        </span>
				      </div>
			   </template>
		  </vxe-column>
		  <vxe-column field="menuType" title="类型" width="60">
			  <template #default="{ row }">
				  <el-tag effect="dark" v-if="row.menuType === 'M'" type="warning" size="small">目录</el-tag>
				  <el-tag effect="dark" v-if="row.menuType === 'C'" type="primary" size="small">菜单</el-tag>
				  <el-tag effect="dark" v-if="row.menuType === 'F'" type="success" size="small">按钮</el-tag>
				  <el-tag effect="dark" v-if="row.menuType === 'E'" type="info" size="small">内嵌</el-tag>
				  <el-tag effect="dark" v-if="row.menuType === 'L'" type="info" size="small">外链</el-tag>
			   </template>
		  </vxe-column>
		  <vxe-column field="orderNum" title="排序" width="70"></vxe-column>
		  <vxe-column field="authCode" title="权限标识" width="150"></vxe-column>
		  <vxe-column field="path" title="路由地址"></vxe-column>
		  <vxe-column field="component" title="组件路径"></vxe-column>
		  <vxe-column field="visible" title="可见" width="60">
			  <template #default="{ row }">
				   <el-tag 
				        :type="row.visible === '0' ? 'success' : 'danger'" 
				        size="small"
				      >
				        {{ row.visible === '0' ? '显示' : '隐藏' }}
				      </el-tag>
			   </template>
		  </vxe-column>
		  <vxe-column title="操作" width="300" fixed="right">
			<template #default="{ row }">
			  <div>
			   <el-button size="small" plain type="success"  @click="handleUpdate(row)">修改</el-button>
			   <el-button size="small" plain type="primary"  @click="handleAdd(row)">新增</el-button>
			   <el-button size="small" plain type="danger"  @click="handleDelete(row)">删除</el-button>
			  </div>
			</template>
		  </vxe-column>
		</vxe-table>
	</el-card>
	
	  <vxe-drawer :title="title" v-model="openDrawer" :width="drawerWidth" resize show-footer esc-closable>
	    <template #default>
	      <div style="padding-right: 40px;">
	        <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
	          <el-row justify="start">
	            <el-col :span="24">
	              <el-form-item label="菜单类型" prop="menuType">
	                <el-radio-group v-model="form.menuType">
	                  <el-radio-button label="目录" value="M" />
	                  <el-radio-button label="菜单" value="C" />
	                  <el-radio-button label="按钮" value="F" />
	                  <el-radio-button label="内嵌" value="E" />
	                  <el-radio-button label="外链" value="L" />
	                </el-radio-group>
	              </el-form-item>
	            </el-col>
	            
	            <el-col :span="12">
	              <el-form-item label="菜单名称" prop="menuName">
	                <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
	              </el-form-item>
	            </el-col>
	            
	            <el-col :span="12">
	              <el-form-item label="上级菜单" prop="parentId">
	                <el-tree-select
	                  v-model="form.parentId"
	                  :data="menuOptions"
	                  :props="treeProps"
	                  node-key="menuId"
	                  :render-after-expand="false"
	                  show-checkbox
	                  check-strictly
	                  filterable
	                  placeholder="选择上级菜单"
	                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            
            <!-- 菜单图标 - 按钮类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F'">
              <el-form-item>
                <template #label>
                  <div style="display: inline-flex; align-items: center">
                    <span>菜单图标</span>
                    <el-tooltip 
                      effect="dark" 
                      content="lucide：官方网https://lucide.dev/icons/categories 可以访问官方网选图标，更加方便" 
                      placement="right"
                    >
                      <CircleQuestionMark size="16" stroke-width="1.5"
                        style="cursor: pointer;"
                       />
                    </el-tooltip>
                  </div>
                </template>
                <el-input
                  v-model="form.icon"
                  clearable
                  placeholder="点击右侧按钮选择图标"
                >
                  <template #append>
                    <IconPicker v-model="form.icon" prefix="lucide" type="icon" service="local" :custom-icons="customIcons" />
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
            
            <!-- 路由名称 - 按钮和外链类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L'">
              <el-form-item label="路由名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入路由名称" />
              </el-form-item>
            </el-col>
            
            <!-- 路由地址 - 按钮和外链类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L'">
              <el-form-item label="路由地址" prop="path">
                <el-input v-model="form.path" placeholder="请输入路由地址" />
              </el-form-item>
            </el-col>
            
            <!-- 组件路径 - 只有菜单类型显示 -->
            <el-col :span="12" v-if="form.menuType == 'C'">
              <el-form-item label="组件路径" prop="component">
                <el-input v-model="form.component" placeholder="请输入组件路径" />
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="权限标识">
                <el-input v-model="form.authCode" placeholder="请权限标识" maxlength="50" />
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="显示排序" prop="orderNum">
                <el-input-number v-model="form.orderNum" style="width: 100%" :min="0" />
              </el-form-item>
            </el-col>
            
            <!-- 内嵌Iframe的URL - 只有内嵌类型显示 -->
            <el-col :span="12" v-if="form.menuType == 'E'">
              <el-form-item label="内嵌Iframe的URL">
                <el-input v-model="form.iframeSrc" placeholder="请输入内嵌Iframe的URL" maxlength="50" />
              </el-form-item>
            </el-col>
            
            <!-- 外链页面的URL - 只有外链类型显示 -->
            <el-col :span="12" v-if="form.menuType == 'L'">
              <el-form-item label="外链页面的URL">
                <el-input v-model="form.link" placeholder="请输入外链页面的URL" maxlength="50" />
              </el-form-item>
            </el-col>
            
            <!-- 徽标类型 - 按钮类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F'">
              <el-form-item label="徽标类型">
                <el-select
                  v-model="form.badgeType"
                  clearable
                  placeholder="请选择徽标类型"
                  style="width: 100%"
                >
                  <el-option key="dot" label="点" value="dot"/>
                  <el-option key="normal" label="文字" value="normal"/>
                </el-select>
              </el-form-item>
            </el-col>
            
            <!-- 徽标颜色 - 按钮类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F'">
              <el-form-item label="徽标颜色">
                <el-select
                  v-model="form.badgeVariants"
                  clearable
                  placeholder="请选择徽标颜色"
                  style="width: 100%"
                >
                  <el-option key="default" label="default" value="default"/>
                  <el-option key="destructive" label="destructive" value="destructive"/>
                  <el-option key="primary" label="primary" value="primary"/>
                  <el-option key="success" label="success" value="success"/>
                  <el-option key="warning" label="warning" value="warning"/>
                </el-select>
              </el-form-item>
            </el-col>
            
            <!-- 徽标内容 - 按钮类型不显示且徽标类型为normal时显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.badgeType == 'normal'">
              <el-form-item label="徽标内容">
                <el-input v-model="form.badge" placeholder="请选择徽标内容" maxlength="50" />
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="菜单状态" prop="visible">
                <el-radio-group v-model="form.visible">
                  <el-radio-button label="显示" value="0" />
                  <el-radio-button label="隐藏" value="1" />
                </el-radio-group>
              </el-form-item>
            </el-col>
            
            <!-- 是否缓存标签页 - 按钮和外链类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L'">
              <el-form-item label="是否缓存标签页" prop="keepAlive">
                <el-radio-group v-model="form.keepAlive">
                  <el-radio-button label="是" :value="true" />
                  <el-radio-button label="否" :value="false" />
                </el-radio-group>
              </el-form-item>
            </el-col>
            
            <!-- 是否固定在标签栏 - 按钮和外链类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L'">
              <el-form-item label="是否固定在标签栏" prop="affixTab">
                <el-radio-group v-model="form.affixTab">
                  <el-radio-button label="是" :value="true" />
                  <el-radio-button label="否" :value="false" />
                </el-radio-group>
              </el-form-item>
            </el-col>
            
            <!-- 在标签栏固定的顺序 - 按钮和外链类型不显示且固定在标签栏为true时显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L' && form.affixTab == true">
              <el-form-item label="在标签栏固定的顺序" prop="affixTabOrder">
                <el-input-number v-model="form.affixTabOrder" style="width: 100%" :min="0" />
              </el-form-item>
            </el-col>
            
            <!-- 是否在新窗口打开 - 按钮和外链类型不显示 -->
            <el-col :span="12" v-if="form.menuType !== 'F' && form.menuType !== 'L'">
              <el-form-item label="是否在新窗口打开" prop="openInNewWindow">
                <el-radio-group v-model="form.openInNewWindow">
                  <el-radio-button label="是" :value="true" />
                  <el-radio-button label="否" :value="false" />
                </el-radio-group>
              </el-form-item>
            </el-col>
            
            <!-- 菜单参数 - 只有菜单类型显示 -->
            <el-col :span="24" v-if="form.menuType == 'C'">
              <el-form-item>
                <template #label>
                  <div style="display: inline-flex; align-items: center">
                    <span>菜单参数</span>
                    <el-tooltip 
                      effect="dark" 
                      content="请输入标准的JSON格式数据，例如：{'key':'value'}" 
                      placement="right"
                    >
                      <CircleQuestionMark size="16" stroke-width="1.5"
                        style="cursor: pointer;"
                       />
                    </el-tooltip>
                  </div>
                </template>
                <el-input 
                  type="textarea" 
                  v-model="form.query" 
                  placeholder="请输入json格式" 
                  maxlength="500" 
                />
              </el-form-item>
            </el-col>
            
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" maxlength="225" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
    </template>
    <template #footer>
      <div class="footer-buttons-center">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </template>
  </vxe-drawer>

  </Page>
</template>


<script lang="ts" setup>
import { ref, reactive, onMounted, computed, onBeforeUnmount, watch, nextTick } from 'vue'

import { Page, useVbenDrawer } from '@vben/common-ui';

import { IconifyIcon,CircleQuestionMark } from '@vben/icons';
import { $t } from '@vben/locales';
import { IconPicker } from '@vben/common-ui';

import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'


import { getSystemMenusList, getSystemMenu, updateSystemMenu,delMenu, SystemMenusApi, } from '#/api';

//自定义图标
const customIcons = [
  "svg:antdv-logo",  
  "svg:avatar-1",    
  "svg:avatar-2",    
  "svg:avatar-3",    
  "svg:avatar-4",    
  "svg:cake",        
  "svg:card",        
  "svg:download"     
];

const loading = ref(false)
const toolbarRef = ref<VxeToolbarInstance>()
const tableRef = ref<VxeTableInstance<SystemMenusApi.SystemMenusVo>>()

// 添加展开状态管理
const expandedKeys = ref<Set<string | number>>(new Set())

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'menuId', // 推荐添加唯一键字段
  isCurrent: true,   // 可选：启用当前行高亮
  isChecked: true    // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

const treeConfig = reactive<VxeTablePropTypes.TreeConfig>({
  transform: true,
  rowField: 'menuId',
  parentField: 'parentId'
})

const tableData = ref<SystemMenusApi.SystemMenusVo[]>([])

// 保存当前展开状态
const saveExpandedState = () => {
  const $table = tableRef.value
  if ($table) {
    const expandedRecords = $table.getTreeExpandRecords()
    expandedKeys.value = new Set(expandedRecords.map(record => record.menuId))
  }
}

// 恢复展开状态
const restoreExpandedState = async () => {
  await nextTick() // 等待表格渲染完成
  const $table = tableRef.value
  if ($table && expandedKeys.value.size > 0) {
    // 遍历所有需要展开的节点
    expandedKeys.value.forEach(menuId => {
      const row = $table.getRowById(menuId)
      if (row) {
        $table.setTreeExpand(row, true)
      }
    })
  }
}

// 组件引用
const formRef = ref<FormInstance>()
const form = ref(SystemMenusApi.createDefaultMenu())
const openDrawer = ref(false)

// 加载数据
const loadData = async () => {
  loading.value = true;
  try {
    // 在重新加载前保存当前展开状态
    saveExpandedState()
    
    const result  = await getSystemMenusList();
    console.log(result)
    tableData.value = result?.data;
    
    // 恢复之前的展开状态
    await restoreExpandedState()
  } catch (error) {
    console.error("获取菜单数据失败:", error);
    //alert("获取菜单数据失败，请稍后重试");
  } finally {
    loading.value = false;
  }
};
    

const toggleExpandChangeEvent: VxeTableEvents.ToggleTreeExpand = (params) => {
  const $table = tableRef.value
  if ($table) {
    const { row, expanded } = params
    if (expanded) {
      expandedKeys.value.add(row.menuId)
    } else {
      expandedKeys.value.delete(row.menuId)
    }
    console.log('节点展开事件', expanded, '获取父节点：', $table.getParentRow(row))
  }
}


const expandAllEvent = () => {
  const $table = tableRef.value
  if ($table) {
    $table.setAllTreeExpand(true)
    // 更新展开状态
    const allRecords = $table.getData()
    expandedKeys.value = new Set(allRecords.map(record => record.menuId))
  }
}

const clearExpandEvent = () => {
  const $table = tableRef.value
  if ($table) {
    $table.clearTreeExpand()
    expandedKeys.value.clear()
  }
}

// 模拟后端接口
const queryMethod = () => {
  loadData()
}

// 添加搜索值引用
const searchValue = ref('')
// 计算属性：根据搜索值过滤表格数据
const filteredTableData = computed(() => {
  if (!searchValue.value) return tableData.value
  
  const searchLower = searchValue.value.toLowerCase()
  const filterNode = (node: SystemMenusApi.SystemMenusVo) => {
    // 检查当前节点是否匹配
    const isMatch = node.menuName?.toLowerCase().includes(searchLower)
    
    // 递归处理子节点
    if (node.children) {
      const children = node.children
        .map(child => ({ ...child })) // 浅拷贝
        .filter(child => filterNode(child))
      
      // 如果当前节点匹配或子节点有匹配，则保留该节点
      return isMatch || children.length > 0
    }
    return isMatch
  }
  
  // 处理原始数据（深拷贝以避免修改原始数据）
  return tableData.value
    .map(item => ({ ...item, children: item.children ? [...item.children] : [] }))
    .filter(filterNode)
})

// 添加搜索处理函数
const handleSearch = () => {
  // 计算属性会自动更新，这里只需确保展开匹配的节点
  // 搜索后恢复展开状态
  nextTick(() => {
    restoreExpandedState()
  })
}

// 表单校验
const rules = reactive({
  menuName: [
    { required: true, message: '菜单名称不能为空', trigger: 'blur' }
  ],
  orderNum: [
    { required: true, message: '菜单顺序不能为空', trigger: 'blur' }
  ],
  path: [
    { required: true, message: '路由地址不能为空', trigger: 'blur' },
  ],
  name: [
    { required: true, message: '路由名称不能为空', trigger: 'blur' },
  ],
})


const reset = () => {
  form.value = SystemMenusApi.createDefaultMenu();
  formRef.value?.resetFields()
  form.value.parentId = '0';
  form.value.menuType = 'M';
  form.value.visible = '1';
  form.value.keepAlive = false;
  form.value.affixTab = false;
  form.value.openInNewWindow =  false;
}

const title = ref('')
// 新增菜单
const handleAdd = async (row: any) => {
  // 保存当前展开状态
  saveExpandedState()
  
  reset()
  openDrawer.value = true
  getTreeselect();
  title.value = '新增菜单';
  
  if(row != null){
     form.value.parentId = row.menuId;
     // 确保父节点在操作后保持展开
     expandedKeys.value.add(row.menuId)
  }
} 

/** 修改按钮操作 */
const handleUpdate = async (row: any) => {
  // 保存当前展开状态
  saveExpandedState()
  
  reset()
  openDrawer.value = true
  getTreeselect();
  title.value = '修改菜单';
  console.log(row)
  const res = await getSystemMenu(row.menuId);
  form.value = res?.data;
  
  // 确保当前节点和父节点在操作后保持展开
  if (row.parentId) {
    expandedKeys.value.add(row.parentId)
  }
  expandedKeys.value.add(row.menuId)
}

/** 删除操作 */
const handleDelete = async (row: any) => {
  try {
    // 保存当前展开状态
    saveExpandedState()
    
    // 显示确认对话框
    await ElMessageBox.confirm(
      `确定要删除菜单 "${row.menuName}" 吗？`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning',
        center: true,  // 居中显示
      }
    )
    
    // 用户点击确认后执行删除
    const res = await delMenu(row.menuId)
    console.log(res);
    // 根据响应结果提示用户
    if (res.code === 200) {
      ElMessage.success('删除成功！')
      // 从展开状态中移除被删除的节点
      expandedKeys.value.delete(row.menuId)
      loadData(); // 重新加载数据
    } else {
      ElMessage.error(`删除失败: ${res.msg}`)
      // 删除失败，恢复之前的展开状态
      restoreExpandedState()
    }
  } catch (error) {
    // 用户点击取消时会进入 catch 块
    // 恢复之前的展开状态
    restoreExpandedState()
  }
}

const cancel = () => {
  openDrawer.value = false;
}
 
const submitForm = async () => {
  console.log(form.value)
  // 验证表单
  await formRef.value?.validate();

  // ✅ 兼容旧系统：将 authCode 赋值给 perms
  form.value.perms = form.value.authCode;

  try {
    await updateSystemMenu(form.value);

    ElMessage.success(form.value.menuId ? '修改成功' : '新增成功');
    openDrawer.value = false;

    // 重新加载数据并恢复展开状态
    await loadData();
  } catch (error) {
    ElMessage.error('操作失败');
    console.error(error);
  }
}

const drawerWidth = ref('800px')

const updateDrawerWidth = () => {
  const windowWidth = window.innerWidth
  if (windowWidth < 768) {
    drawerWidth.value = '90%'
  } else if (windowWidth < 992) {
    drawerWidth.value = '80%'
  } else {
    drawerWidth.value = '800px'
  }
}

const menuOptions = ref<any[]>([])
// 树形选择器配置
const treeProps = reactive({
  value: 'menuId',
  label: 'menuName',
  children: 'children'
})

// 获取菜单树结构
const getTreeselect = async () => {
  const res = await getSystemMenusList();
  menuOptions.value = []
  const menu = { menuId: '0', menuName: '主类目', children: [] as any[] }
  menu.children = handleTree(res.data)
  menuOptions.value.push(menu)
}

const handleTree = (data) => {
    // 1. 过滤按钮类型(F)的节点
    const filteredData = data.filter(item => item.menuType !== 'F');
    
    // 2. 构建树形结构
    const map = {};
    const tree = [];
    
    // 创建映射
    filteredData.forEach(item => {
        map[item.menuId] = { ...item, children: [] };
    });
    
    // 构建树
    filteredData.forEach(item => {
        const parent = map[item.parentId];
        if (parent) {
            parent.children.push(map[item.menuId]);
        } else {
            tree.push(map[item.menuId]);
        }
    });
    
    // 3. 按orderNum排序
    const sortTree = (nodes) => {
        return nodes.sort((a, b) => {
            const aOrder = parseInt(a.orderNum) || 0;
            const bOrder = parseInt(b.orderNum) || 0;
            return aOrder - bOrder;
        }).map(node => {
            if (node.children && node.children.length > 0) {
                node.children = sortTree(node.children);
            }
            return node;
        });
    };
    
    return sortTree(tree);
};

// 监听菜单类型变化，清理对应的链接字段
watch(() => form.value.menuType, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    handleMenuTypeChange(newVal, oldVal)
  }
})

// 处理菜单类型变化的函数（如果两个链接同时存在，保存后，内嵌会失效）
const handleMenuTypeChange = (newType: string, oldType: string) => {
  // 如果从内嵌切换到外链，清空内嵌链接
  if (oldType === 'E' && newType === 'L') {
    form.value.iframeSrc = ''
  }
  // 如果从外链切换到内嵌，清空外链链接
  else if (oldType === 'L' && newType === 'E') {
    form.value.link = ''
  }
  // 如果从内嵌或外链切换到其他类型，清空所有链接
  else if ((oldType === 'E' || oldType === 'L') && newType !== 'E' && newType !== 'L') {
    form.value.iframeSrc = ''
    form.value.link = ''
  }
  // 如果从其他类型切换到内嵌，确保外链为空
  else if (newType === 'E' && oldType !== 'L') {
    form.value.link = ''
  }
  // 如果从其他类型切换到外链，确保内嵌链接为空
  else if (newType === 'L' && oldType !== 'E') {
    form.value.iframeSrc = ''
  }
}


onBeforeUnmount(() => {
  window.removeEventListener('resize', updateDrawerWidth)
})

onMounted(() => {
  updateDrawerWidth()
  window.addEventListener('resize', updateDrawerWidth)
  
  loadData();
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})
</script>

<style scoped>

</style>
