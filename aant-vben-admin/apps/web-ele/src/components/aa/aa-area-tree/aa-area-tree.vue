<!--
作者：xhq
时间：2021-11-22
更新时间：2025-01-16
说明：行政区划树形选择组件（Vue3 版本）

使用组件
<aa-area-tree v-model="form.areaCode" root-code="440600" :show-root="true" :level="2" />

rootCode：根区域编码，比如佛山 440600
showRoot：是否显示根节点
level：显示等级
height：树形组件高度
defaultExpandAll：是否默认展开所有节点
expandOnClickNode：点击节点是否展开
-->




<template>
  <div id="areaTree" style="overflow: auto" :style="{ height: height }">
    <el-input
      v-model="filterText"
      placeholder="输入关键字进行过滤"
      clearable
    />
    <el-tree
      ref="treeRef"
      node-key="id"
      :data="options"
      :props="defaultProps"
      :default-expand-all="defaultExpandAll"
      :filter-node-method="filterNode"
      :expand-on-click-node="expandOnClickNode"
      @node-click="handleNodeClick"
    />
  </div>
</template>



<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { listArea } from '#/api/system/area';
import { useAreaStore } from '#/store';
import type { SysAreaApiModel } from '#/api/system/area';
import type ElTree from 'element-plus/el-tree';

/**
 * 构建树形结构
 * @param list 扁平数据列表
 * @param id id字段名
 * @param parentId 父id字段名
 * @param children children字段名
 * @param rootId 根节点id
 * @returns 树形结构
 */
function buildTree<T extends Record<string, any>>(
  list: T[],
  id: string,
  parentId: string,
  children: string,
  rootId?: string | null,
): T[] {
  const result: T[] = [];
  const map = new Map<string | number, T>();

  // 创建映射表
  list.forEach((item) => {
    map.set(item[id], { ...item, [children]: [] });
  });

  // 构建树形结构
  map.forEach((item) => {
    const parent = map.get(item[parentId]);
    if (parent) {
      if (!Array.isArray(parent[children])) {
        parent[children] = [];
      }
      parent[children].push(item);
    } else {
      // 如果没有指定根节点，或者当前项是根节点的直接子节点
      if (!rootId || item[parentId] === rootId) {
        result.push(item);
      }
    }
  });

  return result;
}

// 定义 props 类型
interface Props {
  /** 选中的区域编码（逗号分隔） */
  modelValue?: string;
  /** 是否可清空 */
  clearable?: boolean;
  /** 占位符 */
  placeholder?: string;
  /** 尺寸 */
  size?: string;
  /** 显示级别 */
  level?: number;
  /** 根节点编码 */
  rootCode?: string;
  /** 是否显示根节点 */
  showRoot?: boolean;
  /** 树形组件高度 */
  height?: string;
  /** 是否禁用 */
  readonly?: boolean;
  /** 是否默认展开所有节点 */
  defaultExpandAll?: boolean;
  /** 点击节点是否展开 */
  expandOnClickNode?: boolean;
  /** 是否开启缓存，默认开启 */
  openCache?: boolean;
}

// 定义 props
const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  clearable: true,
  placeholder: '请选择',
  size: '',
  level: 10,
  rootCode: '',
  showRoot: true,
  height: 'calc(100vh - 160px)',
  readonly: false,
  defaultExpandAll: false,
  expandOnClickNode: false,
  openCache: true,
});

// 定义 emits
const emit = defineEmits<{
  'update:modelValue': [value: string];
  change: [value: string];
  'node-click': [data: SysAreaApiModel.SysArea, node: any];
}>();

// 响应式数据
const filterText = ref('');
const options = ref<SysAreaApiModel.SysArea[]>([]);
const treeRef = ref<InstanceType<typeof ElTree>>();

const defaultProps = {
  children: 'children',
  label: 'name',
};

/**
 * 过滤节点
 */
const filterNode = (value: string, data: SysAreaApiModel.SysArea) => {
  if (!value) return true;
  return data.name.indexOf(value) !== -1;
};

/**
 * 处理节点点击
 */
const handleNodeClick = (data: SysAreaApiModel.SysArea, node: any) => {
  const value = data.code;
  emit('update:modelValue', value);
  emit('change', value);
  emit('node-click', data, node);
};

/**
 * 初始化组件
 */
const init = async () => {
  try {
    // 根据 openCache 属性决定使用缓存还是直接调用 API
    let data: SysAreaApiModel.SysArea[];
    if (props.openCache) {
      data = await useAreaStore().fetchAreaData(props.rootCode);
    } else {
      const response = await listArea(props.rootCode ? { rootCode: props.rootCode } : {});
      data = (response as any).data || [];
    }

    // 如果没有指定 rootCode，加载所有数据
    if (!props.rootCode) {
      const ret = data.filter((i) => Number(i.type) <= props.level);
      options.value = buildTree(ret, 'id', 'parentId', 'children', '0');
      return;
    }

    // 找到根节点
    const root = data.filter((i) => i.code === props.rootCode);

    if (root && root.length !== 0) {
      // 祖父节点的最后一个是否是为","
      const str = root[0].parentIds.substring(
        root[0].parentIds.length - 1,
        root[0].parentIds.length,
      );

      let parentIds = root[0].parentIds;
      if (str === ',') {
        parentIds = parentIds + root[0].id;
      } else {
        parentIds = parentIds + ',' + root[0].id;
      }
      const rootType = Number(root[0].type);

      const ret = data.filter((i) => {
        return (
          Number(i.type) <= rootType + props.level &&
          i.parentIds.indexOf(parentIds) === 0
        );
      });

      if (props.showRoot) {
        ret.unshift(root[0]);
        options.value = buildTree(
          ret,
          'id',
          'parentId',
          'children',
          root[0].parentId,
        );
      } else {
        options.value = buildTree(ret, 'id', 'parentId', 'children', root[0].id);
      }
    } else {
      console.warn(`未找到编码为 ${props.rootCode} 的区域数据`);
      options.value = [];
    }
  } catch (error) {
    console.error('加载区域数据失败:', error);
    options.value = [];
  }
};

// 监听过滤文本变化
watch(filterText, (val) => {
  treeRef.value?.filter(val);
});

// 组件挂载时初始化
onMounted(() => {
  init();
});

// 暴露方法给父组件
defineExpose({
  /**
   * 过滤树
   */
  filter: (value: string) => {
    treeRef.value?.filter(value);
  },
});
</script>

<style scoped>
#areaTree {
  padding: 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.el-input {
  margin-bottom: 12px;
}
</style>
