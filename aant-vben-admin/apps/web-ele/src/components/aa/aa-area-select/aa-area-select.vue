<template>
  <el-cascader
    v-model="internalValue"
    :options="options"
    :filterable="filterable"
    :props="cascaderProps"
    :placeholder="placeholderText"
    :clearable="clearable"
    :size="size"
    :popper-class="`popper-class${height}`"
    :disabled="readonly"
    style="width: 100%"
    @change="handleChange"
  />
</template>

<!--
作者：xhq
时间：2021-11-22
更新时间：2025-01-16
说明：行政区划选择组件（Vue3 版本）

使用组件
<aa-area-select rootCode="440600" :clearable="false" :show-root="true" :level="2" v-model="form.areaCode" ></aa-area-select>

rootCode：根区域编码  比如佛山 440600，表示从佛山开始，既第一个是佛山
showRoot：是否显示根区域 ，比如rootCode 是佛山编码，showRoot为true 那么 会显示佛山，反之不显示佛山
level:显示等级，如rootCode 为佛山，level为2 那么显示到佛山一下行政区划2级包括佛山的话是三级
-->

<script setup lang="ts">
import { ref, watch, onMounted, nextTick, computed } from 'vue';
import { listArea } from '#/api/system/area';
import { useAreaStore } from '#/store';
import type { SysAreaApiModel } from '#/api/system/area';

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
  /** 是否可搜索 */
  filterable?: boolean;
  /** 根节点编码 */
  rootCode?: string;
  /** 是否显示根节点 */
  showRoot?: boolean;
  /** 选择结果是否包含 rootCode */
  includeRoot?: boolean;
  /** 下拉面板高度 */
  height?: number;
  /** 是否禁用 */
  readonly?: boolean;
  /** 是否只能选择叶子节点 */
  onlyLeaf?: boolean;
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
  filterable: false,
  rootCode: '', // 默认为空，加载所有数据
  showRoot: false,
  includeRoot: true,
  height: 300,
  readonly: false,
  onlyLeaf: true,
  openCache: true,
});

// 定义 emits
const emit = defineEmits<{
  'update:modelValue': [value: string];
  change: [value: string];
}>();

// 响应式数据
const internalValue = ref<string[]>([]);
const options = ref<SysAreaApiModel.SysArea[]>([]);
const placeholderText = ref('正在加载...');
const rootCodeLocal = ref('');

// 计算属性：级联选择器配置
const cascaderProps = computed(() => ({
  label: 'name',
  value: 'code',
  checkStrictly: !props.onlyLeaf || props.readonly,
}));

/**
 * 初始化组件
 */
const init = async () => {
  const strs = props.rootCode.split(',');
  rootCodeLocal.value = strs[strs.length - 1];

  placeholderText.value = '正在加载...';

  try {
    // 根据 openCache 属性决定使用缓存还是直接调用 API
    let data: SysAreaApiModel.SysArea[];
    if (props.openCache) {
      data = await useAreaStore().fetchAreaData(rootCodeLocal.value);
    } else {
      const response = await listArea(rootCodeLocal.value ? { rootCode: rootCodeLocal.value } : {});
      data = (response as any).data || [];
    }

    placeholderText.value = props.placeholder;

    // 如果没有指定 rootCode，加载所有数据
    if (!rootCodeLocal.value) {
      const ret = data.filter((i) => Number(i.type) <= props.level);
      // 找到顶层节点（parentId 为 '0'）
      options.value = buildTree(ret, 'id', 'parentId', 'children', '0');
      return;
    }

    // 找到根节点
    const root = data.filter((i) => i.code === rootCodeLocal.value);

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
          Number(i.type) >= rootType &&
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
      console.warn(`未找到编码为 ${rootCodeLocal.value} 的区域数据`);
      options.value = [];
    }
  } catch (error) {
    console.error('加载区域数据失败:', error);
    placeholderText.value = '加载失败';
    options.value = [];
  }
};

/**
 * 处理值变化
 */
const handleChange = (value: string[]) => {
  if (!value || value.length === 0) {
    emit('update:modelValue', '');
    emit('change', '');
  } else {
    let result = [...value];

    if (!props.showRoot && props.includeRoot) {
      // 头部加上 rootCode
      result.unshift(rootCodeLocal.value);
    }

    const emitValue = result.join(',');
    emit('update:modelValue', emitValue);
    emit('change', emitValue);
  }
};

/**
 * 将外部值转换为内部值
 */
const convertToInternalValue = (value: string | undefined) => {
  if (!value) {
    return [];
  }

  const area = value.split(',');

  if (props.showRoot) {
    return area;
  } else {
    // 如果不显示 rootCode 并且包含了 rootCode 的，那么去掉 rootCode
    if (props.includeRoot) {
      area.shift();
      return area;
    }
    return area;
  }
};

// 监听外部 modelValue 变化
watch(
  () => props.modelValue,
  (newVal) => {
    internalValue.value = convertToInternalValue(newVal);
  },
  { immediate: true },
);

// 监听 rootCode 变化
watch(
  () => props.rootCode,
  () => {
    nextTick(() => {
      init();
    });
  },
);

// 组件挂载时初始化
onMounted(() => {
  init();
});
</script>

<style>
/**===================100================ */
.popper-class100 {
  height: 100px;
}

.popper-class100 .el-cascader-panel {
  height: 100%;
}

.popper-class100 .el-scrollbar__wrap {
  height: 100%;
}

.popper-class100 .el-cascader-menu__wrap {
  max-height: 100px;
  height: auto !important;
  overflow-y: auto;
}

/**===================200================ */
.popper-class200 {
  height: 200px;
}

.popper-class200 .el-cascader-panel {
  height: 100%;
}

.popper-class200 .el-scrollbar__wrap {
  height: 100%;
}

.popper-class200 .el-cascader-menu__wrap {
  max-height: 200px;
  height: auto !important;
  overflow-y: auto;
}

/**===================300================ */
.popper-class300 {
  height: 300px;
}

.popper-class300 .el-cascader-panel {
  height: 100%;
}

.popper-class300 .el-scrollbar__wrap {
  height: 100%;
}

.popper-class300 .el-cascader-menu__wrap {
  max-height: 300px;
  height: auto !important;
  overflow-y: auto;
}

/**===================400================ */
.popper-class400 {
  height: 400px;
}

.popper-class400 .el-cascader-panel {
  height: 100%;
}

.popper-class400 .el-scrollbar__wrap {
  height: 100%;
}

.popper-class400 .el-cascader-menu__wrap {
  max-height: 400px;
  height: auto !important;
  overflow-y: auto;
}
</style>
