import { requestClient } from '#/api/request';

/**
 * OSS V2 配置管理 API
 */

export namespace OssV2ConfigApiModel {
  /**
   * 配置响应 VO（从后端获取的完整配置）
   */
  export interface OssV2ConfigVO {
    // ==================== 基础配置 ====================
    /** 存储类型：local=本地文件系统, minio=MinIO, ali_oss=阿里云, tx_oss=腾讯云, aws_s3=AWS S3 */
    storageType?: string;
    /** 存储桶名称（全局默认） */
    bucketName?: string;
    /** 默认访问级别：PUBLIC=公开, PRIVATE=私有 */
    defaultAccessLevel?: string;
    /** 单文件最大大小（MB） */
    maxFileSize?: number;
    /** 批量上传最大数量 */
    maxUploadCount?: number;
    /** 允许的文件类型列表（字符串或数组格式） */
    allowedTypes?: string | string[];
    /** 访问令牌过期时间（分钟） */
    tokenExpireMinutes?: number;
    /** 访问令牌最大访问次数（用完即焚） */
    tokenMaxAccessCount?: number;

    // ==================== 公开访问安全配置 ====================
    /** 启用IP限流：限制单个IP地址的访问频率，防止恶意刷流量 */
    publicAccessEnableRateLimit?: boolean;
    /** 限流时间窗口（秒）：在此时间窗口内限制访问次数 */
    publicAccessRateLimitWindowSeconds?: number;
    /** 时间窗口内最大请求次数：超过此次数将返回429错误 */
    publicAccessRateLimitMaxRequests?: number;
    /** 启用Referer防盗链检查：只允许指定域名访问公开文件 */
    publicAccessEnableRefererCheck?: boolean;
    /** 允许的Referer域名列表：逗号分隔，如 "localhost,127.0.0.1,example.com" */
    publicAccessAllowedRefererDomains?: string;
    /** 启用访问日志记录：记录公开文件的访问日志到数据库 */
    publicAccessEnableAccessLog?: boolean;
    /** 访问日志采样率（0.01-1.0）：0.1表示记录10%的日志，减少数据库写入压力 */
    publicAccessAccessLogSampleRate?: number;
    /** 异步记录访问日志：异步写入日志，不阻塞文件访问响应，提高性能 */
    publicAccessAsyncLog?: boolean;

    // ==================== 本地存储配置 ====================
    localConfig?: {
      /** 基础存储路径：如 D:/angryant/uploadPath/ossV2 */
      basePath?: string;
      /** 公开访问URL前缀：如 http://localhost:8080/ossV2/public */
      publicUrlPrefix?: string;
      /** 分片上传临时路径：用于存储大文件分片上传的临时文件 */
      tempPath?: string;
      /** 分片阈值（MB）：文件大于此值时使用分片上传，提高上传成功率和断点续传能力 */
      chunkThreshold?: number;
    };

    // ==================== MinIO 配置 ====================
    minioConfig?: {
      /** MinIO服务端点：如 http://localhost:9000 */
      endpoint?: string;
      /** MinIO访问密钥ID */
      accessKey?: string;
      /** MinIO访问密钥Secret */
      secretKey?: string;
      /** 是否使用路径样式访问（true为路径样式，false为虚拟主机样式） */
      pathStyleAccess?: boolean;
      /** 存储桶名称（留空使用全局配置） */
      bucketName?: string;
    };

    // ==================== 阿里云 OSS 配置 ====================
    aliyunConfig?: {
      /** 阿里云OSS端点：如 oss-cn-hangzhou.aliyuncs.com */
      endpoint?: string;
      /** 阿里云AccessKey ID */
      accessKeyId?: string;
      /** 阿里云AccessKey Secret */
      accessKeySecret?: string;
      /** 存储桶名称（留空使用全局配置） */
      bucketName?: string;
      /** 是否使用CDN加速 */
      useCdn?: boolean;
      /** CDN域名（useCdn=true时生效） */
      cdnDomain?: string;
    };

    // ==================== 腾讯云 COS 配置 ====================
    tencentConfig?: {
      /** 腾讯云COS区域：如 ap-guangzhou */
      region?: string;
      /** 腾讯云Secret ID */
      secretId?: string;
      /** 腾讯云Secret Key */
      secretKey?: string;
      /** 存储桶名称（留空使用全局配置） */
      bucketName?: string;
    };

    // ==================== AWS S3 配置 ====================
    awsConfig?: {
      /** AWS S3区域：如 us-east-1 */
      region?: string;
      /** AWS Access Key ID */
      accessKeyId?: string;
      /** AWS Secret Access Key */
      secretKey?: string;
      /** 存储桶名称（留空使用全局配置） */
      bucketName?: string;
    };
  }

  /**
   * 更新基础配置请求参数
   */
  export interface UpdateBaseConfig {
    /** 存储类型 */
    storageType?: string;
    /** 存储桶名称 */
    bucketName?: string;
    /** 默认访问级别 */
    defaultAccessLevel?: string;
    /** 单文件最大大小（MB）- 字符串格式 */
    maxFileSize?: string;
    /** 批量上传最大数量 - 字符串格式 */
    maxUploadCount?: string;
    /** 允许的文件类型（逗号分隔的字符串） */
    allowedTypes?: string;
    /** Token过期时间（分钟）- 字符串格式 */
    tokenExpireMinutes?: string;
    /** Token最大访问次数 - 字符串格式 */
    tokenMaxAccessCount?: string;

    // ==================== 公开访问安全配置 ====================
    /** 启用IP限流 - 字符串格式 */
    publicAccessEnableRateLimit?: string;
    /** 限流时间窗口（秒）- 字符串格式 */
    publicAccessRateLimitWindowSeconds?: string;
    /** 时间窗口内最大请求次数 - 字符串格式 */
    publicAccessRateLimitMaxRequests?: string;
    /** 启用Referer防盗链检查 - 字符串格式 */
    publicAccessEnableRefererCheck?: string;
    /** 允许的Referer域名列表（逗号分隔） */
    publicAccessAllowedRefererDomains?: string;
    /** 启用访问日志 - 字符串格式 */
    publicAccessEnableAccessLog?: string;
    /** 访问日志采样率 - 字符串格式 */
    publicAccessAccessLogSampleRate?: string;
    /** 异步记录日志 - 字符串格式 */
    publicAccessAsyncLog?: string;
  }

  /**
   * 更新本地存储配置请求参数
   */
  export interface UpdateLocalConfig {
    /** 基础存储路径 */
    basePath?: string;
    /** 公开访问URL前缀 */
    publicUrlPrefix?: string;
    /** 分片上传临时路径 */
    tempPath?: string;
    /** 分片阈值（MB）- 字符串格式 */
    chunkThreshold?: string;
  }

  /**
   * 更新MinIO配置请求参数
   */
  export interface UpdateMinioConfig {
    /** MinIO服务端点 */
    endpoint?: string;
    /** 访问密钥ID */
    accessKey?: string;
    /** 访问密钥Secret */
    secretKey?: string;
    /** 路径样式访问 - 字符串格式 */
    pathStyleAccess?: string;
    /** 存储桶名称 */
    bucketName?: string;
  }

  /**
   * 更新阿里云OSS配置请求参数
   */
  export interface UpdateAliyunConfig {
    /** 阿里云OSS端点 */
    endpoint?: string;
    /** AccessKey ID */
    accessKeyId?: string;
    /** AccessKey Secret */
    accessKeySecret?: string;
    /** 存储桶名称 */
    bucketName?: string;
    /** 使用CDN - 字符串格式 */
    useCdn?: string;
    /** CDN域名 */
    cdnDomain?: string;
  }

  /**
   * 更新腾讯云COS配置请求参数
   */
  export interface UpdateTencentConfig {
    /** 腾讯云COS区域 */
    region?: string;
    /** Secret ID */
    secretId?: string;
    /** Secret Key */
    secretKey?: string;
    /** 存储桶名称 */
    bucketName?: string;
  }

  /**
   * 更新AWS S3配置请求参数
   */
  export interface UpdateAwsConfig {
    /** AWS S3区域 */
    region?: string;
    /** Access Key ID */
    accessKeyId?: string;
    /** Secret Access Key */
    secretKey?: string;
    /** 存储桶名称 */
    bucketName?: string;
  }
}

// ==================== API 方法 ====================

/**
 * 获取所有配置
 * @returns 完整的OSS V2配置信息（包含基础配置、安全配置、各存储类型配置）
 */
export const getAllConfig = () => {
  return requestClient.get<OssV2ConfigApiModel.OssV2ConfigVO>('/system/ossV2/config/getAll');
};

/**
 * 更新基础配置
 * @param data 基础配置参数（包含存储类型、访问级别、上传限制、安全配置等）
 */
export const updateBaseConfig = (data: OssV2ConfigApiModel.UpdateBaseConfig) => {
  return requestClient.put('/system/ossV2/config/update/base', data);
};

/**
 * 更新本地存储配置
 * @param data 本地存储配置参数（基础路径、URL前缀、分片配置等）
 */
export const updateLocalConfig = (data: OssV2ConfigApiModel.UpdateLocalConfig) => {
  return requestClient.put('/system/ossV2/config/update/local', data);
};

/**
 * 更新MinIO配置
 * @param data MinIO配置参数（端点、访问密钥等）
 */
export const updateMinioConfig = (data: OssV2ConfigApiModel.UpdateMinioConfig) => {
  return requestClient.put('/system/ossV2/config/update/minio', data);
};

/**
 * 更新阿里云OSS配置
 * @param data 阿里云OSS配置参数（端点、访问密钥、CDN配置等）
 */
export const updateAliyunConfig = (data: OssV2ConfigApiModel.UpdateAliyunConfig) => {
  return requestClient.put('/system/ossV2/config/update/aliyun', data);
};

/**
 * 更新腾讯云COS配置
 * @param data 腾讯云COS配置参数（区域、访问密钥等）
 */
export const updateTencentConfig = (data: OssV2ConfigApiModel.UpdateTencentConfig) => {
  return requestClient.put('/system/ossV2/config/update/tencent', data);
};

/**
 * 更新AWS S3配置
 * @param data AWS S3配置参数（区域、访问密钥等）
 */
export const updateAwsConfig = (data: OssV2ConfigApiModel.UpdateAwsConfig) => {
  return requestClient.put('/system/ossV2/config/update/aws', data);
};

/**
 * 测试存储连接
 * @returns 连接测试结果（成功或失败）
 */
export const testConnection = () => {
  return requestClient.post('/system/ossV2/config/testConnection');
};

/**
 * 重置配置为默认值
 * @returns 重置结果
 */
export const resetConfig = () => {
  return requestClient.post('/system/ossV2/config/reset');
};

/**
 * 刷新配置缓存
 * @returns 刷新结果
 */
export const refreshCache = () => {
  return requestClient.post('/system/ossV2/config/refreshCache');
};