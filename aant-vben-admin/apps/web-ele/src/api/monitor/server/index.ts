import { requestClient } from '#/api/request';
import type { PageResult } from '#/api/commonModel';

export namespace ServerMonitorApiModel {
  /** CPU信息 */
  export type Cpu = {
    /** 核心数 */
    cpuNum: number;
    /** CPU总的使用率 */
    total: number;
    /** CPU系统使用率 */
    sys: number;
    /** CPU用户使用率 */
    used: number;
    /** CPU当前等待率 */
    wait: number;
    /** CPU当前空闲率 */
    free: number;
  };

  /** 内存信息 */
  export type Mem = {
    /** 内存总量 */
    total: number;
    /** 已用内存 */
    used: number;
    /** 剩余内存 */
    free: number;
    /** 使用率 */
    usage: number;
  };

  /** JVM信息 */
  export type Jvm = {
    /** 当前JVM占用的内存总数(M) */
    total: number;
    /** JVM最大可用内存总数(M) */
    max: number;
    /** JVM空闲内存(M) */
    free: number;
    /** 已用内存 */
    used: number;
    /** 使用率 */
    usage: number;
    /** JDK名称 */
    name: string;
    /** JDK版本 */
    version: string;
    /** JDK路径 */
    home: string;
    /** 启动时间 */
    startTime: string;
    /** 运行时间 */
    runTime: string;
  };

  /** 系统信息 */
  export type Sys = {
    /** 服务器名称 */
    computerName: string;
    /** 服务器IP */
    computerIp: string;
    /** 项目路径 */
    userDir: string;
    /** 操作系统 */
    osName: string;
    /** 系统架构 */
    osArch: string;
  };

  /** 磁盘信息 */
  export type SysFile = {
    /** 盘符路径 */
    dirName: string;
    /** 盘符类型 */
    sysTypeName: string;
    /** 文件类型 */
    typeName: string;
    /** 总大小 */
    total: string;
    /** 剩余大小 */
    free: string;
    /** 已用大小 */
    used: string;
    /** 使用率 */
    usage: number;
  };

  /** 服务器信息 */
  export type Server = {
    /** CPU相关信息 */
    cpu: Cpu;
    /** 内存相关信息 */
    mem: Mem;
    /** JVM相关信息 */
    jvm: Jvm;
    /** 服务器相关信息 */
    sys: Sys;
    /** 磁盘相关信息 */
    sysFiles: SysFile[];
  };

  // 创建服务器信息初始值的工厂函数
  export function createServer(): Server {
    return {
      cpu: {
        cpuNum: 0,
        total: 0,
        sys: 0,
        used: 0,
        wait: 0,
        free: 0
      },
      mem: {
        total: 0,
        used: 0,
        free: 0,
        usage: 0
      },
      jvm: {
        total: 0,
        max: 0,
        free: 0,
        used: 0,
        usage: 0,
        name: '',
        version: '',
        home: '',
        startTime: '',
        runTime: ''
      },
      sys: {
        computerName: '',
        computerIp: '',
        userDir: '',
        osName: '',
        osArch: ''
      },
      sysFiles: []
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询服务器信息
 * @returns 服务器信息
 */
export const getServer = () => {
  return requestClient.get<ServerMonitorApiModel.Server>('/monitor/server');
};