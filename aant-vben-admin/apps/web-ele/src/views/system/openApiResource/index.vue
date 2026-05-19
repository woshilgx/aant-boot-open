<template>
    <Page auto-content-height>
        <el-card shadow="never">
            <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
                <template #default>
                    <el-form :model="queryParams" ref="queryForm" :inline="true">
                        <el-form-item label="资源名称" prop="resourceName">
                            <el-input v-model="queryParams.resourceName" placeholder="请输入资源名称" clearable style="width: 240px" @keyup.enter="handleQuery" />
                        </el-form-item>
                        <el-form-item label="资源类型" prop="resourceType">
                            <aa-dict-select v-model="queryParams.resourceType" dictType="sys_open_api_resource_resource_type" placeholder="请选择资源类型" :selectStyle="{ width: '240px' }"></aa-dict-select>
                        </el-form-item>
                        <el-form-item label="接口路径" prop="apiPath">
                            <el-input v-model="queryParams.apiPath" placeholder="请输入接口路径" clearable style="width: 240px" @keyup.enter="handleQuery" />
                        </el-form-item>
                        <el-form-item label="请求方式" prop="requestMethod">
                            <aa-dict-select v-model="queryParams.requestMethod" dictType="sys_open_api_resource_request_method" placeholder="请选择请求方式" :selectStyle="{ width: '240px' }"></aa-dict-select>
                        </el-form-item>
                        <el-form-item label="状态" prop="isEnabled">
                            <aa-dict-select v-model="queryParams.isEnabled" dictType="sys_normal_disable" placeholder="请选择状态" :selectStyle="{ width: '240px' }"></aa-dict-select>
                        </el-form-item>
                    </el-form>
                </template>
                <template #btn>
                    <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
                    <el-button :icon="ElRefresh" @click="resetQuery">重置</el-button>
                </template>
            </aa-panel>

            <vxe-toolbar ref="toolbarRef" custom>
                <template #buttons>
                    <el-row :gutter="10" class="mb8">
                        <el-col :span="1.5">
                            <el-button type="primary" :icon="Plus" plain @click="handleAdd()" v-access:code="['openApiResource:openApiResource:add']">新增</el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="success" :icon="Edit" plain :disabled="single" @click="handleUpdate()" v-access:code="['openApiResource:openApiResource:edit']">修改</el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="danger" :icon="Delete" plain :disabled="multiple" @click="handleDelete()" v-access:code="['openApiResource:openApiResource:remove']">删除</el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="warning" :icon="Download" plain :loading="openLoading" @click="handleExport" v-access:code="['openApiResource:openApiResource:export']">导出</el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="info" plain @click="toggleExpandAll">{{ isAllExpanded ? '折叠全部' : '展开全部' }}</el-button>
                        </el-col>
                    </el-row>
                </template>
            </vxe-toolbar>

            <div class="table-wrapper">
                <vxe-table
                    ref="openApiResourceTable"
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
                    :data="openApiResourceList"
                    :tree-config="{ transform: true, rowField: 'id', parentField: 'parentId' }"
                    @checkbox-all="selectAllEvent"
                    @checkbox-change="handleSelectionChange"
                    @sort-change="sortChangeEvent">
                    <vxe-column type="checkbox" width="40" />
                    <vxe-column field="resourceName" title="资源名称" min-width="180" tree-node />
                    <vxe-column field="resourceCode" title="资源编码" min-width="120" sortable />
                    <vxe-column field="resourceType" title="类型" width="80" sortable>
                        <template #default="{ row }">
                            <el-tag v-if="row.resourceType === '0'" type="warning" size="small">目录</el-tag>
                            <el-tag v-else type="primary" size="small">接口</el-tag>
                        </template>
                    </vxe-column>
                    <vxe-column field="apiPath" title="接口路径" min-width="200" sortable />
                    <vxe-column field="requestMethod" title="请求方式" width="100" sortable>
                        <template #default="{ row }">
                            <el-tag v-if="row.requestMethod" size="small" effect="plain">{{ row.requestMethod }}</el-tag>
                            <span v-else>-</span>
                        </template>
                    </vxe-column>
                    <vxe-column field="apiDesc" title="接口描述" min-width="160" />
                    <vxe-column field="isEnabled" title="状态" width="80" sortable>
                        <template #default="{ row }">
                            <el-tag :type="row.isEnabled === '0' ? 'success' : 'danger'" size="small">{{ row.isEnabled === '0' ? '启用' : '停用' }}</el-tag>
                        </template>
                    </vxe-column>
                    <vxe-column field="orderNum" title="排序" width="70" />
                    <vxe-column title="操作" align="center" width="240" fixed="right">
                        <template #default="{ row }">
                            <el-button size="small" type="primary" plain @click="handleAdd(row.id)" v-access:code="['openApiResource:openApiResource:add']">新增</el-button>
                            <el-button size="small" type="success" plain @click="handleUpdate(row)" v-access:code="['openApiResource:openApiResource:edit']">修改</el-button>
                            <el-button size="small" type="danger" plain @click="handleDelete(row)" v-access:code="['openApiResource:openApiResource:remove']">删除</el-button>
                        </template>
                    </vxe-column>
                </vxe-table>
            </div>
        </el-card>

        <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
            <template #default>
                <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" :disabled="readonly">
                    <el-row justify="start">
                        <el-col :span="12">
                            <el-form-item label="资源类型" prop="resourceType">
                                <aa-dict-select v-model="form.resourceType" dictType="sys_open_api_resource_resource_type" placeholder="请选择资源类型"></aa-dict-select>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="上级资源" prop="parentId">
                                <el-tree-select
                                    v-model="form.parentId"
                                    :data="parentTreeOptions"
                                    :props="{ label: 'resourceName', children: 'children', value: 'id' }"
                                    node-key="id"
                                    check-strictly
                                    :render-after-expand="false"
                                    default-expand-all
                                    placeholder="请选择上级资源（不选则为顶级）"
                                    style="width: 100%"
                                    clearable
                                />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="资源名称" prop="resourceName">
                                <el-input clearable v-model="form.resourceName" placeholder="请输入资源名称" maxlength="100" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="资源编码" prop="resourceCode">
                                <el-input clearable v-model="form.resourceCode" placeholder="请输入资源编码" maxlength="100" />
                            </el-form-item>
                        </el-col>
                        <!-- 以下字段仅在接口类型时显示 -->
                        <template v-if="form.resourceType === '1'">
                            <el-col :span="12">
                                <el-form-item label="接口路径" prop="apiPath">
                                    <el-input clearable v-model="form.apiPath" placeholder="请输入接口路径" maxlength="200" />
                                </el-form-item>
                            </el-col>
                            <el-col :span="12">
                                <el-form-item label="请求方式" prop="requestMethod">
                                    <aa-dict-radio v-model="form.requestMethod" dictType="sys_open_api_resource_request_method"></aa-dict-radio>
                                </el-form-item>
                            </el-col>
                            <el-col :span="12">
                                <el-form-item label="状态" prop="isEnabled">
                                    <aa-dict-radio v-model="form.isEnabled" dictType="sys_normal_disable"></aa-dict-radio>
                                </el-form-item>
                            </el-col>
                            <el-col :span="12">
                                <el-form-item label="需要认证" prop="requireAuth">
                                    <aa-dict-radio v-model="form.requireAuth" dictType="sys_normal_disable"></aa-dict-radio>
                                </el-form-item>
                            </el-col>
                        </template>
                        <el-col :span="24">
                            <el-form-item label="描述" prop="apiDesc">
                                <el-input v-model="form.apiDesc" type="textarea" show-word-limit maxlength="500" :placeholder="form.resourceType === '1' ? '请输入接口描述' : '请输入目录描述'" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="排序" prop="orderNum">
                                <el-input-number v-model="form.orderNum" :min="0" :max="9999" controls-position="right" style="width: 100%" />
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
                    <el-button v-if="!readonly" type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
                    <el-button @click="cancel">{{ readonly ? '关 闭' : '取 消' }}</el-button>
                </div>
            </template>
        </vxe-drawer>
    </Page>
</template>

<script setup lang="ts">
    import { ref, reactive, onMounted, nextTick, watch } from 'vue'
    import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
    import { Page } from '@vben/common-ui';
    import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download } from '@element-plus/icons-vue';
    import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

    import { DownloadUtil } from '#/utils/downloadUtil'
    import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
    const tableHeight = dynamicTableHeight();
    import { useResponsiveDrawer } from '#/utils/drawerResponsive'
    const { drawerWidth } = useResponsiveDrawer('800px')

    import {
        pageOpenApiResource,
        getOpenApiResource,
        delOpenApiResource,
        addOpenApiResource,
        updateOpenApiResource,
        exportOpenApiResource,
        getOpenApiResourceTreeselect
    } from '#/api/system/openApiResource/index';
    import { SysOpenApiResourceApiModel } from '#/api/system/openApiResource/index';

    // 状态管理
    const loading = ref(true)
    const open = ref(false)
    const openLoading = ref(false)
    const readonly = ref(false)
    const total = ref(0)
    const openApiResourceList = ref<SysOpenApiResourceApiModel.SysOpenApiResource[]>([])
    const ids = ref<string[]>([])
    const multiple = ref(true)
    const single = ref(true)
    const isAllExpanded = ref(false)

    // 父资源树（表单下拉用）
    const parentTreeOptions = ref<any[]>([])

    // 表单引用
    const formRef = ref<InstanceType<typeof ElForm>>()
    const queryForm = ref<InstanceType<typeof ElForm>>()

    // 表单初始化
    const INIT_FORM_DATA = SysOpenApiResourceApiModel.createOpenApiResource();
    const form = reactive<SysOpenApiResourceApiModel.SysOpenApiResource>({ ...INIT_FORM_DATA });

    // 查询参数初始化
    const INIT_QUERY_PARAMS = SysOpenApiResourceApiModel.createOpenApiResourceQuery();
    const queryParams = reactive<SysOpenApiResourceApiModel.SysOpenApiResourceQuery>({ ...INIT_QUERY_PARAMS });

    // 表单验证规则
    const rules = reactive({
        resourceName: [
            { required: true, message: '资源名称不能为空', trigger: 'blur' }
        ],
        resourceCode: [
            { required: true, message: '资源编码不能为空', trigger: 'blur' }
        ],
        resourceType: [
            { required: true, message: '请选择资源类型', trigger: 'change' }
        ],
    })

    const title = ref('')

    // 监听资源类型切换，切换为目录时清空接口专属字段
    watch(
        () => form.resourceType,
        (val) => {
            if (val !== '1') {
                form.apiPath = ''
                form.requestMethod = ''
                form.isEnabled = ''
                form.requireAuth = ''
            }
        }
    )

    // 表单重置
    const reset = () => {
        const newFormData = SysOpenApiResourceApiModel.createOpenApiResource();
        Object.keys(form).forEach(key => {
            delete form[key];
        });
        Object.assign(form, newFormData);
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

    // 表格引用
    const openApiResourceTable = ref<VxeTableInstance>();
    const toolbarRef = ref<VxeToolbarInstance>()

    const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
        isHover: true,
        keyField: 'id',
        isCurrent: true,
        isChecked: true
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
        if (!openApiResourceTable.value) return [];
        const selectRecords = openApiResourceTable.value.getCheckboxRecords();
        ids.value = selectRecords.map(item => item.id);
        single.value = selectRecords.length !== 1;
        multiple.value = !selectRecords.length;
        return selectRecords;
    };

    // 排序事件
    const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
        queryParams.orderByColumn = property;
        queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
        getList();
    };

    // 展开/折叠全部
    const toggleExpandAll = () => {
        if (!openApiResourceTable.value) return
        isAllExpanded.value = !isAllExpanded.value
        const $table = openApiResourceTable.value
        const dataRecords = $table.getTableData().fullData
        dataRecords.forEach((row: any) => {
            $table.setTreeExpand(row, isAllExpanded.value)
        })
    }

    // 查询列表（树形展示，全量加载）
    const getList = async () => {
        loading.value = true
        try {
            const params = { ...queryParams, pageSize: 9999 }
            const response = await pageOpenApiResource(params)
            openApiResourceList.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            console.error('获取列表失败:', error)
            ElMessage.error('获取列表失败')
        } finally {
            loading.value = false
        }
    }

    // 获取父资源树（表单下拉用）
    const loadParentTree = async () => {
        try {
            const response = await getOpenApiResourceTreeselect()
            parentTreeOptions.value = response.data || []
        } catch (error) {
            console.error('获取资源树失败:', error)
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
    const handleAdd = async (parentId?: string) => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '添加API资源'
        if (parentId) {
            form.parentId = parentId
        }
        await loadParentTree()
    }

    // 查看按钮操作
    const handleView = async (row: SysOpenApiResourceApiModel.SysOpenApiResource) => {
        reset()
        readonly.value = true
        open.value = true
        openLoading.value = true
        title.value = '查看API资源'
        try {
            const response = await getOpenApiResource(row.id)
            Object.assign(form, response.data)
            if (!form.parentId || form.parentId === '0') form.parentId = undefined
            await loadParentTree()
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 修改按钮操作
    const handleUpdate = async (row?: SysOpenApiResourceApiModel.SysOpenApiResource) => {
        reset()
        readonly.value = false
        open.value = true
        openLoading.value = true
        title.value = '修改API资源'
        const id = row?.id || ids.value[0]
        try {
            const response = await getOpenApiResource(id)
            Object.assign(form, response.data)
            if (!form.parentId || form.parentId === '0') form.parentId = undefined
            await loadParentTree()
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
                await updateOpenApiResource(form)
                ElMessage.success('修改成功')
            } else {
                await addOpenApiResource(form)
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
    const handleDelete = async (row?: SysOpenApiResourceApiModel.SysOpenApiResource) => {
        const del_ids = row?.id ? [row.id] : (ids.value || []);
        try {
            await ElMessageBox.confirm('是否确认删除选中的数据?', '警告', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            })
            await delOpenApiResource(del_ids)
            ElMessage.success('删除成功')
            getList()
            multiple.value = true
            single.value = true
        } catch (error) {
            console.error('删除失败:', error)
        }
    }

    // 导出按钮操作
    const handleExport = async () => {
        try {
            openLoading.value = true;
            const response = await exportOpenApiResource(queryParams)
            const filename = `API资源权限数据_${new Date().getTime()}`;
            await DownloadUtil.downloadExcelResponse(response, filename);
            ElMessage.success('导出成功');
        } catch (error: any) {
            console.error('导出失败:', error);
            ElMessage.error(error.message || '导出失败');
        } finally {
            openLoading.value = false;
        }
    }

    // 初始化
    onMounted(() => {
        getList()
        const $thisTable = openApiResourceTable.value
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