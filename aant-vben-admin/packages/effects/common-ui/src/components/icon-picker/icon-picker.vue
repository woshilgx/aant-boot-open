<script setup lang="ts">
import type { VNode } from 'vue';
import { computed, ref, useAttrs, watch, watchEffect } from 'vue';
import { usePagination } from '@vben/hooks';
import { EmptyIcon, Grip, listIcons } from '@vben/icons';
import { $t } from '@vben/locales';
import {
  Button,
  Input,
  Pagination,
  PaginationEllipsis,
  PaginationFirst,
  PaginationLast,
  PaginationList,
  PaginationListItem,
  PaginationNext,
  PaginationPrev,
  VbenIcon,
  VbenIconButton,
  VbenPopover,
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from '@vben-core/shadcn-ui';
import { isFunction } from '@vben-core/shared/utils';
import { objectOmit, refDebounced, watchDebounced } from '@vueuse/core';
import { fetchIconsData } from './icons';
import { getLocalIcons } from './local-icons';

interface Props {
  pageSize?: number;
  /** 图标集的名字 */
  prefix?: string;
  /** 是否自动请求API以获得图标集的数据.提供prefix时有效 */
  autoFetchApi?: boolean;
  /**
   * 图标列表
   */
  icons?: string[];
  /** Input组件 */
  inputComponent?: VNode;
  /** 图标插槽名，预览图标将被渲染到此插槽中 */
  iconSlot?: string;
  /** input组件的值属性名称 */
  modelValueProp?: string;
  /** 图标样式 */
  iconClass?: string;
  type?: 'icon' | 'input';
  /** 服务类型：online-在线获取，local-本地离线 */
  service?: 'online' | 'local';
  /** 自定义 SVG 图标列表 */
  customIcons?: string[];
  /** 是否显示自定义图标 Tab */
  showCustomTab?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  prefix: 'ant-design',
  pageSize: 36,
  icons: () => [],
  iconSlot: 'default',
  iconClass: 'size-4',
  autoFetchApi: true,
  modelValueProp: 'modelValue',
  inputComponent : undefined,
  type: 'input',
  service: 'online',
  customIcons: () => [],
  showCustomTab: true,
});

const emit = defineEmits<{
  change: [string];
}>();

const attrs = useAttrs();

const modelValue = defineModel({ default: '', type: String });

const visible = ref(false);
const currentSelect = ref('');
const currentPage = ref(1);
const keyword = ref('');
const keywordDebounce = refDebounced(keyword, 300);
const innerIcons = ref<string[]>([]);
const loadingIcons = ref(false);
const activeTab = ref('prefix'); // 默认激活 prefix Tab

// 根据 prefix 生成 Tab 名称
const prefixTabName = computed(() => {
  if (!props.prefix) return '图标';
  
  // 将前缀转换为更友好的显示名称 
  const nameMap: Record<string, string> = {
    'lucide': 'Lucide',
    'ant-design': 'Ant Design',
    'mdi': 'Material Design',
    'heroicons': 'Heroicons',
    'ri': 'Remix Icon',
    'fa': 'Font Awesome'
  };
  
  return nameMap[props.prefix] || props.prefix.charAt(0).toUpperCase() + props.prefix.slice(1);
});

// 根据服务类型加载图标数据
watchDebounced(
  () => [props.prefix, props.service],
  async ([prefix, service]) => {
    if (prefix && prefix !== 'svg' && props.autoFetchApi) {
      loadingIcons.value = true;
      try {
        if (service === 'online') {
          innerIcons.value = await fetchIconsData(prefix);
        } else if (service === 'local') {
          innerIcons.value = await getLocalIcons(prefix);
        }
      } catch (error) {
        console.error('Failed to load icons:', error);
        innerIcons.value = [];
      } finally {
        loadingIcons.value = false;
      }
    }
  },
  { immediate: true, debounce: 500, maxWait: 1000 },
);

// Prefix 图标列表
const prefixList = computed(() => {
  try {
    if (props.prefix) {
      if (props.icons.length > 0) {
        return props.icons;
      }
      
      if (props.service === 'local') {
        return innerIcons.value;
      } else {
        if (
          props.prefix !== 'svg' &&
          props.autoFetchApi &&
          props.icons.length === 0
        ) {
          return innerIcons.value;
        }
        const icons = listIcons('', props.prefix);
        if (icons.length === 0) {
          console.warn(`No icons found for prefix: ${props.prefix}`);
        }
        return icons;
      }
    } else {
      return props.icons;
    }
  } catch (error) {
    console.error('Failed to load prefix icons:', error);
    return [];
  }
});

// 自定义 SVG 图标列表（不添加前缀，便于搜索）
const rawCustomList = computed(() => {
  return props.customIcons.map(icon => {
    // 如果已经包含 svg: 前缀，去掉前缀；否则直接返回
    return icon.startsWith('svg:') ? icon.replace('svg:', '') : icon;
  });
});

// 带前缀的自定义图标列表（用于显示和选择）
const customList = computed(() => {
  return rawCustomList.value.map(icon => `svg:${icon}`);
});

// 当前激活的图标列表
const currentList = computed(() => {
  if (activeTab.value === 'prefix') {
    return prefixList.value;
  } else {
    return rawCustomList.value; // 使用不带前缀的列表进行搜索
  }
});

const showList = computed(() => {
  const list = currentList.value.filter((item) =>
    item.toLowerCase().includes(keywordDebounce.value.toLowerCase()),
  );
  
  // 如果是自定义 Tab，返回带前缀的列表
  if (activeTab.value === 'custom') {
    return list.map(icon => `svg:${icon}`);
  }
  
  return list;
});

const { paginationList, total, setCurrentPage } = usePagination(
  showList,
  props.pageSize,
);

watchEffect(() => {
  currentSelect.value = modelValue.value;
});

watch(
  () => currentSelect.value,
  (v) => {
    emit('change', v);
  },
);

const handleClick = (icon: string) => {
  currentSelect.value = icon;
  modelValue.value = icon;
  close();
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  setCurrentPage(page);
};

function toggleOpenState() {
  visible.value = !visible.value;
}

function open() {
  visible.value = true;
}

function close() {
  visible.value = false;
}

function onKeywordChange(v: string) {
  keyword.value = v;
}

const searchInputProps = computed(() => {
  return {
    placeholder: $t('ui.iconPicker.search'),
    [props.modelValueProp]: keyword.value,
    [`onUpdate:${props.modelValueProp}`]: onKeywordChange,
    class: 'mx-2',
  };
});

function updateCurrentSelect(v: string) {
  currentSelect.value = v;
  const eventKey = `onUpdate:${props.modelValueProp}`;
  if (attrs[eventKey] && isFunction(attrs[eventKey])) {
    attrs[eventKey](v);
  }
}

const getBindAttrs = computed(() => {
  return objectOmit(attrs, [`onUpdate:${props.modelValueProp}`]);
});

// Tab 切换时重置搜索和分页
function handleTabChange(tab: string) {
  activeTab.value = tab;
  keyword.value = '';
  currentPage.value = 1;
  setCurrentPage(1);
}

// 计算 Tab 列表
const tabList = computed(() => {
  const tabs = [
    { value: 'prefix', label: prefixTabName.value }
  ];
  
  if (props.showCustomTab && props.customIcons.length > 0) {
    tabs.push({ value: 'custom', label: '自定义SVG' });
  }
  
  return tabs;
});

defineExpose({ toggleOpenState, open, close });
</script>

<template>
  <VbenPopover
    v-model:open="visible"
    :content-props="{ align: 'end', alignOffset: -11, sideOffset: 8 }"
    content-class="p-0 pt-3 w-full"
    trigger-class="w-full"
  >
    <template #trigger>
      <template v-if="props.type === 'input'">
        <component
          v-if="props.inputComponent"
          :is="inputComponent"
          :[modelValueProp]="currentSelect"
          :placeholder="$t('ui.iconPicker.placeholder')"
          role="combobox"
          :aria-label="$t('ui.iconPicker.placeholder')"
          aria-expanded="visible"
          :[`onUpdate:${modelValueProp}`]="updateCurrentSelect"
          v-bind="getBindAttrs"
        >
          <template #[iconSlot]>
            <VbenIcon
              :icon="currentSelect || Grip"
              class="size-4"
              aria-hidden="true"
            />
          </template>
        </component>
        <div class="relative w-full" v-else>
          <Input
            v-bind="$attrs"
            v-model="currentSelect"
            :placeholder="$t('ui.iconPicker.placeholder')"
            class="h-8 w-full pr-8"
            role="combobox"
            :aria-label="$t('ui.iconPicker.placeholder')"
            aria-expanded="visible"
          />
          <VbenIcon
            :icon="currentSelect || Grip"
            class="absolute right-1 top-1 size-6"
            aria-hidden="true"
          />
        </div>
      </template>
      <VbenIcon
        :icon="currentSelect || Grip"
        v-else
        class="size-4"
        v-bind="$attrs"
      />
    </template>

    <!-- Tab 切换 -->
    <Tabs v-model="activeTab" class="w-full" @update:modelValue="handleTabChange">
      <TabsList class="grid w-full" :class="`grid-cols-${tabList.length}`">
        <TabsTrigger 
          v-for="tab in tabList" 
          :key="tab.value" 
          :value="tab.value"
        >
          {{ tab.label }}
        </TabsTrigger>
      </TabsList>

      <!-- 搜索框 -->
      <div class="mb-2 flex w-full px-2 pt-2">
        <component
          v-if="inputComponent"
          :is="inputComponent"
          v-bind="searchInputProps"
        />
        <Input
          v-else
          class="h-8 w-full"
          :placeholder="$t('ui.iconPicker.search')"
          v-model="keyword"
        />
      </div>

      <!-- Prefix Tab 内容 -->
      <TabsContent value="prefix" class="mt-0">
        <template v-if="loadingIcons">
          <div class="flex-col-center text-muted-foreground min-h-[150px] w-full">
            <div class="mt-1 text-sm">{{ $t('common.loading') }}</div>
          </div>
        </template>

        <template v-else-if="paginationList.length > 0">
          <div class="grid max-h-[360px] w-full grid-cols-6 justify-items-center">
            <VbenIconButton
              v-for="(item, index) in paginationList"
              :key="index"
              :tooltip="item"
              tooltip-side="top"
              @click="handleClick(item)"
            >
              <VbenIcon
                :class="{
                  'text-primary transition-all': currentSelect === item,
                }"
                :icon="item"
              />
            </VbenIconButton>
          </div>
          <div
            v-if="total >= pageSize"
            class="flex-center flex justify-end overflow-hidden border-t py-2 pr-3"
          >
            <Pagination
              :items-per-page="36"
              :sibling-count="1"
              :total="total"
              show-edges
              size="small"
              @update:page="handlePageChange"
            >
              <PaginationList
                v-slot="{ items }"
                class="flex w-full items-center gap-1"
              >
                <PaginationFirst class="size-5" />
                <PaginationPrev class="size-5" />
                <template v-for="(item, index) in items">
                  <PaginationListItem
                    v-if="item.type === 'page'"
                    :key="index"
                    :value="item.value"
                    as-child
                  >
                    <Button
                      :variant="item.value === currentPage ? 'default' : 'outline'"
                      class="size-5 p-0 text-sm"
                    >
                      {{ item.value }}
                    </Button>
                  </PaginationListItem>
                  <PaginationEllipsis
                    v-else
                    :key="item.type"
                    :index="index"
                    class="size-5"
                  />
                </template>
                <PaginationNext class="size-5" />
                <PaginationLast class="size-5" />
              </PaginationList>
            </Pagination>
          </div>
        </template>

        <template v-else>
          <div class="flex-col-center text-muted-foreground min-h-[150px] w-full">
            <EmptyIcon class="size-10" />
            <div class="mt-1 text-sm">{{ $t('common.noData') }}</div>
          </div>
        </template>
      </TabsContent>

      <!-- 自定义 Tab 内容 -->
      <TabsContent v-if="showCustomTab" value="custom" class="mt-0">
        <template v-if="rawCustomList.length > 0">
          <template v-if="paginationList.length > 0">
            <div class="grid max-h-[360px] w-full grid-cols-6 justify-items-center">
              <VbenIconButton
                v-for="(item, index) in paginationList"
                :key="index"
                :tooltip="item.replace('svg:', '')"
                tooltip-side="top"
                @click="handleClick(item)"
              >
                <VbenIcon
                  :class="{
                    'text-primary transition-all': currentSelect === item,
                  }"
                  :icon="item"
                />
              </VbenIconButton>
            </div>
            <div
              v-if="total >= pageSize"
              class="flex-center flex justify-end overflow-hidden border-t py-2 pr-3"
            >
              <Pagination
                :items-per-page="36"
                :sibling-count="1"
                :total="total"
                show-edges
                size="small"
                @update:page="handlePageChange"
              >
                <PaginationList
                  v-slot="{ items }"
                  class="flex w-full items-center gap-1"
                >
                  <PaginationFirst class="size-5" />
                  <PaginationPrev class="size-5" />
                  <template v-for="(item, index) in items">
                    <PaginationListItem
                      v-if="item.type === 'page'"
                      :key="index"
                      :value="item.value"
                      as-child
                    >
                      <Button
                        :variant="item.value === currentPage ? 'default' : 'outline'"
                        class="size-5 p-0 text-sm"
                      >
                        {{ item.value }}
                      </Button>
                    </PaginationListItem>
                    <PaginationEllipsis
                      v-else
                      :key="item.type"
                      :index="index"
                      class="size-5"
                    />
                  </template>
                  <PaginationNext class="size-5" />
                  <PaginationLast class="size-5" />
                </PaginationList>
              </Pagination>
            </div>
          </template>
          <template v-else>
            <div class="flex-col-center text-muted-foreground min-h-[150px] w-full">
              <EmptyIcon class="size-10" />
              <div class="mt-1 text-sm">搜索无结果</div>
            </div>
          </template>
        </template>

        <template v-else>
          <div class="flex-col-center text-muted-foreground min-h-[150px] w-full">
            <EmptyIcon class="size-10" />
            <div class="mt-1 text-sm">暂无自定义图标</div>
          </div>
        </template>
      </TabsContent>
    </Tabs>
  </VbenPopover>
</template>