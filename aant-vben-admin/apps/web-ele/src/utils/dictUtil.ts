import type { SystemApiModel,} from '#/api/system/dict/data';
import { getDictDataByType, } from '#/api/system/dict/data';
import { useDictStore } from '#/store';

// 字典项接口
export interface DictItem {
  dictValue: string;
  dictLabel: string;
  [key: string]: any;
}

// 字典映射类型
export type DictMap = Record<string, string>;

/**
 * 通过字典类型获取字典列表
 * @param dictType 字典类型
 * @param useStore 是否使用store，默认true
 * @returns 字典列表
 */
export async function getDictList(
  dictType: string, 
  useStore: boolean = true
): Promise<DictItem[]> {
  try {
    let dictData: DictItem[] = [];
    
    if (useStore) {
      // 使用store获取
      const dictStore = useDictStore();
      dictData = await dictStore.fetchDictData(dictType);
    } else {
      // 直接调用接口获取
      const response = await getDictDataByType(dictType);
      dictData = response.data || [];
    }
    
    return dictData;
  } catch (error) {
    console.error(`获取字典 ${dictType} 失败:`, error);
    return [];
  }
}

/**
 * 通过字典类型获取字典映射
 * @param dictType 字典类型
 * @param useStore 是否使用store
 * @returns 字典映射对象 {字典值: 字典标签}
 */
export async function getDictMap(
  dictType: string, 
  useStore: boolean = true
): Promise<DictMap> {
  const dictList = await getDictList(dictType, useStore);
  const map: DictMap = {};
  dictList.forEach(item => {
    map[item.dictValue] = item.dictLabel;
  });

  return map;
}

/**
 * 获取字典标签
 * @param dictType 字典类型
 * @param dictValue 字典值
 * @param defaultValue 默认值
 * @param useStore 是否使用store
 * @returns 字典标签
 */
export async function getDictLabel(
  dictType: string, 
  dictValue: string, 
  defaultValue: string = '',
  useStore: boolean = true
): Promise<string> {
  const dictMap = await getDictMap(dictType, useStore);
  return dictMap[dictValue] || defaultValue;
}

/**
 * 预加载多个字典
 * @param dictTypes 字典类型数组
 * @param useStore 是否使用store
 */
export async function preloadDicts(dictTypes: string[], useStore: boolean = true): Promise<void> {
  await Promise.all(
    dictTypes.map(dictType => getDictList(dictType, useStore))
  );
}

export default {
  getDictList,
  getDictMap,
  getDictLabel,
  preloadDicts
};