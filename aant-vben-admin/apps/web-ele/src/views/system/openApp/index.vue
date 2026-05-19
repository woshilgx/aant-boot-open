<template>
    <Page auto-content-height>
        <el-card shadow="never">
            <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
                <template #default>
                    <el-form :model="queryParams" ref="queryForm" :inline="true">
                            <el-form-item label="应用ID" prop="appId">
                                <el-input
                                        v-model="queryParams.appId"
                                        placeholder="请输入应用ID"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="应用名称" prop="appName">
                                <el-input
                                        v-model="queryParams.appName"
                                        placeholder="请输入应用名称"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="企业名称" prop="companyName">
                                <el-input
                                        v-model="queryParams.companyName"
                                        placeholder="请输入企业名称"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="联系人" prop="contactPerson">
                                <el-input
                                        v-model="queryParams.contactPerson"
                                        placeholder="请输入联系人"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="联系电话" prop="contactPhone">
                                <el-input
                                        v-model="queryParams.contactPhone"
                                        placeholder="请输入联系电话"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="联系邮箱" prop="contactEmail">
                                <el-input
                                        v-model="queryParams.contactEmail"
                                        placeholder="请输入联系邮箱"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="状态" prop="appStatus">
                                <aa-dict-select v-model="queryParams.appStatus" dictType="sys_normal_disable" placeholder="请选择状态"
                                                :selectStyle="{ width: '240px' }"></aa-dict-select>
                            </el-form-item>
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
                            <el-button type="primary" :icon="Plus" plain
                                       @click="handleAdd" v-access:code="['openApp:openApp:add']">
                                新增
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="success" :icon="Edit" plain
                                       :disabled="single" @click="handleUpdate" v-access:code="['openApp:openApp:edit']">
                                修改
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                                       @click="handleDelete" v-access:code="['openApp:openApp:remove']">
                                删除
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="warning" :icon="Download" plain :loading="openLoading"
                                       @click="handleExport" v-access:code="['openApp:openApp:export']">
                                导出
                            </el-button>
                        </el-col>
                    </el-row>
                </template>
            </vxe-toolbar>

            <div class="table-wrapper">
                <vxe-table
                        ref="openAppTable"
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
                        :data="openAppList"
                        :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
                        @checkbox-all="selectAllEvent"
                        @checkbox-change="handleSelectionChange"
                        @cell-click="cellClickEvent"
                        @sort-change="sortChangeEvent">
                    <vxe-column type="checkbox" width="40" />
                    <vxe-column type="seq" title="序号" width="60" />
                            <!-- <vxe-column title="ID" field="id" sortable/> -->
                            <vxe-column field="appId" title="应用ID" sortable width="100"/>
                            <vxe-column field="appSecret" title="应用密钥" sortable  width="160">
                                <template #default="{ row }">
                                    <span>{{ row.appSecret ? row.appSecret.substring(0, 8) + '********' : '' }}</span>
                                </template>
                            </vxe-column>
                            <vxe-column field="appName" title="应用名称" sortable  width="100"/>
                            <vxe-column field="companyName" title="企业名称" sortable  width="120"/>
                            <vxe-column field="contactPerson" title="联系人" sortable  width="100"/>
                            <vxe-column field="contactPhone" title="联系电话" sortable  width="100"/>
                            <vxe-column field="contactEmail" title="联系邮箱" sortable  width="100"/>
                            <vxe-column field="appStatus" title="状态" sortable  width="80">
                                <template #default="{ row }">
                                    <aa-dict-view :value="row.appStatus" dictType="sys_normal_disable"></aa-dict-view>
                                </template>
                            </vxe-column>
                            <vxe-column field="ipWhitelist" title="IP白名单" sortable  width="100"/>
                            <vxe-column field="rateLimit" title="限流(每分钟请求数)" sortable  width="160"/>
                    <vxe-column title="操作" align="center" width="200" fixed="right">
                        <template #default="{ row }">
                            <el-button
                                    size="small"
                                    type="info"
                                    plain
                                    @click="handleView(row)"
                                    v-access:code="['openApp:openApp:view']"
                            >查看</el-button>
                            <el-button
                                    size="small"
                                    type="success"
                                    plain
                                    @click="handleUpdate(row)"
                                    v-access:code="['openApp:openApp:edit']"
                            >修改</el-button>
                            <el-dropdown @command="(cmd: string) => handleDropdownCommand(cmd, row)" style="padding-left: 8px;">
                                <el-button size="small" plain>
                                    更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                                </el-button>
                                <template #dropdown>
                                    <el-dropdown-menu>
                                        <el-dropdown-item
                                                v-if="hasAccessByCodes(['openApp:openApp:edit'])"
                                                command="permission"
                                        >权限配置</el-dropdown-item>
                                        <el-dropdown-item
                                                v-if="hasAccessByCodes(['openApp:openApp:remove'])"
                                                command="delete"
                                                divided
                                        >删除</el-dropdown-item>
                                    </el-dropdown-menu>
                                </template>
                            </el-dropdown>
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

        <!-- 新增/修改第三方开放应用对话框 -->
        <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
            <template #default>
                <el-form ref="formRef" :model="form" :rules="rules" label-width="160px" :disabled="readonly">
                    <el-row justify="start">
                                <el-col :span="12">
                                    <el-form-item label="应用ID" prop="appId">
                                        <el-input v-model="form.appId" placeholder="创建后自动生成" disabled>
                                            <template #append v-if="form.id">
                                                <el-button @click="handleCopy(form.appId)" :icon="CopyDocument" />
                                            </template>
                                        </el-input>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="应用密钥" prop="appSecret">
                                        <el-input v-model="form.appSecret" placeholder="创建后自动生成" disabled>
                                            <template #append v-if="form.id">
                                                <el-button @click="handleCopy(form.appSecret)" :icon="CopyDocument" />
                                            </template>
                                        </el-input>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="应用名称" prop="appName">
                                        <el-input clearable v-model="form.appName" placeholder="请输入应用名称" maxlength="100" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="企业名称" prop="companyName">
                                        <el-input clearable v-model="form.companyName" placeholder="请输入企业名称" maxlength="200" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="联系人" prop="contactPerson">
                                        <el-input clearable v-model="form.contactPerson" placeholder="请输入联系人" maxlength="50" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="联系电话" prop="contactPhone">
                                        <el-input clearable v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="20" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="联系邮箱" prop="contactEmail">
                                        <el-input clearable v-model="form.contactEmail" placeholder="请输入联系邮箱" maxlength="100" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="状态" prop="appStatus">
                                        <aa-dict-radio v-model="form.appStatus" dictType="sys_normal_disable"></aa-dict-radio>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="IP白名单" prop="ipWhitelist">
                                        <div class="ip-whitelist-wrapper">
                                            <div class="ip-input-row">
                                                <el-input
                                                    v-model="ipInputValue"
                                                    placeholder="请输入IP地址，点击添加，一次只能添加一个IP"
                                                    clearable
                                                    maxlength="45"
                                                    @keyup.enter="handleAddIp"
                                                    style="flex: 1"
                                                />
                                                <el-button type="primary" :icon="Plus" @click="handleAddIp" style="margin-left: 8px">添加</el-button>
                                            </div>
                                            <div class="ip-tags" v-if="ipList.length > 0">
                                                <el-tag
                                                    v-for="(ip, index) in ipList"
                                                    :key="index"
                                                    closable
                                                    :disable-transitions="false"
                                                    @close="handleRemoveIp(index)"
                                                    style="margin: 4px 4px 0 0"
                                                >
                                                    {{ ip }}
                                                </el-tag>
                                            </div>
                                        </div>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="限流(每分钟请求数)" prop="rateLimit">
                                        <el-input-number v-model="form.rateLimit" :min="1" :max="99999" placeholder="请输入限流(每分钟请求数)" controls-position="right" style="width: 100%" />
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
                    <el-button @click="cancel">{{readonly?'关 闭':'取 消'}}</el-button>
                </div>
            </template>
        </vxe-drawer>

        <!-- 权限配置抽屉 -->
        <vxe-drawer title="API权限配置" v-model="permissionOpen" :width="drawerWidth" :loading="permissionLoading" resize show-footer esc-closable>
            <template #default>
                <div style="margin-bottom: 16px;">
                    <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="应用名称">{{ currentPermissionApp.appName }}</el-descriptions-item>
                        <el-descriptions-item label="应用ID">{{ currentPermissionApp.appId }}</el-descriptions-item>
                    </el-descriptions>
                </div>
                <el-tree
                    ref="resourceTreeRef"
                    :data="resourceTree"
                    show-checkbox
                    node-key="id"
                    :check-strictly="false"
                    :props="{ label: 'resourceName', children: 'children' }"
                    default-expand-all
                >
                    <template #default="{ node, data }">
                        <span>
                            <span>{{ data.resourceName }}</span>
                            <span v-if="data.resourceType === '1'" style="margin-left: 8px; color: #909399; font-size: 12px;">
                                [{{ data.requestMethod }}] {{ data.apiPath }}
                            </span>
                        </span>
                    </template>
                </el-tree>
            </template>
            <template #footer>
                <div class="footer-buttons-center">
                    <el-button type="primary" @click="submitPermission" :loading="permissionLoading">保 存</el-button>
                    <el-button @click="permissionOpen = false">取 消</el-button>
                </div>
            </template>
        </vxe-drawer>
    </Page>
</template>

<script setup lang="ts">
    import { ref, reactive, onMounted, nextTick } from 'vue'
    import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
    import { Page, useVbenDrawer } from '@vben/common-ui';
    import { useAccess } from '@vben/access';
    import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download, CopyDocument, ArrowDown, Lock } from '@element-plus/icons-vue';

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
        pageOpenApp,
        getOpenApp,
        delOpenApp,
        addOpenApp,
        updateOpenApp,
        exportOpenApp
    } from '#/api/system/openApp/index';

    import { SysOpenAppApiModel } from '#/api/system/openApp/index';

    // 导入权限配置相关API
    import {
        treeselectResources,
        listResourceIdsByAppId,
        assignResources
    } from '#/api/system/openAppApi/index';

    // 权限控制
    const { hasAccessByCodes } = useAccess();

    // 状态管理
    const loading = ref(true)
    const open = ref(false)
    const openLoading = ref(false)
    const readonly = ref(false)
    const total = ref(0)
    const openAppList = ref<SysOpenAppApiModel.SysOpenApp[]>([])
    const ids = ref<string[]>([])
    const multiple = ref(true)
    const single = ref(true)

    // 权限配置相关状态
    const permissionOpen = ref(false)
    const permissionLoading = ref(false)
    const resourceTree = ref<any[]>([])
    const resourceTreeRef = ref<any>()
    const currentPermissionApp = reactive<{ appId: string; appName: string }>({ appId: '', appName: '' })

    // 表单引用
    const formRef = ref<InstanceType<typeof ElForm>>()
    const queryForm = ref<InstanceType<typeof ElForm>>()

    // 表单初始化
    const INIT_FORM_DATA = SysOpenAppApiModel.createOpenApp();
    const form = reactive<SysOpenAppApiModel.SysOpenApp>({ ...INIT_FORM_DATA });

    // 查询参数初始化
    const INIT_QUERY_PARAMS = SysOpenAppApiModel.createOpenAppQuery();
    const queryParams = reactive<SysOpenAppApiModel.SysOpenAppQuery>({ ...INIT_QUERY_PARAMS });

    // 表单验证规则
    const rules = reactive({
                appName: [
                { required: true, message: '应用名称不能为空', trigger: 'blur' }
            ],
                contactPhone: [
                { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
            ],
                contactEmail: [
                { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
            ],
    })

    // 标题
    const title = ref('')

    // 表单重置
    const reset = () => {
        // 获取新的初始数据
        const newFormData = SysOpenAppApiModel.createOpenApp();
        // 清空现有表单数据
        Object.keys(form).forEach(key => {
            delete form[key];
        });
        // 设置新的表单数据
        Object.assign(form, newFormData);
        // 重置IP白名单列表
        ipList.value = []
        ipInputValue.value = ''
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

    const openAppTable = ref<VxeTableInstance>(); // 初始化表格引用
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
        if (!openAppTable.value) return [];

        const selectRecords = openAppTable.value.getCheckboxRecords();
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

    const cellClickEvent: VxeTableEvents.CellClick<SysOpenAppApiModel.SysOpenApp> = ({ row, column }) => {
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
            const response = await pageOpenApp(params)
                openAppList.value = response.rows || []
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
        title.value = '添加第三方开放应用'
    }

    // 查看按钮操作
    const handleView = async (row: SysOpenAppApiModel.SysOpenApp) => {
        reset()
        readonly.value = true
        open.value = true
        openLoading.value = true
        title.value = '查看第三方开放应用'

        const id = row.id
                try {
            const response = await getOpenApp(id)
            Object.assign(form, response.data)
            parseFormToIpList()
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 修改按钮操作
    const handleUpdate = async (row: SysOpenAppApiModel.SysOpenApp) => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '修改第三方开放应用'
        openLoading.value = true

        const id = row.id || ids.value[0]
        try {
            const response = await getOpenApp(id)
            Object.assign(form, response.data)
            parseFormToIpList()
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
                await updateOpenApp(form)
                ElMessage.success('修改成功')
                open.value = false
                getList()
            } else {
                const response = await addOpenApp(form)
                // 回显后端自动生成的appId和appSecret
                if (response.data) {
                    Object.assign(form, response.data)
                    parseFormToIpList()
                }
                ElMessage.success('新增成功，请复制保管应用ID和应用密钥')
                // 不自动关闭抽屉，让用户复制密钥
                getList()
            }
        } catch (error) {
            console.error('提交表单失败:', error)
        } finally {
            openLoading.value = false
        }
    }

    // 删除按钮操作
    const handleDelete = async (row?: SysOpenAppApiModel.SysOpenApp) => {
        const del_ids = row?.id ? [row.id] : (ids.value || []);
        try {
            await ElMessageBox.confirm('是否确认删除选中的数据?', '警告', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            })

            await delOpenApp(del_ids)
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
        const response = await exportOpenApp(queryParams)

        // 使用 DownloadUtil 处理导出
        const filename = `第三方开放应用数据_${new Date().getTime()}`;
        await DownloadUtil.downloadExcelResponse(response, filename);

        ElMessage.success('导出成功');
      } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error(error.message || '导出失败');
      } finally {
        openLoading.value = false;
      }
    }

    // 复制文本到剪贴板
    const handleCopy = async (text: string) => {
        try {
            await navigator.clipboard.writeText(text)
            ElMessage.success('复制成功')
        } catch {
            ElMessage.error('复制失败')
        }
    }

    // 更多操作命令处理
    const handleDropdownCommand = (command: string, row: SysOpenAppApiModel.SysOpenApp) => {
        switch (command) {
            case 'permission':
                handlePermission(row)
                break
            case 'delete':
                handleDelete(row)
                break
        }
    }

    ////////////////////////////////////////IP白名单管理///////////////////////////////////////

    // IP白名单相关状态
    const ipInputValue = ref('')
    const ipList = ref<string[]>([])

    // IP地址验证正则（支持IPv4和CIDR格式如 192.168.1.0/24）
    const isValidIp = (ip: string): boolean => {
        const ipv4Regex = /^((25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(25[0-5]|2[0-4]\d|[01]?\d\d?)(\/\d{1,2})?$/
        return ipv4Regex.test(ip.trim())
    }

    // 将 ipList 同步到 form.ipWhitelist（逗号分隔字符串）
    const syncIpListToForm = () => {
        form.ipWhitelist = ipList.value.join(',')
    }

    // 从 form.ipWhitelist 解析到 ipList
    const parseFormToIpList = () => {
        if (form.ipWhitelist) {
            ipList.value = form.ipWhitelist.split(',').map(ip => ip.trim()).filter(ip => ip.length > 0)
        } else {
            ipList.value = []
        }
    }

    // 添加IP
    const handleAddIp = () => {
        const ip = ipInputValue.value.trim()
        if (!ip) {
            ElMessage.warning('请输入IP地址')
            return
        }
        if (!isValidIp(ip)) {
            ElMessage.error('IP地址格式不正确，请输入合法的IPv4地址（如 192.168.1.1 或 192.168.1.0/24）')
            return
        }
        if (ipList.value.includes(ip)) {
            ElMessage.warning('该IP地址已存在')
            return
        }
        ipList.value.push(ip)
        syncIpListToForm()
        nextTick(() => {
            ipInputValue.value = ''
        })
    }

    // 移除IP
    const handleRemoveIp = (index: number) => {
        ipList.value.splice(index, 1)
        syncIpListToForm()
    }

    ////////////////////////////////////////权限配置///开始///////////////////////////////////////

    // 打开权限配置抽屉
    const handlePermission = async (row: SysOpenAppApiModel.SysOpenApp) => {
        currentPermissionApp.appId = row.appId
        currentPermissionApp.appName = row.appName
        permissionOpen.value = true
        permissionLoading.value = true

        try {
            // 并行请求：获取资源树 + 获取已授权资源ID
            const [treeRes, checkedRes] = await Promise.all([
                treeselectResources(),
                listResourceIdsByAppId(row.appId)
            ])

            resourceTree.value = treeRes.data || []

            // 等待树渲染后设置选中节点
            await nextTick()
            if (resourceTreeRef.value && checkedRes.data) {
                // 只勾选叶子节点（API接口），避免父节点联动导致重复
                const leafIds = getLeafIds(resourceTree.value, checkedRes.data)
                resourceTreeRef.value.setCheckedKeys(leafIds)
            }
        } catch (error) {
            console.error('加载权限数据失败:', error)
            ElMessage.error('加载权限数据失败')
        } finally {
            permissionLoading.value = false
        }
    }

    // 获取需要勾选的叶子节点ID（过滤掉父节点，只保留叶子节点避免联动问题）
    const getLeafIds = (tree: any[], checkedIds: string[]): string[] => {
        const leafIds: string[] = []
        const findLeaf = (nodes: any[]) => {
            for (const node of nodes) {
                if (node.children && node.children.length > 0) {
                    findLeaf(node.children)
                } else {
                    // 叶子节点
                    if (checkedIds.includes(node.id)) {
                        leafIds.push(node.id)
                    }
                }
            }
        }
        findLeaf(tree)
        return leafIds
    }

    // 提交权限配置
    const submitPermission = async () => {
        if (!resourceTreeRef.value) return

        // getCheckedKeys 获取所有选中的节点（包括半选的父节点）
        // getCheckedKeys(false) 只获取完全选中的节点
        const checkedKeys = resourceTreeRef.value.getCheckedKeys()
        // 同时获取半选状态的父节点（可选，根据业务需要）
        const halfCheckedKeys = resourceTreeRef.value.getHalfCheckedKeys()
        const allCheckedIds = [...checkedKeys, ...halfCheckedKeys]

        permissionLoading.value = true
        try {
            await assignResources({
                appId: currentPermissionApp.appId,
                resourceIds: allCheckedIds
            })
            ElMessage.success('权限配置成功')
            permissionOpen.value = false
        } catch (error) {
            console.error('权限配置失败:', error)
            ElMessage.error('权限配置失败')
        } finally {
            permissionLoading.value = false
        }
    }

    ////////////////////////////////////////权限配置////结束//////////////////////////////////////

    // 初始化
    onMounted(() => {
        getList()

        const $thisTable = openAppTable.value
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

    .ip-whitelist-wrapper {
        width: 100%;
    }

    .ip-input-row {
        display: flex;
        align-items: center;
    }

    .ip-tags {
        margin-top: 8px;
        padding: 8px;
        border: 1px solid var(--el-border-color-lighter);
        border-radius: 4px;
        background-color: var(--el-fill-color-lighter);
        max-height: 150px;
        overflow-y: auto;
    }
</style>