<template>
    <Page auto-content-height>
        <el-card shadow="never">
            <aa-panel :maxHeight="'360px'" :minHeight="'50px'" button-size="small">
                <template #default>
                    <el-form :model="queryParams" ref="queryForm" label-width="96px">
                        <el-row :gutter="16">
                            <el-col :span="8">
                                <el-form-item label="应用ID" prop="appId">
                                    <el-input
                                            v-model="queryParams.appId"
                                            placeholder="请输入应用ID"
                                            clearable
                                            @keyup.enter="handleQuery"
                                    />
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="请求IP" prop="requestIp">
                                    <el-input
                                            v-model="queryParams.requestIp"
                                            placeholder="请输入请求IP"
                                            clearable
                                            @keyup.enter="handleQuery"
                                    />
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="接口路径" prop="apiPath">
                                    <el-input
                                            v-model="queryParams.apiPath"
                                            placeholder="请输入接口路径"
                                            clearable
                                            @keyup.enter="handleQuery"
                                    />
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="请求方式" prop="requestMethod">
                                    <el-input
                                            v-model="queryParams.requestMethod"
                                            placeholder="请输入请求方式"
                                            clearable
                                            @keyup.enter="handleQuery"
                                    />
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="响应状态" prop="responseStatus">
                                    <aa-dict-select v-model="queryParams.responseStatus" dictType="sys_normal_disable" placeholder="请选择响应状态"
                                                    :selectStyle="{ width: '100%' }"></aa-dict-select>
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="错误码" prop="errorCode">
                                    <el-input
                                            v-model="queryParams.errorCode"
                                            placeholder="请输入错误码"
                                            clearable
                                            @keyup.enter="handleQuery"
                                    />
                                </el-form-item>
                            </el-col>
                        </el-row>
                    </el-form>
                </template>

                <!-- 查询按钮放入 btn 插槽 -->
                <template #btn>
                    <el-button type="primary" :icon="Search" @click="handleQuery">
                        查询
                    </el-button>
                    <el-button :icon="ElRefresh" @click="resetQuery">重置</el-button>
                </template>
            </aa-panel>

            <!-- 工具栏  -->
            <vxe-toolbar ref="toolbarRef" custom>
                <template #buttons>
                    <el-row :gutter="10" class="mb8">
                        <el-col :span="1.5">
                            <el-button type="danger" :icon="Lock" plain :disabled="multiple"
                                       @click="handleBatchBlock" v-access:code="['sys:ipBlacklist:add']">
                                拉黑
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="warning" :icon="Download" plain :loading="openLoading"
                                       @click="handleExport" v-access:code="['openApiLog:openApiLog:export']">
                                导出
                            </el-button>
                        </el-col>
                    </el-row>
                </template>
            </vxe-toolbar>

            <div class="table-wrapper">
                <vxe-table
                        ref="openApiLogTable"
                        border
                        round
                        show-overflow
                        size="medium"
                        auto-resize
                        :min-height="`${tableHeight}px`"
                        :max-height="`${tableHeight}px`"
                        :loading="loading"
                        :row-config="rowConfig"
                        :column-config="columnConfig"
                        :data="openApiLogList"
                        :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
                        @checkbox-all="selectAllEvent"
                        @checkbox-change="handleSelectionChange"
                        @cell-click="cellClickEvent"
                        @sort-change="sortChangeEvent">
                    <vxe-column type="checkbox" width="40" />
                    <vxe-column type="seq" title="序号" width="60" />
                            <!-- <vxe-column title="ID" field="id" sortable/> -->
                            <vxe-column field="appId" title="应用ID" sortable width="120"/>
							<vxe-column field="requestIp" title="请求IP" sortable width="120"/>
							<vxe-column field="apiPath" title="接口路径" sortable width="120"/>
							<vxe-column field="requestTime" title="请求时间" sortable width="120"/>
                            <vxe-column field="requestMethod" title="请求方式" sortable width="120"/>
                            <vxe-column field="requestParams" title="请求参数" sortable width="120"/>
                            <vxe-column field="signature" title="请求签名" sortable width="120"/>
                            <vxe-column field="nonce" title="随机数" sortable width="120"/>
                            <vxe-column field="timestamp" title="请求时间戳" sortable width="120"/>
                            <vxe-column field="responseTime" title="响应时长(ms)" sortable width="120"/>
                            <vxe-column field="responseStatus" title="响应状态" sortable width="100">
                                <template #default="{ row }">
                                    <aa-dict-view :value="row.responseStatus" dictType="sys_normal_disable"></aa-dict-view>
                                </template>
                            </vxe-column>
                            <vxe-column field="errorCode" title="错误码" sortable width="120"/>
                            <vxe-column field="errorMessage" title="错误信息" sortable width="120"/>
                    <vxe-column title="操作" align="center" width="160" fixed="right">
                        <template #default="{ row }">
                            <el-button
                                    size="small"
                                    type="info"
                                    plain
                                    @click="handleView(row)"
                                    v-access:code="['openApiLog:openApiLog:view']"
                            >查看</el-button>
                            <el-button
                                    size="small"
                                    type="danger"
                                    plain
                                    @click="handleBlock(row)"
                                    v-access:code="['sys:ipBlacklist:add']"
                            >拉黑</el-button>
                        </template>
                    </vxe-column>
                </vxe-table>

                <vxe-pager
                        border
                        size="medium"
                        :loading="loading"
                        :current-page="queryParams.pageNum"
                        :page-size="queryParams.pageSize"
                        :total="total"
                        :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
                        @page-change="handlePageChange">
                </vxe-pager>
            </div>
        </el-card>

        <!-- 新增/修改开放接口调用日志对话框 -->
        <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
            <template #default>
                <el-form ref="formRef" :model="form" :rules="rules" label-width="160px" :disabled="readonly">
                    <el-row justify="start">
                                <el-col :span="12">
                                    <el-form-item label="应用ID" prop="appId">
                                        <el-input clearable v-model="form.appId" placeholder="请输入应用ID" maxlength="64" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="接口路径" prop="apiPath">
                                        <el-input clearable v-model="form.apiPath" placeholder="请输入接口路径" maxlength="200" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求方式" prop="requestMethod">
                                        <el-input clearable v-model="form.requestMethod" placeholder="请输入请求方式" maxlength="10" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求参数" prop="requestParams">
                                        <el-input clearable v-model="form.requestParams" placeholder="请输入请求参数" maxlength="$column.columnLength" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求签名" prop="signature">
                                        <el-input clearable v-model="form.signature" placeholder="请输入请求签名" maxlength="128" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="随机数" prop="nonce">
                                        <el-input clearable v-model="form.nonce" placeholder="请输入随机数" maxlength="64" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求时间戳" prop="timestamp">
                                        <el-input clearable v-model="form.timestamp" placeholder="请输入请求时间戳" maxlength="-1" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="响应时长(ms)" prop="responseTime">
                                        <el-input clearable v-model="form.responseTime" placeholder="请输入响应时长(ms)" maxlength="-1" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="响应状态(0成功 1失败)" prop="responseStatus">
                                        <aa-dict-radio v-model="form.responseStatus" dictType="sys_normal_disable"></aa-dict-radio>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="错误码" prop="errorCode">
                                        <el-input clearable v-model="form.errorCode" placeholder="请输入错误码" maxlength="50" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="错误信息" prop="errorMessage">
                                        <el-input v-model="form.errorMessage" type="textarea" show-word-limit maxlength="500" placeholder="请输入内容" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求IP" prop="requestIp">
                                        <el-input clearable v-model="form.requestIp" placeholder="请输入请求IP" maxlength="50" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="请求时间" prop="requestTime">
										<el-input clearable v-model="form.requestTime" placeholder="选择请求时间" maxlength="50" />
<!--                                        <el-date-picker clearable style="width: 100%"
                                                        v-model="form.requestTime"
                                                        type="date"
                                                        value-format="YYYY-MM-DD HH:MM:SS"
                                                        placeholder="选择请求时间">
                                        </el-date-picker> -->
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="备注" prop="remark">
                                        <el-input v-model="form.remark" type="textarea" show-word-limit maxlength="500" placeholder="请输入内容" />
                                    </el-form-item>
                                </el-col>
                    </el-row>
                </el-form>
            </template>
            <template #footer>
                <div class="footer-buttons-center">
                    <el-button @click="cancel">关 闭</el-button>
                </div>
            </template>
        </vxe-drawer>
    </Page>
</template>

<script setup lang="ts">
    import { ref, reactive, onMounted, nextTick } from 'vue'
    import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
    import { Page, useVbenDrawer } from '@vben/common-ui';
    import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download, Lock } from '@element-plus/icons-vue';

    import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

    // 工具函数
    import { DownloadUtil } from '#/utils/downloadUtil'
    // 使用动态高度 Hook
    import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
    const tableHeight = dynamicTableHeight();
    // 使用响应式 drawer 宽度
    import { useResponsiveDrawer } from '#/utils/drawerResponsive'
    const { drawerWidth } = useResponsiveDrawer('800px')

    // 导入API
    import {
        pageOpenApiLog,
        getOpenApiLog,
        delOpenApiLog,
        addOpenApiLog,
        updateOpenApiLog,
        exportOpenApiLog
    } from '#/api/system/openApiLog/index';

    import { SysOpenApiLogApiModel } from '#/api/system/openApiLog/index';

    // 导入IP黑名单API
    import { blockByIp, batchBlockByIp } from '#/api/system/ipBlacklist/index';

    // 状态管理
    const loading = ref(true)
    const open = ref(false)
    const openLoading = ref(false)
    const readonly = ref(false)
    const total = ref(0)
    const openApiLogList = ref<SysOpenApiLogApiModel.SysOpenApiLog[]>([])
    const ids = ref<string[]>([])
    const multiple = ref(true)
    const single = ref(true)

    // 表单引用
    const formRef = ref<InstanceType<typeof ElForm>>()
    const queryForm = ref<InstanceType<typeof ElForm>>()

    // 表单初始化
    const INIT_FORM_DATA = SysOpenApiLogApiModel.createOpenApiLog();
    const form = reactive<SysOpenApiLogApiModel.SysOpenApiLog>({ ...INIT_FORM_DATA });

    // 查询参数初始化
    const INIT_QUERY_PARAMS = SysOpenApiLogApiModel.createOpenApiLogQuery();
    const queryParams = reactive<SysOpenApiLogApiModel.SysOpenApiLogQuery>({ ...INIT_QUERY_PARAMS });

    // 表单验证规则
    const rules = reactive({
                apiPath: [
                { required: true, message: '接口路径不能为空', trigger: 'blur' }
            ],

    })

    // 标题
    const title = ref('')

    // 表单重置
    const reset = () => {
        // 获取新的初始数据
        const newFormData = SysOpenApiLogApiModel.createOpenApiLog();
        // 清空现有表单数据
        Object.keys(form).forEach(key => {
            delete form[key];
        });
        // 设置新的表单数据
        Object.assign(form, newFormData);
        // 重置表单验证
        if (formRef.value) {
            nextTick(() => {
                formRef.value?.clearValidate();
            });
        }
    }

    // 重置按钮操作
    const resetQuery = () => {
        Object.assign(queryParams, INIT_QUERY_PARAMS);
        if (queryForm.value) {
            queryForm.value.resetFields()
        }
        handleQuery()
    }

    ////////////////////////////////////////table///开始///////////////////////////////////////

    const openApiLogTable = ref<VxeTableInstance>(); // 初始化表格引用
    const toolbarRef = ref<VxeToolbarInstance>()

    // 完善 rowConfig 的类型声明
    const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
        isHover: true,
        keyField: 'id', // 推荐添加唯一键字段
        isCurrent: true,   // 可选：启用当前行高亮
        isChecked: true    // 可选：启用复选框
    })

    const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
        resizable: true
    })

    // 全选事件
    const selectAllEvent = () => {
        getSelectEvent();
    };

    // 多选框选中数据
    const handleSelectionChange = () => {
        getSelectEvent();
    };

    // 获取选择的行
    const getSelectEvent = () => {
        if (!openApiLogTable.value) return [];

        const selectRecords = openApiLogTable.value.getCheckboxRecords();
        ids.value = selectRecords.map(item => item.id);
        single.value = selectRecords.length !== 1;
        multiple.value = !selectRecords.length;
        return selectRecords;
    };

    // 分页控件触发事件
    const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
        queryParams.pageNum = currentPage;
        queryParams.pageSize = pageSize;
        getList();
    };

    const cellClickEvent: VxeTableEvents.CellClick<SysOpenApiLogApiModel.SysOpenApiLog> = ({ row, column }) => {
        // 可以添加单元格点击处理逻辑
    }

    // 排序事件
    const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
        queryParams.orderByColumn = property;
        queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
        getList();
    };

    ////////////////////////////////////////table////结束//////////////////////////////////////

    // 查询列表
    const getList = async () => {
        loading.value = true
        try {
            const params = { ...queryParams }
            const response = await pageOpenApiLog(params)
                openApiLogList.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            console.error('获取列表失败:', error)
            ElMessage.error('获取列表失败')
        } finally {
            loading.value = false
        }
    }

    // 取消按钮
    const cancel = () => {
        open.value = false
        reset()
    }

    // 搜索按钮操作
    const handleQuery = () => {
        queryParams.pageNum = 1
        getList()
    }

    // 新增按钮操作
    const handleAdd = () => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '添加开放接口调用日志'
    }

    // 查看按钮操作
    const handleView = async (row: SysOpenApiLogApiModel.SysOpenApiLog) => {
        reset()
        readonly.value = true
        open.value = true
        openLoading.value = true
        title.value = '查看开放接口调用日志'

        const id = row.id
                try {
            const response = await getOpenApiLog(id)
            Object.assign(form, response.data)
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 修改按钮操作
    const handleUpdate = async (row: SysOpenApiLogApiModel.SysOpenApiLog) => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '修改开放接口调用日志'
        openLoading.value = true

        const id = row.id || ids.value[0]
        try {
            const response = await getOpenApiLog(id)
            Object.assign(form, response.data)
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 提交表单
    const submitForm = async () => {
        if (!formRef.value) return

        const valid = await formRef.value.validate()
        if (!valid) return

        openLoading.value = true
        try {
            if (form.id) {
                await updateOpenApiLog(form)
                ElMessage.success('修改成功')
            } else {
                await addOpenApiLog(form)
                ElMessage.success('新增成功')
            }

            open.value = false
            getList()
        } catch (error) {
            console.error('提交表单失败:', error)
        } finally {
            openLoading.value = false
        }
    }

    // 删除按钮操作
    const handleDelete = async (row?: SysOpenApiLogApiModel.SysOpenApiLog) => {
        const del_ids = row?.id ? [row.id] : (ids.value || []);
        try {
            await ElMessageBox.confirm('是否确认删除选中的数据?', '警告', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            })

            await delOpenApiLog(del_ids)
            ElMessage.success('删除成功')
            getList()

            multiple.value = true
            single.value = true
        } catch (error) {
            console.error('导出失败:', error)
        }
    }

    // 导出按钮操作
    const handleExport = async () => {
      try {
        openLoading.value = true;
        const response = await exportOpenApiLog(queryParams)

        // 使用 DownloadUtil 处理导出
        const filename = `开放接口调用日志数据_${new Date().getTime()}`;
        await DownloadUtil.downloadExcelResponse(response, filename);

        ElMessage.success('导出成功');
      } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error(error.message || '导出失败');
      } finally {
        openLoading.value = false;
      }
    }

    // 拉黑操作（单条）
    const handleBlock = async (row: SysOpenApiLogApiModel.SysOpenApiLog) => {
      if (!row.requestIp) {
        ElMessage.warning('该记录无IP地址')
        return
      }
      try {
        const { value: reason } = await ElMessageBox.prompt(
          `确认将IP ${row.requestIp} 加入黑名单？`,
          '拉黑IP',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputPlaceholder: '请输入拉黑原因',
            inputValidator: (value) => {
              if (!value || !value.trim()) {
                return '拉黑原因不能为空'
              }
              return true
            }
          }
        )
        await blockByIp(row.requestIp, reason)
        ElMessage.success('拉黑成功')
      } catch (error) {
        // 用户取消操作
      }
    }

    // 批量拉黑操作
    const handleBatchBlock = async () => {
      const selectRecords = openApiLogTable.value?.getCheckboxRecords() || []
      if (!selectRecords.length) {
        ElMessage.warning('请选择要拉黑的记录')
        return
      }
      const ipSet = new Set<string>()
      selectRecords.forEach(item => {
        if (item.requestIp) {
          ipSet.add(item.requestIp)
        }
      })
      if (!ipSet.size) {
        ElMessage.warning('选中记录无有效IP地址')
        return
      }
      try {
        const { value: reason } = await ElMessageBox.prompt(
          `确认将选中的 ${ipSet.size} 个IP加入黑名单？`,
          '批量拉黑',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputPlaceholder: '请输入拉黑原因',
            inputValidator: (value) => {
              if (!value || !value.trim()) {
                return '拉黑原因不能为空'
              }
              return true
            }
          }
        )
        await batchBlockByIp(Array.from(ipSet), reason)
        ElMessage.success('批量拉黑成功')
      } catch (error) {
        // 用户取消操作
      }
    }

    // 初始化
    onMounted(() => {
        getList()

        const $thisTable = openApiLogTable.value
        const $toolbar = toolbarRef.value
        if ($thisTable && $toolbar) {
            $thisTable.connect($toolbar)
        }
    })
</script>

<style scoped>
    .el-button-group {
        margin-left: 10px;
    }
</style>