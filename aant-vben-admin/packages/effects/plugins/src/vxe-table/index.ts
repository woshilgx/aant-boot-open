export { setupVbenVxeTable, getVxeUI } from './init';
export { globalVxeUI as getVxeUIInstance } from './allInit';
export type { VxeTableGridOptions } from './types';
export * from './use-vxe-grid';

export { default as VbenVxeGrid } from './use-vxe-grid.vue';
export type { VxeGridListeners, VxeGridProps } from 'vxe-table';

// ========== vxe-pc-ui 类型导出 ==========
// 从 vxe-pc-ui 导出常用组件的类型定义

// Image 组件（图片查看器）
export type {
  VxeImageProps,
  VxeImageEvents,
  VxeImageListeners,
  VxeImagePropTypes,
  VxeImageSlots,
} from 'vxe-pc-ui';

// Button 组件（按钮）
export type {
  VxeButtonProps,
  VxeButtonEvents,
  VxeButtonListeners,
  VxeButtonPropTypes,
} from 'vxe-pc-ui';

// Input 组件（输入框）
export type {
  VxeInputProps,
  VxeInputEvents,
  VxeInputListeners,
  VxeInputPropTypes,
} from 'vxe-pc-ui';

// NumberInput 组件（数字输入框）
export type {
  VxeNumberInputProps,
  VxeNumberInputEvents,
  VxeNumberInputListeners,
  VxeNumberInputPropTypes,
} from 'vxe-pc-ui';

// Select 组件（下拉选择）
export type {
  VxeSelectProps,
  VxeSelectEvents,
  VxeSelectListeners,
  VxeSelectPropTypes,
} from 'vxe-pc-ui';

// Checkbox 组件（复选框）
export type {
  VxeCheckboxProps,
  VxeCheckboxEvents,
  VxeCheckboxListeners,
  VxeCheckboxPropTypes,
} from 'vxe-pc-ui';

// Radio 组件（单选框）
export type {
  VxeRadioGroupProps,
  VxeRadioGroupEvents,
  VxeRadioGroupListeners,
  VxeRadioGroupPropTypes,
} from 'vxe-pc-ui';

// Modal 组件（模态框）
export type {
  VxeModalProps,
  VxeModalEvents,
  VxeModalListeners,
  VxeModalPropTypes,
} from 'vxe-pc-ui';

// Tooltip 组件（工具提示）
export type {
  VxeTooltipProps,
  VxeTooltipPropTypes,
} from 'vxe-pc-ui';

// Icon 组件（图标）
export type {
  VxeIconProps,
  VxeIconPropTypes,
} from 'vxe-pc-ui';

// Pager 组件（分页）
export type {
  VxePagerProps,
  VxePagerEvents,
  VxePagerListeners,
  VxePagerPropTypes,
} from 'vxe-pc-ui';

// Upload 组件（上传）
export type {
  VxeUploadProps,
  VxeUploadEvents,
  VxeUploadListeners,
  VxeUploadPropTypes,
} from 'vxe-pc-ui';

// Loading 组件（加载）
export type {
  VxeLoadingProps,
} from 'vxe-pc-ui';

// ImagePreview 组件（图片预览）
export type {
  VxeImagePreviewProps,
  VxeImagePreviewEvents,
  VxeImagePreviewListeners,
  VxeImagePreviewPropTypes,
} from 'vxe-pc-ui';

export { VxeTablePlugin } from './allInit'; 