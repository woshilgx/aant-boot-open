<template>
<div>
  <el-form ref="genInfoForm" :model="info" :rules="rules" label-width="180px">
    <el-row>
      <el-col :span="12">
        <el-form-item label="生成模板" prop="tplCategory">
          <el-select v-model="info.tplCategory">
            <el-option label="单表（增删改查）" value="crud" />
            <el-option label="树表（增删改查）" value="tree"/>
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="前端模版" prop="genTem">
          <el-select v-model="info.genTem">
            <el-option label="Vue3 Element Plus" value="elementPlus">Vue3 Element Plus</el-option>
          </el-select>
        </el-form-item>
      </el-col>
	  
	  
	  <el-col :span="12">
	  		<el-form-item prop="packageName">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>包路径</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="包路径，如vip.angryant.project.shop.orders;
	  					vip.angryant.project固定格式，shop项目名称，orders订单模块" 
	  				placement="right">
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	           <el-input v-model="info.packageName" @change="doPackageName"/>
	  		</el-form-item>
	  </el-col>

      <el-col :span="12">
		<el-form-item prop="menuId">
		  <!-- 自定义label插槽 -->
		  <template #label>
			<div style="display: inline-flex; align-items: center">
			  <span>上级菜单</span>
			</div>
		  </template>
		  
		  <el-tree-select
			v-model="info.menuId"
			:data="menuOptions"
			:props="treeProps"
			node-key="menuId"
			:render-after-expand="false"
			check-strictly
			filterable
			placeholder="选择上级菜单"
			style="width: 100%"
		  />
		</el-form-item>
      </el-col>
	  


	  <el-col :span="12">
	  		<el-form-item prop="controllerMapping">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>ControllerMapping</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认根据生成包路径自动生成，可先填写生成包路径，Controller类上的@RequestMapping值，默认规则 '/模块名称/实体名称'" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
              <el-input v-model="info.controllerMapping" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="permissionPrefix">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>权限标识前缀</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认规则 'XXX:XXX'" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.permissionPrefix" />
	  		</el-form-item>
	  </el-col>

	  <el-col :span="12">
	  		<el-form-item prop="businessName">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>通用函数名称</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="方法名称的修饰(只能填写英文名称)，默认是表名称去掉第一个前缀如sys_post得到Post，生成前端ts方法如add{通用函数名称}，page{通用函数名称}，del{通用函数名称}" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
              <el-input v-model="info.businessName" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="functionName">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>通用功能描述</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="方法上的功能描述，如 {通用功能描述} 查询 ，{通用功能描述} 删除" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.functionName" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="pageViewPath">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>vue页面路径</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认根据ControllerMapping自动生成,也可以自定义" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.pageViewPath" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="viewName">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>vue页面名称</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认名称index,也可以自定义" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.viewName" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="pageApiPath">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>ts页面路径</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认根据ControllerMapping自动生成,也可以自定义" 
	  				placement="right">
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.pageApiPath" />
	  		</el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		<el-form-item prop="apiName">
	  		  <template #label>
	  			<div style="display: inline-flex; align-items: center">
	  			  <span>ts页面名称</span>
	  			  <el-tooltip 
	  				effect="dark" 
	  				content="默认名称index,也可以自定义" 
	  				placement="right"
	  			  >
	  				  <IconifyIcon
	  					icon="mdi-light:help-circle"
	  					style="cursor: pointer;"
	  				  />
	  			  </el-tooltip>
	  			</div>
	  		  </template>
	          <el-input v-model="info.apiName" />
	  		</el-form-item>
	  </el-col>
    </el-row>

    <el-row v-show="info.tplCategory == 'tree'">
	  <el-divider content-position="left">树配置信息</el-divider>
	  
	  <el-col :span="12">
	  		  <el-form-item prop="treeCode">
	  		    <template #label>
	  		  	<div style="display: inline-flex; align-items: center">
	  		  	  <span>树Id</span>
	  		  	  <el-tooltip 
	  		  		effect="dark" 
	  		  		content="一般为表唯一键" 
	  		  		placement="right"
	  		  	  >
	  		  		  <IconifyIcon
	  		  			icon="mdi-light:help-circle"
	  		  			style="cursor: pointer;"
	  		  		  />
	  		  	  </el-tooltip>
	  		  	</div>
	  		    </template>
	  		   <el-select v-model="info.treeCode" placeholder="请选择">
	  		     <el-option
	  		       v-for="column in info.columns"
	  		       :key="column.columnName"
	  		       :label="column.columnName + '：' + column.columnComment"
	  		       :value="column.columnName"
	  		     ></el-option>
	  		   </el-select>
	  		  </el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		  <el-form-item prop="treeParentCode">
	  		    <template #label>
	  		  	<div style="display: inline-flex; align-items: center">
	  		  	  <span>树父Id字段</span>
	  		  	  <el-tooltip 
	  		  		effect="dark" 
	  		  		content="树显示的父编码字段名， 一般为：parent_Id" 
	  		  		placement="right"
	  		  	  >
	  		  		  <IconifyIcon
	  		  			icon="mdi-light:help-circle"
	  		  			style="cursor: pointer;"
	  		  		  />
	  		  	  </el-tooltip>
	  		  	</div>
	  		    </template>
	  		    <el-select v-model="info.treeParentCode" placeholder="请选择">
	  		    			  <el-option
	  		    			    v-for="column in info.columns"
	  		    			    :key="column.columnName"
	  		    			    :label="column.columnName + '：' + column.columnComment"
	  		    			    :value="column.columnName"
	  		    			  ></el-option>
	  		    </el-select>
	  		  </el-form-item>
	  </el-col>
	  
	  <el-col :span="12">
	  		  <el-form-item prop="treeParentCode">
	  		    <template #label>
	  		  	<div style="display: inline-flex; align-items: center">
	  		  	  <span>树名称字段</span>
	  		  	  <el-tooltip 
	  		  		effect="dark" 
	  		  		content="树节点的显示名称字段名， 如：dept_name" 
	  		  		placement="right"
	  		  	  >
	  		  		  <IconifyIcon
	  		  			icon="mdi-light:help-circle"
	  		  			style="cursor: pointer;"
	  		  		  />
	  		  	  </el-tooltip>
	  		  	</div>
	  		    </template>
				  <el-select v-model="info.treeName" placeholder="请选择">
					<el-option
					  v-for="column in info.columns"
					  :key="column.columnName"
					  :label="column.columnName + '：' + column.columnComment"
					  :value="column.columnName"
					></el-option>
				  </el-select>
	  		  </el-form-item>
	  </el-col>
    </el-row>
  </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, defineProps, withDefaults } from 'vue'
import { IconifyIcon} from '@vben/icons';
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

// API
import { getSystemMenusList as listMenu } from '#/api/core'

// 定义Props
interface Props {
  info: any
}

const props = withDefaults(defineProps<Props>(), {
  info: () => ({})
})

// 表单引用
const genInfoForm = ref<FormInstance>()

// 菜单选项
const menuOptions = ref<any[]>([])

// 树形选择器配置
const treeProps = reactive({
  value: 'menuId',
  label: 'menuName',
  children: 'children'
})

// 表单验证规则
const rules = ref<FormRules>({
  tplCategory: [
    { required: true, message: "请选择生成模板", trigger: "blur" }
  ],
  packageName: [
    { required: true, message: "请输入生成包路径", trigger: "blur" }
  ],
  businessName: [
    { required: true, message: "请输入生成业务名", trigger: "blur" },
    { pattern: /^[A-Za-z][A-Za-z0-9]*$/, message: "业务名只能为英文或英文加数字", trigger: "blur" }
  ],
  functionName: [
    { required: true, message: "请输入生成功能名", trigger: "blur" }
  ],
  genTem: [
    { required: true, message: "选择代码模版", trigger: "blur" }
  ],
  viewName: [
    { required: true, message: "必填", trigger: "blur" }
  ],
  pageViewPath: [
    { required: true, message: "必填", trigger: "blur" }
  ],
  apiName: [
    { required: true, message: "必填", trigger: "blur" }
  ],
  pageApiPath: [
    { required: true, message: "必填", trigger: "blur" }
  ],
  permissionPrefix: [
    { required: true, message: "必填", trigger: "blur" }
  ],

})

/** 查询菜单下拉树结构 */
const getTreeselect = async () => {
  try {
    const response = await listMenu()
    
    menuOptions.value = []
    const mainMenu = { menuId: 0, menuName: '主类目', children: [] }
    mainMenu.children = handleTree(response.data)
    menuOptions.value.push(mainMenu)
  } catch (error) {
    console.error('获取菜单列表失败:', error)
    ElMessage.error('获取菜单列表失败')
  }
}

// 树形数据处理函数（与index.vue中的handleTree保持一致）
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

const doPackageName = () => {
  // 处理包名逻辑
  
}

// 暴露方法给父组件
defineExpose({
  getFormRef: () => genInfoForm.value
})

// 组件挂载时获取菜单数据
onMounted(() => {
  getTreeselect()
})
</script>

<style scoped>
	
</style>