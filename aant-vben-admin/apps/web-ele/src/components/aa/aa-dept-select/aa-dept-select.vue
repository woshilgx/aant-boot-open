<template>
  <div style="display: inline-block;" :style="{width: width}">
    <span v-if="showType === 'text'">{{ currSelectLabel }}</span>
    <el-tree-select
      v-else
      node-key="deptId"
      ref="treeRef"
      v-model="val"
      :data="deptTree"
      :multiple="multiple"
      :props="treeProps"
      :placeholder="placeholder"
      :disabled="disabled"
      :check-strictly="checkStrictly"
      @change="handleChange"
      :filterable="filterable"
      :filter-node-method="filterNodeMethod"
      :render-after-expand="false"
      :default-expanded-keys="defaultExpandedKeys"
      clearable
      style="width: 100%"
    >
      <template #default="{ data }">
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div>
            <span>{{ data.deptName }}</span>
            <span v-if="shouldShowCount && data.children && data.children.length > 0" class="count-class">
              ({{ data.children.length }})
            </span>
          </div>
        </div>
      </template>
    </el-tree-select>
  </div>
</template>

<script>
import { defineComponent, ref, watch, onMounted, computed, nextTick } from 'vue';
import { ElTreeSelect, ElButton } from 'element-plus';
import { listDept } from "#/api/system/dept";
import { convertToTree } from '#/utils/treeUtil';

export default defineComponent({
  name: "aa-dept-select",
  components: {
    ElTreeSelect,
    ElButton
  },
  props: {
    placeholder: {
      type: String,
      default: "请选择部门",
    },
    modelValue: {
      type: [String, Array],
      default: ""
    },
    defaultExpandLevel: {
      type: Number,
      default: 1,
      desc: "默认展开的层级"
    },
    shouldShowCount: {
      type: Boolean,
      default: true,
      desc: "是否显示子节点数量"
    },
    checkStrictly: {
      type: Boolean,
      default: true,
      desc: "true任何节点都可以被选择，否则只有子节点可被选择"
    },
    multiple: {
      type: Boolean,
      default: false,
      desc: "是否多选"
    },
    showType: {
      type: String,
      default: "select",
      desc: "显示方式"
    },
    disabled: {
      type: Boolean,
      default: false,
      desc: "是否禁用"
    },
    width: {
      type: String,
      default: "250px",
      desc: "宽度"
    },
    filterable: {
      type: Boolean,
      default: false,
      desc: "是否可搜索"
    },
  },
  emits: ['update:modelValue', 'change',],
  setup(props, { emit }) {
	  
    const treeRef = ref(null);
    const deptTree = ref([]);
    const dataList = ref([]);
    const currSelectLabel = ref("");
    const val = ref(props.multiple ? [] : null);
    const defaultExpandedKeys = ref([]);
    
    const treeProps = {
      value: 'deptId',
      label: 'deptName',
      children: 'children'
    };

    // 计算需要展开的节点keys
    const calculateExpandedKeys = (nodes, currentLevel, targetLevel, keys = []) => {
      if (currentLevel > targetLevel) return keys;
      
      nodes.forEach(node => {
        keys.push(node.deptId);
        if (node.children?.length) {
          calculateExpandedKeys(node.children, currentLevel + 1, targetLevel, keys);
        }
      });
      return keys;
    };

    // 设置默认展开的节点
    const setDefaultExpandedKeys = () => {
      if (deptTree.value.length > 0) {
        defaultExpandedKeys.value = calculateExpandedKeys(
          deptTree.value, 
          1, 
          props.defaultExpandLevel
        );
      }
    };

    // 节点过滤方法
    const filterNodeMethod = (value, data) => {
      if (!value) return true;
      return data.deptName.includes(value);
    };

    // 根据部门ID获取部门名称
    const getDeptNameById = (deptId) => {
      const dept = dataList.value.find(item => item.deptId === deptId);
      return dept ? dept.deptName : '';
    };

    // 将modelValue转换为数组格式
    const convertModelValueToArray = (modelValue) => {
      if (props.multiple) {
        if (Array.isArray(modelValue)) {
          return modelValue;
        } else if (typeof modelValue === 'string' && modelValue) {
          return modelValue.split(",");
        } else {
          return [];
        }
      } else {
        return modelValue;
      }
    };

    // 加载部门数据
    const loadDeptData = async () => {
      try {
        const response = await listDept();
        const data = response.data;
        
        dataList.value = JSON.parse(JSON.stringify(data));
        deptTree.value = convertToTree(data, 'deptId', 'parentId', 'children', '0');
        
        // 设置默认展开的节点
        setDefaultExpandedKeys();
        
        // 初始化当前选中标签
        initCurrLabel();
        
      } catch (error) {
        console.error("加载部门数据失败:", error);
      }
    };

    // 初始化当前选中标签
    const initCurrLabel = () => {
      // 转换modelValue为正确的格式
      const convertedValue = convertModelValueToArray(props.modelValue);
      
      if (props.showType === 'text') {
        if (props.multiple) {
          val.value = convertedValue;
          currSelectLabel.value = convertedValue
            .map(deptId => getDeptNameById(deptId))
            .filter(name => name) // 过滤掉空值
            .join(",");
        } else {
          val.value = props.modelValue;
          currSelectLabel.value = getDeptNameById(props.modelValue);
        }
      } else {
        // 非text模式下，只处理val的值，currSelectLabel不需要
        val.value = convertedValue;
      }
    };

    // 处理值变化
    const handleChange = (value) => {
      let emitValue;
      
      if (props.multiple) {
		emitValue = value;
      } else {
        emitValue = value;
      }
      
      emit('update:modelValue', emitValue);
      emit('change', value);
    };

    // 监听传入的 modelValue 变化
    watch(() => props.modelValue, (newValue) => {
      if (newValue !== undefined && newValue !== null) {
        initCurrLabel();
      } else {
        val.value = props.multiple ? [] : null;
        if (props.showType === 'text') {
          currSelectLabel.value = '';
        }
      }
    }, { immediate: true });

    // 监听默认展开层级变化
    watch(() => props.defaultExpandLevel, () => {
      if (deptTree.value.length > 0) {
        setDefaultExpandedKeys();
      }
    });

    // 监听部门树数据变化，当数据加载完成后设置默认展开
    watch(() => deptTree.value, (newTree) => {
      if (newTree.length > 0) {
        nextTick(() => {
          setDefaultExpandedKeys();
        });
      }
    });

    onMounted(() => {
      loadDeptData();
    });

    return {
      treeRef,
      deptTree,
      dataList,
      currSelectLabel,
      val,
      defaultExpandedKeys,
      treeProps,
      filterNodeMethod,
      handleChange
    };
  }
});
</script>

<style scoped>
	.count-class {
	  color: #909399;
	  font-size: 12px;
	  margin-left: 4px;
	}
</style>