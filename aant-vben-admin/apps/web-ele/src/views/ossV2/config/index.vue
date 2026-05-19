<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>OSS V2 配置管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleSaveAll" :loading="saving">
              保存所有设置
            </el-button>
            <el-button :icon="Refresh" @click="handleRefresh" :loading="loading">
              刷新
            </el-button>
<!--            <el-button @click="handleReset" :icon="RefreshLeft">
              恢复默认
            </el-button> -->
            <el-button @click="handleRefreshCache" :icon="Refresh">
              刷新缓存
            </el-button>
          </div>
        </div>
      </template>

      <!-- 基础设置 -->
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 基础配置 -->
        <el-tab-pane label="基础配置" name="base">
          <el-form :model="config" label-width="180px" :disabled="loading">
            <el-row :gutter="20">
              <el-col :span="24">
                  <el-form-item label="存储类型">
                    <el-radio-group v-model="config.storageType" @change="handleStorageTypeChange">
                      <el-radio-button value="local">本地文件系统</el-radio-button>
                      <el-radio-button value="minio">MinIO</el-radio-button>
                      <el-radio-button value="ali_oss">阿里云 OSS</el-radio-button>
                      <el-radio-button value="tx_oss">腾讯云 COS</el-radio-button>
                      <el-radio-button value="aws_s3">AWS S3</el-radio-button>
                    </el-radio-group>
                  </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                  <el-form-item label="默认访问级别">
                    <el-radio-group v-model="config.defaultAccessLevel">
                      <el-radio value="PUBLIC">公开</el-radio>
                      <el-radio value="PRIVATE">私有</el-radio>
                    </el-radio-group>
                  </el-form-item>
              </el-col>
			  <el-col :span="12">
			      <el-form-item label="存储桶名称">
			        <el-input v-model="config.bucketName" placeholder="angryant-oss-v2" clearable />
			      </el-form-item>
			  </el-col>
            </el-row>

            <el-divider>上传限制</el-divider>

            <el-row :gutter="20">
              <el-col :span="12">
                  <el-form-item label="单文件最大(MB)">
                    <el-input-number v-model="config.maxFileSize" :min="1" :max="2048" controls-position="right" style="width: 100%" />
                  </el-form-item>
              </el-col>

              <el-col :span="12">
                  <el-form-item label="批量上传数量">
                    <el-input-number v-model="config.maxUploadCount" :min="1" :max="50" style="width: 100%" />
                  </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                  <el-form-item label="Token过期时间(分钟)">
                    <el-input-number v-model="config.tokenExpireMinutes" :min="1" :max="1440" controls-position="right" style="width: 100%" />
                  </el-form-item>
              </el-col>

              <el-col :span="12">
                  <el-form-item label="Token最大访问次数">
                    <el-input-number v-model="config.tokenMaxAccessCount" :min="1" :max="100" controls-position="right" style="width: 100%" />
                  </el-form-item>
              </el-col>
            </el-row>

            <!-- 第1行：允许的文件类型 + 输入框 -->
            <el-row :gutter="10">
              <el-col :span="24">
                <el-form-item label="允许的文件类型">
                  <el-input
                    v-model="newExtension"
                    placeholder="输入扩展名（如：svg、ico、heic），按回车快速添加"
                    clearable
                    style="width: 100%;"
                    @keyup.enter="addExtension"
                    :maxlength="20"
                  >
                    <template #append>
                      <el-button @click="addExtension" type="primary">
                        添加
                      </el-button>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 第2行：提示信息 + 数量统计 -->
            <el-row :gutter="10">
              <el-col :span="24">
                <el-form-item label-width="180px">
                  <div class="info-and-count">
                    <el-text type="info" size="small">
                      ℹ️ 支持字母、数字、下划线、中划线，长度 1-20 个字符
                    </el-text>
                    <el-divider direction="vertical" style="margin: 0 12px;" />
                    <el-text type="primary" size="small">
                      已选择 {{ config.allowedTypes.length }} 种文件类型
                    </el-text>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 第3行：已选择的文件类型标签 -->
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label-width="180px">
                  <div v-if="config.allowedTypes.length > 0" class="file-types-wrapper">
                    <el-tag
							  v-for="type in config.allowedTypes"
							  :key="type"
							  closable
							  @close="removeExtension(type)"
							  class="file-type-tag"
                    >
                      {{ type }}
                    </el-tag>
                  </div>
                  <div v-else class="no-types-hint">
                    <el-text type="info">暂未选择文件类型，请使用上方输入框添加或使用下方快捷预设</el-text>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 第4行：快捷预设按钮 -->
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label-width="180px">
                  <div class="preset-buttons">
                    <el-button-group size="default">
                      <el-button @click="addPreset('image')">
                        📷 常用图片
                      </el-button>
                      <el-button @click="addPreset('document')">
                        📄 常用文档
                      </el-button>
                      <el-button @click="addPreset('video')">
                        🎬 常用视频
                      </el-button>
                      <el-button @click="addPreset('audio')">
                        🎵 常用音频
                      </el-button>
                      <el-button @click="addPreset('archive')">
                        📦 常用压缩包
                      </el-button>
                      <el-button @click="addPreset('all')">
                        🌐 全部类型
                      </el-button>
                      <el-button @click="clearAllExtensions" type="danger" plain>
                        🗑️ 清空全部
                      </el-button>
                    </el-button-group>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-divider>公开访问安全配置</el-divider>

            <el-row :gutter="20">
              <!-- IP限流开关 -->
              <el-col :span="12">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>启用IP限流</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>🛡️ 作用：</b>限制单个 IP 地址的访问频率，防止恶意刷流量</div>
                            <div><b>⚙️ 配置：</b>启用后可设置时间窗口和最大请求次数</div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 建议：生产环境建议启用，开发环境可关闭
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-switch v-model="config.publicAccessEnableRateLimit" />
                </el-form-item>
              </el-col>

              <!-- 限流时间窗口（条件显示） -->
              <el-col :span="12" v-if="config.publicAccessEnableRateLimit">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>限流时间窗口(秒)</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>⏱️ 含义：</b>限流统计的时间范围</div>
                            <div><b>📊 示例：</b>60 秒 = 每分钟重置计数</div>
                            <div><b>🔢 建议：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 开发环境：60-120 秒</div>
                              <div>• 生产环境：60 秒</div>
                            </div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 范围：10-3600 秒
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-input-number v-model="config.publicAccessRateLimitWindowSeconds" :min="10" :max="3600" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20" v-if="config.publicAccessEnableRateLimit">
              <!-- 最大请求次数 -->
              <el-col :span="12">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>最大请求次数</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>📈 含义：</b>在时间窗口内允许的最大访问次数</div>
                            <div><b>⚠️ 超限后：</b>返回 429 Too Many Requests</div>
                            <div><b>🔢 建议：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 开发环境：100-1000 次</div>
                              <div>• 生产环境：10-100 次</div>
                            </div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 范围：1-10000 次
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <!-- 修改点1：将固定宽度200px改为100%，与限流时间窗口的宽度策略保持一致 -->
                  <el-input-number v-model="config.publicAccessRateLimitMaxRequests" :min="1" :max="10000" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-divider></el-divider>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>启用Referer检查</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>🔒 作用：</b>防盗链检查，只允许指定域名访问资源</div>
                            <div><b>⚙️ 规则：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 白名单域名：允许访问</div>
                              <div>• 无 Referer：允许访问（隐私模式）</div>
                              <div>• 内网 IP：自动放行</div>
                            </div>
                            <div><b>🌐 示例：</b>localhost,127.0.0.1,example.com</div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 生产环境强烈建议启用
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-switch v-model="config.publicAccessEnableRefererCheck" />
                </el-form-item>
              </el-col>
              <el-col :span="12" v-if="config.publicAccessEnableRefererCheck">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>允许的域名</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>📝 格式：</b>逗号分隔的域名列表</div>
                            <div><b>✅ 示例：</b></div>
                            <!-- 修改点2：为示例div添加 color: #333，使文字在浅灰色背景上清晰可见 -->
                            <div style="padding-left: 20px; font-family: monospace; background: #f5f7fa; padding: 8px; border-radius: 4px; color: #333;">
                              localhost,127.0.0.1,example.com,yourdomain.com
                            </div>
                            <div><b>⚠️ 注意：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 不需要加协议头（http://）</div>
                              <div>• 子域名需单独添加（如 a.example.com）</div>
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-input v-model="config.publicAccessAllowedRefererDomains" placeholder="localhost,127.0.0.1" clearable />
                </el-form-item>
              </el-col>
            </el-row>

            <el-divider></el-divider>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>启用访问日志</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>📝 作用：</b>记录公开文件的访问日志到数据库</div>
                            <div><b>📊 记录内容：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 访问时间、IP地址、User-Agent</div>
                              <div>• 访问结果（成功/拒绝）</div>
                            </div>
                            <div><b>⚠️ 注意：</b>启用后会增加数据库写入压力</div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 建议生产环境启用，通过采样率控制写入量
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-switch v-model="config.publicAccessEnableAccessLog" />
                </el-form-item>
              </el-col>
              <el-col :span="12" v-if="config.publicAccessEnableAccessLog">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>日志采样率</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>🎲 含义：</b>只记录部分日志，减少数据库压力</div>
                            <div><b>📊 示例：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 0.1 = 记录 10% 的访问</div>
                              <div>• 0.01 = 记录 1% 的访问</div>
                              <div>• 1.0 = 记录 100% 的访问</div>
                            </div>
                            <div><b>💡 建议：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 高流量：0.01-0.05</div>
                              <div>• 中流量：0.1-0.2</div>
                              <div>• 低流量：0.5-1.0</div>
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-input-number v-model="config.publicAccessAccessLogSampleRate" :min="0.01" :max="1" :step="0.01" :precision="2" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20" v-if="config.publicAccessEnableAccessLog">
              <el-col :span="12">
                <el-form-item>
                  <template #label>
                    <div style="display: flex; align-items: center">
                      <span>异步记录日志</span>
                      <el-tooltip placement="top" :show-after="200">
                        <template #content>
                          <div style="max-width: 400px; line-height: 1.8">
                            <div><b>⚡ 作用：</b>异步写入日志，不阻塞文件访问响应</div>
                            <div><b>✅ 优势：</b></div>
                            <div style="padding-left: 20px">
                              <div>• 文件访问响应更快</div>
                              <div>• 不影响用户体验</div>
                            </div>
                            <div><b>❌ 风险：</b>如果服务异常关闭，可能丢失部分日志</div>
                            <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                              💡 建议生产环境启用
                            </div>
                          </div>
                        </template>
                        <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                          <QuestionFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                  </template>
                  <el-switch v-model="config.publicAccessAsyncLog" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-tab-pane>

        <!-- 本地存储 -->
        <el-tab-pane label="本地存储" name="local">
          <el-form :model="config.localConfig" label-width="180px" :disabled="loading">
            <el-form-item label="基础路径">
              <el-input v-model="config.localConfig.basePath" placeholder="D:/angryant/uploadPath/ossV2" clearable />
            </el-form-item>
            <el-form-item label="访问URL前缀">
              <el-input v-model="config.localConfig.publicUrlPrefix" placeholder="http://localhost:8080/ossV2/public" clearable />
            </el-form-item>
            <el-form-item label="分片临时路径">
              <el-input v-model="config.localConfig.tempPath" placeholder="D:/angryant/uploadPath/temp/oss_v2_uploads" clearable />
            </el-form-item>
            <el-form-item label="分片阈值(MB)">
              <el-input-number v-model="config.localConfig.chunkThreshold" :min="1" :max="1000" controls-position="right" style="width: 100%" />
              <el-text type="info" size="small">文件大于此值时将使用分片上传，提高上传成功率和断点续传能力</el-text>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveLocal">保存本地存储配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- MinIO -->
        <el-tab-pane label="MinIO" name="minio">
          <el-form :model="config.minioConfig" label-width="180px" :disabled="loading">
            <el-form-item label="服务端点">
              <el-input v-model="config.minioConfig.endpoint" placeholder="http://localhost:9000" clearable />
            </el-form-item>
            <el-form-item label="Access Key">
              <el-input v-model="config.minioConfig.accessKey" clearable />
            </el-form-item>
            <el-form-item label="Secret Key">
              <el-input v-model="config.minioConfig.secretKey" type="password" show-password clearable />
            </el-form-item>
            <el-form-item label="路径样式访问">
              <el-switch v-model="config.minioConfig.pathStyleAccess" />
            </el-form-item>
            <el-form-item label="Bucket名称(覆盖全局)">
              <el-input v-model="config.minioConfig.bucketName" placeholder="留空使用全局配置" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveMinio">保存MinIO配置</el-button>
              <el-button @click="handleTestConnection" class="ml-2">测试连接</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 阿里云 -->
        <el-tab-pane label="阿里云" name="aliyun">
          <el-form :model="config.aliyunConfig" label-width="180px" :disabled="loading">
            <el-form-item label="Endpoint">
              <el-input v-model="config.aliyunConfig.endpoint" placeholder="oss-cn-hangzhou.aliyuncs.com" clearable />
            </el-form-item>
            <el-form-item label="AccessKey ID">
              <el-input v-model="config.aliyunConfig.accessKeyId" clearable />
            </el-form-item>
            <el-form-item label="AccessKey Secret">
              <el-input v-model="config.aliyunConfig.accessKeySecret" type="password" show-password clearable />
            </el-form-item>
            <el-form-item label="Bucket名称(覆盖全局)">
              <el-input v-model="config.aliyunConfig.bucketName" placeholder="留空使用全局配置" clearable />
            </el-form-item>
            <el-form-item label="使用CDN加速">
              <el-switch v-model="config.aliyunConfig.useCdn" />
            </el-form-item>
            <el-form-item label="CDN域名" v-if="config.aliyunConfig.useCdn">
              <el-input v-model="config.aliyunConfig.cdnDomain" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveAliyun">保存阿里云配置</el-button>
              <el-button @click="handleTestConnection" class="ml-2">测试连接</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 腾讯云 -->
        <el-tab-pane label="腾讯云" name="tencent">
          <el-form :model="config.tencentConfig" label-width="180px" :disabled="loading">
            <el-form-item label="区域">
              <el-input v-model="config.tencentConfig.region" placeholder="ap-guangzhou" clearable />
            </el-form-item>
            <el-form-item label="Secret ID">
              <el-input v-model="config.tencentConfig.secretId" clearable />
            </el-form-item>
            <el-form-item label="Secret Key">
              <el-input v-model="config.tencentConfig.secretKey" type="password" show-password clearable />
            </el-form-item>
            <el-form-item label="Bucket名称(覆盖全局)">
              <el-input v-model="config.tencentConfig.bucketName" placeholder="留空使用全局配置" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveTencent">保存腾讯云配置</el-button>
              <el-button @click="handleTestConnection" class="ml-2">测试连接</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- AWS S3 -->
        <el-tab-pane label="AWS S3" name="aws">
          <el-form :model="config.awsConfig" label-width="180px" :disabled="loading">
            <el-form-item label="Region">
              <el-input v-model="config.awsConfig.region" placeholder="us-east-1" clearable />
            </el-form-item>
            <el-form-item label="Access Key ID">
              <el-input v-model="config.awsConfig.accessKeyId" clearable />
            </el-form-item>
            <el-form-item label="Secret Key">
              <el-input v-model="config.awsConfig.secretKey" type="password" show-password clearable />
            </el-form-item>
            <el-form-item label="Bucket名称(覆盖全局)">
              <el-input v-model="config.awsConfig.bucketName" placeholder="留空使用全局配置" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveAws">保存AWS S3配置</el-button>
              <el-button @click="handleTestConnection" class="ml-2">测试连接</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Refresh, RefreshLeft, Delete, QuestionFilled } from '@element-plus/icons-vue';
import {
  Page,
  useVbenDrawer
} from '@vben/common-ui';

import * as OssV2ConfigApi from '#/api/ossV2/config';
import type { OssV2ConfigApiModel } from '#/api/ossV2/config';

const config = reactive<OssV2ConfigApiModel.OssV2ConfigVO>({
  storageType: 'local',
  bucketName: 'angryant-oss-v2',
  defaultAccessLevel: 'PRIVATE',
  maxFileSize: 100,
  maxUploadCount: 5,
  allowedTypes: [],
  tokenExpireMinutes: 30,
  tokenMaxAccessCount: 1,

  // 公开访问安全配置
  publicAccessEnableRateLimit: true,
  publicAccessRateLimitWindowSeconds: 60,
  publicAccessRateLimitMaxRequests: 100,
  publicAccessEnableRefererCheck: true,
  publicAccessAllowedRefererDomains: 'localhost,127.0.0.1',
  publicAccessEnableAccessLog: true,
  publicAccessAccessLogSampleRate: 0.1,
  publicAccessAsyncLog: true,

  localConfig: {
    basePath: '',
    publicUrlPrefix: '',
    tempPath: '',
    chunkThreshold: 20
  },

  minioConfig: {
    endpoint: '',
    accessKey: '',
    secretKey: '',
    pathStyleAccess: true,
    bucketName: ''
  },

  aliyunConfig: {
    endpoint: '',
    accessKeyId: '',
    accessKeySecret: '',
    bucketName: '',
    useCdn: false,
    cdnDomain: ''
  },

  tencentConfig: {
    region: '',
    secretId: '',
    secretKey: '',
    bucketName: ''
  },

  awsConfig: {
    region: '',
    accessKeyId: '',
    secretKey: '',
    bucketName: ''
  }
});

const loading = ref(false);
const saving = ref(false);
const activeTab = ref('base');
const newExtension = ref('');

// 文件类型预设
const FILE_TYPE_PRESETS = {
  image: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'],
  document: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt'],
  video: ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm'],
  audio: ['mp3', 'wav', 'flac', 'aac'],
  archive: ['zip', 'rar', '7z', 'tar', 'gz'],
  all: [] // 动态计算
};

// 计算全部类型
FILE_TYPE_PRESETS.all = [
  ...FILE_TYPE_PRESETS.image,
  ...FILE_TYPE_PRESETS.document,
  ...FILE_TYPE_PRESETS.video,
  ...FILE_TYPE_PRESETS.audio,
  ...FILE_TYPE_PRESETS.archive
];

const loadConfig = async () => {
  loading.value = true;
  try {
    const response = await OssV2ConfigApi.getAllConfig();
    if (response.data) {
      // 处理 allowedTypes
      let allowedTypes = response.data.allowedTypes;

      if (allowedTypes) {
        // 如果是字符串，转为数组
        if (typeof allowedTypes === 'string') {
          // 分割、去除空格、过滤空值
          allowedTypes = allowedTypes
            .split(',')
            .map(t => t.trim())
            .filter(t => t.length > 0);
        }

        // 确保是数组
        if (Array.isArray(allowedTypes) && allowedTypes.length > 0) {
          // 使用扩展运算符创建新数组，确保响应式更新
          config.allowedTypes = [...allowedTypes];
        } else {
          config.allowedTypes = [];
        }
      } else {
        // 后端没有返回 allowedTypes 或返回 null
        config.allowedTypes = [];
      }

      // 处理 publicAccessAllowedRefererDomains（确保是字符串）
      let allowedDomains = response.data.publicAccessAllowedRefererDomains;
      if (allowedDomains) {
        // 如果是数组，转为逗号分隔的字符串
        if (Array.isArray(allowedDomains)) {
          allowedDomains = allowedDomains.join(',');
        }
        config.publicAccessAllowedRefererDomains = allowedDomains;
      }

      // 合并其他配置（排除 allowedTypes 和 publicAccessAllowedRefererDomains，避免覆盖已处理的值）
      const { allowedTypes: _, publicAccessAllowedRefererDomains: __, ...otherData } = response.data;
      Object.assign(config, otherData);
    }
  } catch (error) {
    ElMessage.error('加载配置失败');
  } finally {
    loading.value = false;
  }
};

const handleSaveLocal = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateLocalConfig({
      basePath: config.localConfig.basePath,
      publicUrlPrefix: config.localConfig.publicUrlPrefix,
      tempPath: config.localConfig.tempPath,
      chunkThreshold: String(config.localConfig.chunkThreshold)
    });
    ElMessage.success('本地存储配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleSaveMinio = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateMinioConfig(config.minioConfig);
    ElMessage.success('MinIO配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleSaveAliyun = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateAliyunConfig(config.aliyunConfig);
    ElMessage.success('阿里云配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleSaveTencent = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateTencentConfig(config.tencentConfig);
    ElMessage.success('腾讯云配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleSaveAws = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateAwsConfig(config.awsConfig);
    ElMessage.success('AWS S3配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleSaveAll = async () => {
  saving.value = true;
  try {
    await OssV2ConfigApi.updateBaseConfig({
      storageType: config.storageType,
      bucketName: config.bucketName,
      defaultAccessLevel: config.defaultAccessLevel,
      maxFileSize: String(config.maxFileSize),
      maxUploadCount: String(config.maxUploadCount),
      tokenExpireMinutes: String(config.tokenExpireMinutes),
      tokenMaxAccessCount: String(config.tokenMaxAccessCount),
      allowedTypes: (config.allowedTypes || []).join(','),
      // 公开访问安全配置
      publicAccessEnableRateLimit: String(config.publicAccessEnableRateLimit),
      publicAccessRateLimitWindowSeconds: String(config.publicAccessRateLimitWindowSeconds),
      publicAccessRateLimitMaxRequests: String(config.publicAccessRateLimitMaxRequests),
      publicAccessEnableRefererCheck: String(config.publicAccessEnableRefererCheck),
      publicAccessAllowedRefererDomains: Array.isArray(config.publicAccessAllowedRefererDomains)
        ? config.publicAccessAllowedRefererDomains.join(',')
        : String(config.publicAccessAllowedRefererDomains || 'localhost,127.0.0.1'),
      publicAccessEnableAccessLog: String(config.publicAccessEnableAccessLog),
      publicAccessAccessLogSampleRate: String(config.publicAccessAccessLogSampleRate),
      publicAccessAsyncLog: String(config.publicAccessAsyncLog)
    });
    ElMessage.success('配置保存成功');
  } catch (error) {
    ElMessage.error('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleTestConnection = async () => {
  try {
    await OssV2ConfigApi.testConnection();
    ElMessage.success('连接测试成功');
  } catch (error) {
    ElMessage.error('连接测试失败');
  }
};

const handleReset = async () => {
  try {
    await OssV2ConfigApi.resetConfig();
    await loadConfig();
    ElMessage.success('配置已重置');
  } catch (error) {
    ElMessage.error('重置失败');
  }
};

const handleRefreshCache = async () => {
  try {
    await OssV2ConfigApi.refreshCache();
    ElMessage.success('缓存已刷新');
  } catch (error) {
    ElMessage.error('刷新失败');
  }
};

const handleRefresh = () => {
  loadConfig();
};

const handleStorageTypeChange = () => {
  ElMessage.info('存储类型已更改，请保存配置后生效');
};

/**
 * 验证扩展名格式
 */
const validateExtension = (ext: string): { valid: boolean; message?: string } => {
  const trimmed = ext.trim();

  // 检查是否为空
  if (!trimmed) {
    return { valid: false, message: '请输入扩展名' };
  }

  // 检查长度
  if (trimmed.length > 20) {
    return { valid: false, message: '扩展名长度不能超过 20 个字符' };
  }

  // 检查格式（只允许字母、数字、下划线、中划线）
  const validPattern = /^[a-zA-Z0-9_-]+$/;
  if (!validPattern.test(trimmed)) {
    return { valid: false, message: '扩展名只能包含字母、数字、下划线(_)、中划线(-)' };
  }

  return { valid: true };
};

/**
 * 添加新扩展名
 */
const addExtension = () => {
  const trimmed = newExtension.value.trim();
  if (!trimmed) {
    ElMessage.warning('请输入扩展名');
    return;
  }

  // 验证格式
  const validation = validateExtension(trimmed);
  if (!validation.valid) {
    ElMessage.error(validation.message);
    return;
  }

  // 转为小写
  const ext = trimmed.toLowerCase();

  // 检查重复
  if (config.allowedTypes.includes(ext)) {
    ElMessage.warning(`扩展名 "${ext}" 已存在`);
    newExtension.value = '';
    return;
  }

  // 添加到列表
  config.allowedTypes.push(ext);
  newExtension.value = '';
  ElMessage.success(`已添加扩展名: ${ext}`);
};

/**
 * 删除扩展名
 */
const removeExtension = (ext: string) => {
  const index = config.allowedTypes.indexOf(ext);
  if (index > -1) {
    config.allowedTypes.splice(index, 1);
  }
};

/**
 * 清空所有扩展名
 */
const clearAllExtensions = () => {
  if (config.allowedTypes.length === 0) {
    ElMessage.info('当前没有选择任何文件类型');
    return;
  }

  ElMessageBox.confirm(
    '确定要清空所有文件类型吗？',
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(() => {
      config.allowedTypes = [];
      ElMessage.success('已清空所有文件类型');
    })
    .catch(() => {
      // 用户取消
    });
};

/**
 * 添加预设类型
 */
const addPreset = (type: 'image' | 'document' | 'video' | 'audio' | 'archive' | 'all') => {
  const typesToAdd = FILE_TYPE_PRESETS[type];
  let addedCount = 0;

  typesToAdd.forEach(ext => {
    if (!config.allowedTypes.includes(ext)) {
      config.allowedTypes.push(ext);
      addedCount++;
    }
  });

  if (addedCount > 0) {
    ElMessage.success(`已添加 ${addedCount} 种文件类型`);
  } else {
    ElMessage.info('所有预设类型都已存在');
  }
};

onMounted(() => {
  loadConfig();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 提示信息和数量统计 */
.info-and-count {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 文件类型标签容器 */
.file-types-wrapper {
  min-height: 50px;
  padding: 12px 16px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  background-color: #fafafa;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  transition: all 0.3s;
}

.file-types-wrapper:hover {
  border-color: #c0c4cc;
  background-color: #f5f7fa;
}

/* 单个文件类型标签 */
.file-type-tag {
  margin: 0;
  padding: 4px 12px;
  height: 28px;
  line-height: 20px;
  font-size: 13px;
  border-radius: 4px;
  transition: all 0.2s;
}

.file-type-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 无类型提示 */
.no-types-hint {
  min-height: 50px;
  padding: 12px 16px;
  background-color: #fafafa;
  border-radius: 6px;
  border: 2px dashed #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.no-types-hint:hover {
  border-color: #c0c4cc;
  background-color: #f5f7fa;
}

/* 快捷预设按钮组 */
.preset-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 8px 0;
}

.preset-buttons .el-button {
  padding: 8px 16px;
  font-size: 14px;
  border-radius: 6px;
  transition: all 0.2s;
}

.preset-buttons .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.el-divider--horizontal {
  margin: 15px 0 !important;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .footer-buttons {
    flex-direction: column;
    gap: 12px;
  }

  .preset-buttons {
    flex-direction: column;
  }

  .preset-buttons .el-button-group {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
  }

  .add-extension-wrapper {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .add-extension-wrapper .el-input {
    width: 100% !important;
  }
}
</style>