import { listArea } from '#/api/system/area';
import { defineStore } from 'pinia';
import type { SysAreaApiModel } from '#/api/system/area';

export const useAreaStore = defineStore('area', {
  state: () => ({
    // 区域数据缓存，key 为 rootCode
    areaCache: {} as Record<string, SysAreaApiModel.SysArea[]>,
    // 正在请求的标记，防止并发请求
    isRequesting: {} as Record<string, boolean>,
  }),

  actions: {
    /**
     * 获取区域数据（带缓存）
     * @param rootCode 根区域编码，为空字符串时表示获取全部
     * @returns 区域数据数组
     */
    async fetchAreaData(rootCode: string = '') {
      const cacheKey = rootCode || 'all';

      // 如果已经有缓存，直接返回缓存数据
      if (this.areaCache[cacheKey]) {
        return this.areaCache[cacheKey];
      }

      // 如果当前正在请求该数据，等待完成
      if (this.isRequesting[cacheKey]) {
        return new Promise<SysAreaApiModel.SysArea[]>((resolve) => {
          const checkInterval = setInterval(() => {
            if (!this.isRequesting[cacheKey] && this.areaCache[cacheKey]) {
              clearInterval(checkInterval);
              resolve(this.areaCache[cacheKey]);
            }
          }, 50);
        });
      }

      try {
        // 标记当前 key 正在请求中
        this.isRequesting[cacheKey] = true;

        // 发送 API 请求
        const response = await listArea(rootCode ? { rootCode } : {});
        const areaData = (response as any).data || [];

        // 存入缓存
        this.areaCache[cacheKey] = areaData;

        return areaData;
      } catch (error) {
        console.error('获取区域数据失败:', error);
        return [];
      } finally {
        // 清除请求中状态
        this.isRequesting[cacheKey] = false;
      }
    },

    /**
     * 清除区域缓存
     * @param rootCode 根区域编码，不传则清除所有缓存
     */
    clearAreaCache(rootCode?: string) {
      if (rootCode) {
        const cacheKey = rootCode || 'all';
        delete this.areaCache[cacheKey];
        delete this.isRequesting[cacheKey];
      } else {
        this.areaCache = {};
        this.isRequesting = {};
      }
    },
  },
});
