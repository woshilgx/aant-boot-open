<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <div class="app-container">
        <el-row :gutter="10">
          <el-col :span="12" style="padding-bottom: 20px;">
            <el-card>
              <template #header>
                <span>CPU</span>
              </template>
              <div class="table-wrapper">
                <vxe-table
                  border
                  round
                  show-overflow
                  size="medium"
                  auto-resize
                  :data="[server.cpu]"
                  :loading="loading"
                >
                  <vxe-column field="cpuNum" title="核心数" />
                  <vxe-column field="used" title="用户使用率">
                    <template #default="{ row }">
                      {{ row.used }}%
                    </template>
                  </vxe-column>
                  <vxe-column field="sys" title="系统使用率">
                    <template #default="{ row }">
                      {{ row.sys }}%
                    </template>
                  </vxe-column>
                  <vxe-column field="free" title="当前空闲率">
                    <template #default="{ row }">
                      {{ row.free }}%
                    </template>
                  </vxe-column>
                </vxe-table>
              </div>
            </el-card>
          </el-col>

          <el-col :span="12" style="padding-bottom: 20px;">
            <el-card>
              <template #header>
                <span>内存</span>
              </template>
              <div class="table-wrapper">
                <vxe-table
                  border
                  round
                  show-overflow
                  size="medium"
                  auto-resize
                  :data="memoryData"
                  :loading="loading"
                >
                  <vxe-column field="property" title="属性" />
                  <vxe-column field="systemMemory" title="内存">
                    <template #default="{ row }">
                      <span v-html="row.systemMemory"></span>
                    </template>
                  </vxe-column>
                  <vxe-column field="jvmMemory" title="JVM">
                    <template #default="{ row }">
                      <span v-html="row.jvmMemory"></span>
                    </template>
                  </vxe-column>
                </vxe-table>
              </div>
            </el-card>
          </el-col>

          <el-col :span="24" style="padding-bottom: 20px;">
            <el-card>
              <template #header>
                <span>服务器信息</span>
              </template>
              <div class="table-wrapper">
                <vxe-table
                  border
                  round
                  show-overflow
                  size="medium"
                  auto-resize
                  :data="serverInfoData"
                  :loading="loading"
                >
                  <vxe-column field="property1" title="属性" />
                  <vxe-column field="value1" title="值" />
                  <vxe-column field="property2" title="属性" />
                  <vxe-column field="value2" title="值" />
                </vxe-table>
              </div>
            </el-card>
          </el-col>

          <el-col :span="24" style="padding-bottom: 20px;">
            <el-card>
              <template #header>
                <span>Java虚拟机信息</span>
              </template>
              <div class="table-wrapper">
                <vxe-table
                  border
                  round
                  show-overflow
                  size="medium"
                  auto-resize
                  :data="jvmInfoData"
                  :loading="loading"
                  :span-method="jvmSpanMethod"
                >
                  <vxe-column field="property1" title="属性" width="120" />
                  <vxe-column field="value1" title="值" />
                  <vxe-column field="property2" title="属性" width="120" />
                  <vxe-column field="value2" title="值" />
                </vxe-table>
              </div>
            </el-card>
          </el-col>

          <el-col :span="24" style="padding-bottom: 20px;">
            <el-card>
              <template #header>
                <span>磁盘状态</span>
              </template>
              <div class="table-wrapper">
                <vxe-table
                  border
                  round
                  show-overflow
                  size="medium"
                  auto-resize
                  :data="server.sysFiles"
                  :loading="loading"
                >
                  <vxe-column field="dirName" title="盘符路径" />
                  <vxe-column field="sysTypeName" title="文件系统" />
                  <vxe-column field="typeName" title="盘符类型" />
                  <vxe-column field="total" title="总大小" />
                  <vxe-column field="free" title="可用大小" />
                  <vxe-column field="used" title="已用大小" />
                  <vxe-column field="usage" title="已用百分比">
                    <template #default="{ row }">
                      <span :class="{ 'text-danger': row.usage > 80 }">
                        {{ row.usage }}%
                      </span>
                    </template>
                  </vxe-column>
                </vxe-table>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Page } from '@vben/common-ui'
import { dynamicTableHeight } from '#/utils/dynamicTableHeight'
import { getServer } from '#/api/monitor/server'
import { ServerMonitorApiModel } from '#/api/monitor/server'
import type { VxeTablePropTypes } from 'vxe-table'

const tableHeight = dynamicTableHeight()
const loading = ref(true)
const server = reactive<ServerMonitorApiModel.Server>(ServerMonitorApiModel.createServer())

const memoryData = computed(() => {
  const systemMemoryUsage = server.mem ? 
    `<span class="${server.mem.usage > 80 ? 'text-danger' : ''}">${server.mem.usage}%</span>` : 
    '-'
  
  const jvmMemoryUsage = server.jvm ? 
    `<span class="${server.jvm.usage > 80 ? 'text-danger' : ''}">${server.jvm.usage}%</span>` : 
    '-'

  return [
    {
      property: '总内存',
      systemMemory: server.mem ? `${server.mem.total}G` : '-',
      jvmMemory: server.jvm ? `${server.jvm.total}M` : '-'
    },
    {
      property: '已用内存',
      systemMemory: server.mem ? `${server.mem.used}G` : '-',
      jvmMemory: server.jvm ? `${server.jvm.used}M` : '-'
    },
    {
      property: '剩余内存',
      systemMemory: server.mem ? `${server.mem.free}G` : '-',
      jvmMemory: server.jvm ? `${server.jvm.free}M` : '-'
    },
    {
      property: '使用率',
      systemMemory: systemMemoryUsage,
      jvmMemory: jvmMemoryUsage
    }
  ]
})

const serverInfoData = computed(() => {
  return [
    {
      property1: '服务器名称',
      value1: server.sys?.computerName || '-',
      property2: '操作系统',
      value2: server.sys?.osName || '-'
    },
    {
      property1: '服务器IP',
      value1: server.sys?.computerIp || '-',
      property2: '系统架构',
      value2: server.sys?.osArch || '-'
    }
  ]
})

const jvmInfoData = computed(() => {
  return [
    {
      property1: 'Java名称',
      value1: server.jvm?.name || '-',
      property2: 'Java版本',
      value2: server.jvm?.version || '-'
    },
    {
      property1: '启动时间',
      value1: server.jvm?.startTime || '-',
      property2: '运行时长',
      value2: server.jvm?.runTime || '-'
    },
    {
      property1: '安装路径',
      value1: server.jvm?.home || '-',
      property2: '',
      value2: '',
      rowspan: true // 标记需要合并行
    },
    {
      property1: '项目路径',
      value1: server.sys?.userDir || '-',
      property2: '',
      value2: '',
      rowspan: true // 标记需要合并行
    }
  ]
})

// JVM表格的单元格合并方法
const jvmSpanMethod: VxeTablePropTypes.SpanMethod = ({ row, rowIndex, columnIndex }) => {
  // 如果是安装路径或项目路径行
  if (row.rowspan && (row.property1 === '安装路径' || row.property1 === '项目路径')) {
    if (columnIndex === 0) {
      // 属性列 - 正常显示
      return { rowspan: 1, colspan: 1 }
    } else if (columnIndex === 1) {
      // 值列 - 合并后面的三列
      return { rowspan: 1, colspan: 3 }
    } else {
      // 后面的列 - 不显示
      return { rowspan: 0, colspan: 0 }
    }
  }
  // 其他行正常显示
  return { rowspan: 1, colspan: 1 }
}

const getServerInfo = async () => {
  loading.value = true
  try {
    const response = await getServer()
    Object.assign(server, response.data)
  } catch (error) {
    console.error('获取服务器信息失败:', error)
    ElMessage.error('获取服务器信息失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getServerInfo()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.table-wrapper {
  margin-top: 10px;
}

.text-danger {
  color: #f56c6c;
}

/* 为长文本添加换行和省略号处理 */
:deep(.vxe-table .vxe-body--column) {
  word-break: break-all;
}

:deep(.vxe-table .vxe-body--column .long-text) {
  white-space: normal;
  line-height: 1.4;
}
</style>