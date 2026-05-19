import { listDictByCache } from '#/api/system/dict/data';
import { defineStore } from 'pinia';

export const useDictStore = defineStore('dict', {
  state: () => ({
    dictCache: {} as Record<string, any[]>,
    isRequesting: {} as Record<string, boolean>,
  }),

  actions: {
    // 获取字典数据
    async fetchDictData(dictType: string) {
      // 如果已经有缓存，直接返回缓存数据
      if (this.dictCache[dictType]) {
        return this.dictCache[dictType];
      }
      
      // 如果当前正在请求该字典类型的数据，等待完成
      if (this.isRequesting[dictType]) {
        return new Promise<any[]>((resolve) => {
          const checkInterval = setInterval(() => {
            if (!this.isRequesting[dictType] && this.dictCache[dictType]) {
              clearInterval(checkInterval);
              resolve(this.dictCache[dictType]);
            }
          }, 50);
        });
      }
      
      try {
        // 标记当前字典类型正在请求中
        this.isRequesting[dictType] = true;
        
        // 发送 API 请求
        const response = await listDictByCache(dictType);
        const dictData = response.data || [];
        
        // 存入缓存
        this.dictCache[dictType] = dictData;
        
        return dictData;
      } catch (error) {
        console.error('获取字典数据失败:', error);
        return [];
      } finally {
        // 清除请求中状态
        this.isRequesting[dictType] = false;
      }
    },
    
    // 清除字典缓存（可选，用于当字典数据发生变化时更新）
    clearDictCache(dictType?: string) {
      if (dictType) {
        delete this.dictCache[dictType];
      } else {
        this.dictCache = {};
      }
    },
  },
});